/**
 * Health Buddy AI Coach & Meal Photo Analyzer — Free Cloudflare Worker Proxy
 *
 * Keeps your free Gemini / Groq API keys 100% private OFF the Android APK.
 * Deploy for $0 (no credit card required) on Cloudflare Workers Free Plan
 * (100,000 requests/day).
 *
 * Secrets to set in Cloudflare Worker → Settings → Variables & Secrets:
 *   GEMINI_API_KEY   (required for /analyze-meal vision; default for /coach)
 *   GEMINI_MODEL     (optional, default: gemini-3.5-flash-lite)
 *   GROQ_API_KEY     (optional — ultra-fast free Llama fallback for /coach chat)
 *   APP_SHARED_TOKEN (optional — simple extra guard header if desired)
 */

const CORS_HEADERS = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Methods": "POST, OPTIONS",
  "Access-Control-Allow-Headers": "Content-Type, Authorization, X-HealthBuddy-Client",
};

const RATE_WINDOW_MS = 60_000;
const MAX_REQ_PER_WINDOW = 15;
const rateBuckets = new Map();

function isRateLimited(key) {
  const now = Date.now();
  const entry = rateBuckets.get(key) || { count: 0, start: now };
  if (now - entry.start > RATE_WINDOW_MS) {
    entry.count = 1;
    entry.start = now;
  } else {
    entry.count += 1;
  }
  rateBuckets.set(key, entry);
  return entry.count > MAX_REQ_PER_WINDOW;
}

function jsonResponse(data, status = 200) {
  return new Response(JSON.stringify(data), {
    status,
    headers: { "Content-Type": "application/json", ...CORS_HEADERS },
  });
}

async function callGemini(env, parts, systemInstruction, jsonMode = false) {
  const key = env.GEMINI_API_KEY;
  if (!key) throw new Error("GEMINI_API_KEY secret is not configured on this Worker.");
  const preferred = env.GEMINI_MODEL || "gemini-3.5-flash-lite";
  const candidates = [preferred, "gemini-3.5-flash-lite", "gemini-3-flash-preview"]
    .filter((m, idx, arr) => arr.indexOf(m) === idx);

  const body = {
    system_instruction: { parts: [{ text: systemInstruction }] },
    contents: [{ role: "user", parts }],
    generationConfig: {
      temperature: jsonMode ? 0.2 : 0.6,
      maxOutputTokens: jsonMode ? 900 : 520,
      ...(jsonMode ? { responseMimeType: "application/json" } : {}),
    },
  };

  let lastErr = "Empty response from Gemini.";
  for (const model of candidates) {
    const url = `https://generativelanguage.googleapis.com/v1beta/models/${model}:generateContent?key=${encodeURIComponent(key)}`;
    const resp = await fetch(url, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(body),
    });
    if (resp.ok) {
      const data = await resp.json();
      const text = data?.candidates?.[0]?.content?.parts?.[0]?.text || "";
      if (text) return text;
    } else {
      const errText = await resp.text();
      lastErr = `Gemini ${model} (${resp.status}): ${errText.slice(0, 140)}`;
      if (resp.status !== 404 && resp.status !== 429 && resp.status !== 503) {
        break;
      }
    }
  }
  throw new Error(lastErr);
}

async function callGroq(env, systemInstruction, prompt) {
  const key = env.GROQ_API_KEY;
  if (!key) return null;
  const resp = await fetch("https://api.groq.com/openai/v1/chat/completions", {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      Authorization: `Bearer ${key}`,
    },
    body: JSON.stringify({
      model: env.GROQ_MODEL || "llama-3.3-70b-versatile",
      temperature: 0.6,
      max_tokens: 480,
      messages: [
        { role: "system", content: systemInstruction },
        { role: "user", content: prompt },
      ],
    }),
  });
  if (!resp.ok) return null;
  const data = await resp.json();
  return data?.choices?.[0]?.message?.content || null;
}

