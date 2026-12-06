package com.mkflights.ticket

import android.content.ContentValues
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.provider.MediaStore
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.mkflights.ticket.databinding.ActivityPdfPreviewBinding
import java.io.File

class PdfPreviewActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_PDF_PATH = "extra_pdf_path"
        const val EXTRA_PNR = "extra_pnr"
    }

    private lateinit var binding: ActivityPdfPreviewBinding
    private lateinit var pdfFile: File
    private var pnr: String = "TICKET"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPdfPreviewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = false
        val topBase = binding.previewTopBar.paddingTop
        val bottomBase = binding.previewBottomBar.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            binding.previewTopBar.updatePadding(top = topBase + bars.top)
            binding.previewBottomBar.updatePadding(bottom = bottomBase + bars.bottom)
            insets
        }

        val path = intent.getStringExtra(EXTRA_PDF_PATH)
        pnr = intent.getStringExtra(EXTRA_PNR) ?: "TICKET"
        if (path.isNullOrBlank()) {
            finish()
            return
        }
        pdfFile = File(path)
        binding.tvPreviewTitle.text = "تذكرة MK Flights • $pnr"

        renderPreview()

        binding.btnBack.setOnClickListener { finish() }
        binding.btnSharePdf.setOnClickListener { sharePdf() }
        binding.btnSaveDownloads.setOnClickListener { saveToDownloads() }
    }

    private fun renderPreview() {
        try {
            val fd = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY)
            val renderer = PdfRenderer(fd)
            val page = renderer.openPage(0)
            val scale = 3
            val bitmap = Bitmap.createBitmap(
                page.width * scale,
                page.height * scale,
                Bitmap.Config.ARGB_8888
            )
            bitmap.eraseColor(Color.WHITE)
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            binding.ivPdfPage.setImageBitmap(bitmap)
            page.close()
            renderer.close()
            fd.close()
        } catch (e: Exception) {
            Toast.makeText(this, "تعذر عرض المعاينة: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun sharePdf() {
        val uri = FileProvider.getUriForFile(
            this,
            "${packageName}.fileprovider",
            pdfFile
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "MK Flights Ticket - $pnr")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(shareIntent, "مشاركة التذكرة PDF"))
    }

    private fun saveToDownloads() {
        val fileName = "MK_Flights_${pnr}.pdf"
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/MK Flights")
                }
                val uri = contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    contentResolver.openOutputStream(uri)?.use { out ->
                        pdfFile.inputStream().use { input -> input.copyTo(out) }
                    }
                    Toast.makeText(this, "تم الحفظ في التنزيلات/MK Flights", Toast.LENGTH_LONG).show()
                }
            } else {
                val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                val dest = File(downloadsDir, fileName)
                pdfFile.copyTo(dest, overwrite = true)
                Toast.makeText(this, "تم الحفظ: ${dest.absolutePath}", Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "فشل الحفظ: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
        }
    }
}
