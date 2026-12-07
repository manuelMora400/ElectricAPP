package com.example.electricapp.data

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.ByteArrayOutputStream


object ConvertidorImagen {

    fun aJpeg(imagen: Bitmap, calidad: Int = 85): ByteArray {
        val salida = ByteArrayOutputStream()
        imagen.compress(Bitmap.CompressFormat.JPEG, calidad, salida)
        return salida.toByteArray()
    }

    fun aBitmap(bytes: ByteArray): Bitmap? {
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    }
}
