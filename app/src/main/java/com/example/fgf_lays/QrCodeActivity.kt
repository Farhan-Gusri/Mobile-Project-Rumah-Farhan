
package com.example.fgf_lays

import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.fgf_lays.databinding.ActivityQrCodeBinding
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

class QrCodeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityQrCodeBinding

    companion object {
        const val EXTRA_EVENT_NAME = "event_name"
        const val EXTRA_EVENT_DATE = "event_date"
        const val EXTRA_EVENT_LOCATION = "event_location"
        const val EXTRA_EVENT_STATUS = "event_status"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityQrCodeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val nama = intent.getStringExtra(EXTRA_EVENT_NAME) ?: ""
        val tanggal = intent.getStringExtra(EXTRA_EVENT_DATE) ?: ""
        val lokasi = intent.getStringExtra(EXTRA_EVENT_LOCATION) ?: ""
        val status = intent.getStringExtra(EXTRA_EVENT_STATUS) ?: ""

        binding.tvEventName.text = nama

        binding.tvEventId.text = """
            Tanggal: $tanggal
            Lokasi: $lokasi
            Status: $status
        """.trimIndent()

        if (nama.isNotBlank()) {
            generateQRCode(nama, tanggal, lokasi, status)
        } else {
            Toast.makeText(
                this,
                "Data event tidak ditemukan",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun generateQRCode(
        nama: String,
        tanggal: String,
        lokasi: String,
        status: String
    ) {
        try {
            val qrContent = """
                FGF-LAY'S EVENT
                Nama: $nama
                Tanggal: $tanggal
                Lokasi: $lokasi
                Status: $status
            """.trimIndent()

            val hints = hashMapOf<EncodeHintType, Any>(
                EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.H,
                EncodeHintType.MARGIN to 2
            )

            val bitMatrix = QRCodeWriter().encode(
                qrContent,
                BarcodeFormat.QR_CODE,
                800,
                800,
                hints
            )

            val bitmap = Bitmap.createBitmap(
                bitMatrix.width,
                bitMatrix.height,
                Bitmap.Config.RGB_565
            )

            for (x in 0 until bitMatrix.width) {
                for (y in 0 until bitMatrix.height) {
                    bitmap.setPixel(
                        x,
                        y,
                        if (bitMatrix[x, y]) Color.BLACK
                        else Color.WHITE
                    )
                }
            }

            binding.ivQrCode.setImageBitmap(bitmap)

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Gagal membuat QR Code: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
