# Health Buddy Free AI Proxy (Cloudflare Worker)

Deploys in **2 minutes for \$0** (no credit card required) and keeps your free **Gemini / Groq API keys** safely off the Android APK.

## Setup Steps
1. Sign up free at https://dash.cloudflare.com/ → **Workers & Pages → Create Worker**.
2. Paste the contents of [`index.js`](./index.js) and click **Deploy**.
3. Open **Settings → Variables & Secrets** and add:
   - `GEMINI_API_KEY` *(free key from https://aistudio.google.com/apikey — powers both AI Coach & Camera Meal Scanner)*
   - *(Optional)* `GROQ_API_KEY` *(free ultra-fast Llama key from https://console.groq.com/keys)*
4. Copy your Worker URL (e.g., `https://health-buddy-ai.<you>.workers.dev`).
5. Save it privately in your GitHub repository secret **`COACH_PROXY_URL`** and re-run the APK build.

## Endpoints
- `GET /health` — check which free provider is active.
- `POST /coach` — `{ question, context }` → grounded wellness coaching reply.
- `POST /analyze-meal` — `{ imageBase64, mimeType, hint }` → JSON food items with estimated calories & macros.
