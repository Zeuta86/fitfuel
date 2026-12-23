package com.fitfuel.app.ui.components

import android.content.Context
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning

/**
 * Launches Google Play Services' built-in barcode scanner UI.
 * No CAMERA permission is required because Play Services manages the camera safely.
 */
fun launchProductBarcodeScanner(
    context: Context,
    onScanned: (String) -> Unit,
    onCanceled: () -> Unit = {},
    onError: (String) -> Unit
) {
    try {
        val options = GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(
                Barcode.FORMAT_EAN_13,
                Barcode.FORMAT_EAN_8,
                Barcode.FORMAT_UPC_A,
                Barcode.FORMAT_UPC_E,
                Barcode.FORMAT_CODE_128,
                Barcode.FORMAT_CODE_39
            )
            .enableAutoZoom()
            .build()

        val scanner = GmsBarcodeScanning.getClient(context, options)
        scanner.startScan()
            .addOnSuccessListener { barcode ->
                val value = barcode.rawValue?.trim().orEmpty()
                if (value.isNotEmpty()) {
                    onScanned(value)
                } else {
                    onError("Could not read that barcode. Try moving closer or enter it manually.")
                }
            }
            .addOnCanceledListener {
                onCanceled()
            }
            .addOnFailureListener { e ->
                onError(
                    e.localizedMessage?.takeIf { it.isNotBlank() }
                        ?: "Camera scanner unavailable on this device. You can still type the barcode or add manually."
                )
            }
    } catch (_: Exception) {
        onError("Camera scanner unavailable. You can type the barcode or add the product manually.")
    }
}