export default {
  async fetch(request, env) {
    if (request.method === "OPTIONS") {
      return new Response(null, { status: 204, headers: CORS_HEADERS });
    }
    const url = new URL(request.url);
    if (url.pathname === "/health") {
      return jsonResponse({
        ok: true,
        service: "health-buddy-coach",
        gemini: Boolean(env.GEMINI_API_KEY),
        groq: Boolean(env.GROQ_API_KEY),
      });
    }
    if (request.method !== "POST") {
      return jsonResponse({ error: "Method not allowed" }, 405);
    }

    const clientIp = request.headers.get("CF-Connecting-IP") || "anon";
    if (isRateLimited(clientIp)) {
      return jsonResponse({ error: "Too many requests — wait a minute and try again." }, 429);
    }

    if (env.APP_SHARED_TOKEN) {
      const provided = request.headers.get("X-HealthBuddy-Client") || "";
      if (provided !== env.APP_SHARED_TOKEN) {
        return jsonResponse({ error: "Unauthorized client." }, 401);
      }
    }

    try {
      const payload = await request.json();

      // 1. Grounded Wellness AI Coach chat
      if (url.pathname === "/coach") {
        const question = String(payload.question || "").trim();
        const context = String(payload.context || "").slice(0, 3500);
        if (!question) return jsonResponse({ error: "Missing question" }, 400);

        const systemInstruction = [
          "You are Health Buddy Coach, a warm, concise, practical wellness assistant.",
          "Base numbers strictly on the user's logged summary below. Never invent exact lab results, supplement prescriptions, or medical diagnoses.",
          "Give actionable advice for Indian & global meals, protein goals, gym workouts, hydration, sleep, and gentle skincare layering.",
          "Remind users to consult a qualified doctor or dermatologist for medical symptoms or prescriptions.",
          "Keep answers concise (under 140 words) with clear bullet points when helpful.",
        ].join(" ");

        const prompt = `User Daily Snapshot:\n${context}\n\nUser Question: ${question}`;

        let answer = "";
        let provider = "gemini";
        if (env.GEMINI_API_KEY) {
          answer = await callGemini(env, [{ text: prompt }], systemInstruction, false);
        } else if (env.GROQ_API_KEY) {
          answer = (await callGroq(env, systemInstruction, prompt)) || "";
          provider = "groq";
        } else {
          return jsonResponse({ error: "No free AI key configured on Worker yet." }, 503);
        }
        return jsonResponse({ answer: answer.trim(), provider });
      }

      // 2. AI Camera Meal Calorie Tracker (Gemini Vision)
      if (url.pathname === "/analyze-meal") {
        const imageBase64 = String(payload.imageBase64 || "");
        const mimeType = String(payload.mimeType || "image/jpeg");
        const hint = String(payload.hint || "").trim().slice(0, 200);
        if (!imageBase64 || imageBase64.length < 100) {
          return jsonResponse({ error: "Missing meal photo." }, 400);
        }
        if (imageBase64.length > 2_500_000) {
          return jsonResponse({ error: "Photo is too large — send a compressed JPEG under 1.5 MB." }, 413);
        }

        const systemInstruction = [
          "You are a practical nutrition photo estimator specializing in Indian homemade meals and global foods.",
          "Identify each visible food item on the plate/bowl with realistic estimated grams and approximate calories, protein_g, carbs_g, and fat_g.",
          "Return ONLY valid JSON matching this exact schema:",
          '{"summary":"short friendly line","items":[{"name":"food name","portion":"e.g. 1 katori or 2 pieces","grams":150,"calories":180,"protein_g":8.5,"carbs_g":24,"fat_g":5}]}',
          "If the image is not food or unclear, return {\"summary\":\"Could not clearly spot food — try a closer photo or describe it manually.\",\"items\":[]}.",
        ].join(" ");

        const parts = [
          { text: hint ? `Estimate calories and macros for this meal. User note: ${hint}` : "Estimate calories and macros for this meal." },
          { inline_data: { mime_type: mimeType, data: imageBase64 } },
        ];

        const rawJson = await callGemini(env, parts, systemInstruction, true);
        let parsed;
        try {
          parsed = JSON.parse(rawJson);
        } catch {
          return jsonResponse({ error: "Could not parse AI meal response." }, 502);
        }
        return jsonResponse({
          summary: String(parsed.summary || "AI meal estimate ready — adjust portions if needed."),
          items: Array.isArray(parsed.items) ? parsed.items : [],
        });
      }

      return jsonResponse({ error: "Unknown endpoint. Use /coach, /analyze-meal, or /health." }, 404);
    } catch (err) {
      return jsonResponse({ error: String(err?.message || err) }, 500);
    }
  },
};
