package com.example.teqruta.util

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object PhotoStorage {

    private fun comprobantesDir(context: Context): File {
        val dir = File(context.filesDir, "comprobantes")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    // Crea un archivo persistente en filesDir/comprobantes (no se borra con la caché)
    fun crearUriFotoPersistente(context: Context): Uri {
        val archivo = File(
            comprobantesDir(context),
            "comprobante_${System.currentTimeMillis()}.jpg"
        )
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            archivo
        )
    }

    // Copia una imagen seleccionada desde galería a almacenamiento interno persistente
    fun copiarUriAGaleriaInterna(context: Context, sourceUri: Uri): String {
        return try {
            val destino = File(
                comprobantesDir(context),
                "galeria_${System.currentTimeMillis()}.jpg"
            )
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(destino).use { output ->
                    input.copyTo(output)
                }
            }
            Uri.fromFile(destino).toString()
        } catch (_: Exception) {
            sourceUri.toString()
        }
    }
}
