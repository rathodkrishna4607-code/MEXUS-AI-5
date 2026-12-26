package com.nexus.ai5

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Color
import android.net.Uri
import android.provider.MediaStore
import android.view.Gravity
import android.view.View
import android.widget.*
import java.io.InputStream
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private val executor = Executors.newSingleThreadExecutor()
    private var source: Bitmap? = null
    private var result: Bitmap? = null
    private lateinit var preview: ImageView
    private lateinit var status: TextView
    private lateinit var upscale: Button
    private var factor = 2

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(8, 12, 22)
        window.navigationBarColor = Color.rgb(8, 12, 22)
        window.decorView.systemUiVisibility = 0
        buildUi()
    }

    private fun buildUi() {
        val bg = Color.rgb(8, 12, 22)
        val panel = Color.rgb(18, 26, 43)
        val white = Color.rgb(239, 245, 255)
        val muted = Color.rgb(155, 173, 201)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 34, 22, 20)
            setBackgroundColor(bg)
        }
        val title = TextView(this).apply {
            text = "NEXUS AI 5"
            textSize = 28f
            setTextColor(white)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
        root.addView(title)
        root.addView(TextView(this).apply {
            text = "IMAGE UPSCALER  •  ON-DEVICE"
            textSize = 11f
            letterSpacing = .16f
            setTextColor(Color.rgb(67, 196, 255))
            setPadding(0, 4, 0, 22)
        })
        val info = TextView(this).apply {
            text = "Enhance a photo or game screenshot with 2× / 4× resizing and detail sharpening."
            textSize = 14f
            setTextColor(muted)
            setPadding(0, 0, 0, 18)
        }
        root.addView(info)
        preview = ImageView(this).apply {
            scaleType = ImageView.ScaleType.FIT_CENTER
            setBackgroundColor(panel)
            contentDescription = "Selected image preview"
        }
        root.addView(preview, LinearLayout.LayoutParams(-1, 0, 1f))
        val choose = Button(this).apply {
            text = "CHOOSE IMAGE"
            setOnClickListener { pickImage() }
        }
        root.addView(choose, matchWrap())
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 4)
        }
        val two = Button(this).apply {
            text = "2× UPSCALE"
            setOnClickListener { factor = 2; setSelected(true); twoFourState(this, row) }
        }
        val four = Button(this).apply {
            text = "4× UPSCALE"
            setOnClickListener { factor = 4; twoFourState(this, row) }
        }
        row.addView(two, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(four, LinearLayout.LayoutParams(0, -2, 1f))
        root.addView(row)
        upscale = Button(this).apply {
            text = "ENHANCE IMAGE"
            isEnabled = false
            setOnClickListener { runUpscale() }
        }
        root.addView(upscale, matchWrap())
        val save = Button(this).apply {
            text = "SAVE TO GALLERY"
            isEnabled = false
            setOnClickListener { saveResult() }
            tag = "save"
        }
        root.addView(save, matchWrap())
        status = TextView(this).apply {
            text = "Select an image to begin."
            textSize = 12f
            setTextColor(muted)
            setPadding(0, 12, 0, 0)
        }
        root.addView(status)
        setContentView(root)
        twoFourState(two, row)
    }

    private fun matchWrap() = LinearLayout.LayoutParams(-1, -2).apply { topMargin = 5 }
    private fun twoFourState(selected: Button, row: LinearLayout) {
        for (i in 0 until row.childCount) {
            val b = row.getChildAt(i) as Button
            b.alpha = if (b === selected) 1f else .65f
        }
    }

    private fun pickImage() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            type = "image/*"
            addCategory(Intent.CATEGORY_OPENABLE)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivityForResult(intent, 101)
    }

    @Deprecated("Legacy result API retained for broad Android compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 101 && resultCode == Activity.RESULT_OK) {
            val uri = data?.data ?: return
            try {
                contentResolver.openInputStream(uri).use { input ->
                    source = BitmapFactory.decodeStream(input)
                }
                result = null
                preview.setImageBitmap(source)
                upscale.isEnabled = source != null
                findSaveButton()?.isEnabled = false
                status.text = source?.let { "Loaded ${it.width} × ${it.height}. Choose 2× or 4×." } ?: "Could not read image."
            } catch (e: Exception) {
                status.text = "Could not open this image: ${e.message}"
            }
        }
    }

    private fun runUpscale() {
        val input = source ?: return
        upscale.isEnabled = false
        status.text = "Enhancing on this device…"
        executor.execute {
            try {
                val w = (input.width.toLong() * factor).coerceAtMost(8192).toInt()
                val h = (input.height.toLong() * factor).coerceAtMost(8192).toInt()
                val scaled = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(scaled)
                val paint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
                canvas.drawBitmap(input, null, Rect(0, 0, w, h), paint)
                val sharpened = sharpen(scaled)
                runOnUiThread {
                    result = sharpened
                    preview.setImageBitmap(sharpened)
                    upscale.isEnabled = true
                    findSaveButton()?.isEnabled = true
                    status.text = "Done: ${w} × ${h}. Save the enhanced image to Gallery."
                }
            } catch (e: Exception) {
                runOnUiThread {
                    upscale.isEnabled = true
                    status.text = "Enhancement failed: ${e.message}"
                }
            }
        }
    }

    // Lightweight unsharp-mask pass; keeps processing fully offline.
    private fun sharpen(bitmap: Bitmap): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        if (w < 3 || h < 3 || w.toLong() * h > 12_000_000L) return bitmap
        val src = IntArray(w * h)
        val dst = IntArray(w * h)
        bitmap.getPixels(src, 0, w, 0, 0, w, h)
        for (y in 1 until h - 1) for (x in 1 until w - 1) {
            val i = y * w + x
            val c = src[i]
            val r = Color.red(c) * 5 - Color.red(src[i-1]) - Color.red(src[i+1]) - Color.red(src[i-w]) - Color.red(src[i+w])
            val g = Color.green(c) * 5 - Color.green(src[i-1]) - Color.green(src[i+1]) - Color.green(src[i-w]) - Color.green(src[i+w])
            val b = Color.blue(c) * 5 - Color.blue(src[i-1]) - Color.blue(src[i+1]) - Color.blue(src[i-w]) - Color.blue(src[i+w])
            dst[i] = Color.argb(Color.alpha(c), r.coerceIn(0,255), g.coerceIn(0,255), b.coerceIn(0,255))
        }
        for (x in 0 until w) { dst[x] = src[x]; dst[(h-1)*w+x] = src[(h-1)*w+x] }
        for (y in 0 until h) { dst[y*w] = src[y*w]; dst[y*w+w-1] = src[y*w+w-1] }
        return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).also { it.setPixels(dst, 0, w, 0, 0, w, h) }
    }

    private fun findSaveButton(): Button? {
        val root = (findViewById<View>(android.R.id.content) as? android.view.ViewGroup) ?: return null
        fun search(v: android.view.View): Button? {
            if (v is Button && v.tag == "save") return v
            if (v is android.view.ViewGroup) for (i in 0 until v.childCount) search(v.getChildAt(i))?.let { return it }
            return null
        }
        return search(root)
    }

    private fun saveResult() {
        val bitmap = result ?: return
        try {
            val values = android.content.ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "NEXUS_AI5_${System.currentTimeMillis()}.png")
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/NEXUS AI 5")
            }
            val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: throw IllegalStateException("Gallery did not accept the image")
            contentResolver.openOutputStream(uri).use { out ->
                if (out == null || !bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                    throw IllegalStateException("Could not write image")
                }
            }
            status.text = "Saved to Pictures / NEXUS AI 5."
        } catch (e: Exception) {
            status.text = "Save failed: ${e.message}"
        }
    }

    override fun onDestroy() {
        executor.shutdown()
        super.onDestroy()
    }
}
