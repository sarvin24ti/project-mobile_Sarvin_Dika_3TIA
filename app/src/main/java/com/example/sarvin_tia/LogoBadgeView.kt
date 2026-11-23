package com.example.sarvin_tia

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.drawable.BitmapDrawable
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatImageView

object LogoHelper {

    // Bagian dari fitnes.png yang diambil (0.0 sampai 1.0).
    // Kalau logo terlalu kecil atau terpotong, ubah empat angka ini.
    private const val KIRI = 0.24f
    private const val ATAS = 0.11f
    private const val KANAN = 0.74f
    private const val BAWAH = 0.61f

    // Membuat badge bulat putih berisi logo FITLEVEL
    fun badge(context: Context, ukuranPx: Int): Bitmap {
        val opsi = BitmapFactory.Options().apply {
            inSampleSize = 4      // perkecil supaya hemat memori (gambar aslinya 2000x2000)
            inScaled = false
        }
        val sumber = BitmapFactory.decodeResource(context.resources, R.drawable.fitnes, opsi)

        val hasil = Bitmap.createBitmap(ukuranPx, ukuranPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(hasil)
        val r = ukuranPx / 2f

        val catLatar = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawCircle(r, r, r, catLatar)

        if (sumber != null) {
            val potong = Rect(
                (sumber.width * KIRI).toInt(),
                (sumber.height * ATAS).toInt(),
                (sumber.width * KANAN).toInt(),
                (sumber.height * BAWAH).toInt()
            )
            val jarak = ukuranPx * 0.15f
            val tujuan = RectF(jarak, jarak, ukuranPx - jarak, ukuranPx - jarak)
            val catLogo = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            canvas.drawBitmap(sumber, potong, tujuan, catLogo)
            sumber.recycle()
        }
        return hasil
    }

    fun drawable(context: Context, ukuranPx: Int): BitmapDrawable {
        return BitmapDrawable(context.resources, badge(context, ukuranPx))
    }
}

// Dipakai langsung di layout XML sebagai <com.example.sarvin_tia.LogoBadgeView ... />
class LogoBadgeView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : AppCompatImageView(context, attrs, defStyleAttr) {

    init {
        setImageBitmap(LogoHelper.badge(context, 192))
        scaleType = ScaleType.FIT_CENTER
    }
}