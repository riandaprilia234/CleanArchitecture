package com.rianda.tehkota.utils

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.widget.Toast
import androidx.core.content.FileProvider
import com.rianda.tehkota.data.local.entity.TransaksiWithDetail
import java.io.File
import java.io.FileOutputStream

object PdfReceiptGenerator {

    /**
     * Generates a thermal-style PDF receipt for a transaction and opens the system Share sheet (WhatsApp, etc.)
     */
    fun generateAndShareReceipt(
        context: Context,
        transaksiWithDetail: TransaksiWithDetail,
        cashierName: String = "Kasir Teh Kota",
        outletId: String = "TK-01"
    ): File? {
        val transaksi = transaksiWithDetail.transaksi
        val items = transaksiWithDetail.details

        // Dynamic height based on number of items
        val pageWidth = 320
        val baseHeight = 380
        val itemHeight = 35 * items.size
        val pageHeight = baseHeight + itemHeight

        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = document.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        // Paints
        val paintTitle = Paint().apply {
            color = Color.BLACK
            textSize = 16f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        val paintSubtitle = Paint().apply {
            color = Color.DKGRAY
            textSize = 9f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }

        val paintText = Paint().apply {
            color = Color.BLACK
            textSize = 10f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        }

        val paintTextBold = Paint().apply {
            color = Color.BLACK
            textSize = 10f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }

        val paintTextRight = Paint().apply {
            color = Color.BLACK
            textSize = 10f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            textAlign = Paint.Align.RIGHT
        }

        val paintTextBoldRight = Paint().apply {
            color = Color.BLACK
            textSize = 11f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }

        val paintDotted = Paint().apply {
            color = Color.LTGRAY
            strokeWidth = 1f
        }

        var y = 28f
        val centerX = (pageWidth / 2).toFloat()
        val leftMargin = 15f
        val rightMargin = (pageWidth - 15).toFloat()

        // 1. Header
        canvas.drawText("TEH KOTA", centerX, y, paintTitle)
        y += 14f
        canvas.drawText("OrderFlow POS - Outlet $outletId", centerX, y, paintSubtitle)
        y += 12f
        canvas.drawText("Kesegaran Asli Teh Indonesia", centerX, y, paintSubtitle)
        y += 16f

        // Separator
        canvas.drawLine(leftMargin, y, rightMargin, y, paintDotted)
        y += 16f

        // 2. Transaction Info
        canvas.drawText("No. Struk : #TK-${transaksi.id_transaksi}", leftMargin, y, paintText)
        y += 14f
        canvas.drawText("Waktu     : ${DateUtils.formatReceiptDateTime(transaksi.waktu_transaksi)}", leftMargin, y, paintText)
        y += 14f
        canvas.drawText("Kasir     : $cashierName", leftMargin, y, paintText)
        y += 14f
        canvas.drawText("Metode    : ${transaksi.metode_bayar}", leftMargin, y, paintText)
        y += 16f

        // Separator
        canvas.drawLine(leftMargin, y, rightMargin, y, paintDotted)
        y += 16f

        // 3. Item List
        for (item in items) {
            val menuName = item.menu?.nama_menu ?: "Item #${item.detail.id_produk}"
            val topping = item.detail.catatan_topping
            val qty = item.detail.qty
            val subtotal = CurrencyUtils.formatRupiah(item.detail.subtotal)

            canvas.drawText(menuName, leftMargin, y, paintTextBold)
            y += 13f

            val detailLine = if (topping.isNotEmpty() && topping != "Normal") {
                "$qty x ${CurrencyUtils.formatRupiah(item.detail.subtotal / qty)} ($topping)"
            } else {
                "$qty x ${CurrencyUtils.formatRupiah(item.detail.subtotal / qty)}"
            }
            canvas.drawText(detailLine, leftMargin, y, paintSubtitle.apply { textAlign = Paint.Align.LEFT })
            canvas.drawText(subtotal, rightMargin, y, paintTextRight)
            y += 18f
        }

        // Separator
        canvas.drawLine(leftMargin, y, rightMargin, y, paintDotted)
        y += 18f

        // 4. Totals & Payment
        canvas.drawText("TOTAL TAGIHAN", leftMargin, y, paintTextBold)
        canvas.drawText(CurrencyUtils.formatRupiah(transaksi.total_tagihan), rightMargin, y, paintTextBoldRight)
        y += 16f

        if (transaksi.metode_bayar.equals("Tunai", ignoreCase = true)) {
            canvas.drawText("Uang Diterima", leftMargin, y, paintText)
            canvas.drawText(CurrencyUtils.formatRupiah(transaksi.uang_diterima), rightMargin, y, paintTextRight)
            y += 14f
            canvas.drawText("Kembalian", leftMargin, y, paintText)
            canvas.drawText(CurrencyUtils.formatRupiah(transaksi.kembalian), rightMargin, y, paintTextRight)
            y += 16f
        } else {
            canvas.drawText("Status QRIS", leftMargin, y, paintText)
            canvas.drawText("LUNAS (Digital)", rightMargin, y, paintTextRight)
            y += 16f
        }

        // Separator
        canvas.drawLine(leftMargin, y, rightMargin, y, paintDotted)
        y += 18f

        // 5. Footer
        canvas.drawText("Terima kasih atas kunjungan Anda!", centerX, y, paintSubtitle.apply { textAlign = Paint.Align.CENTER })
        y += 12f
        canvas.drawText("Simpan struk ini sebagai bukti pembayaran sah", centerX, y, paintSubtitle)

        document.finishPage(page)

        // Save to File
        val receiptsDir = File(context.cacheDir, "receipts")
        if (!receiptsDir.exists()) {
            receiptsDir.mkdirs()
        }

        val pdfFile = File(receiptsDir, "struk_tehkota_${transaksi.id_transaksi}.pdf")
        try {
            val fileOutputStream = FileOutputStream(pdfFile)
            document.writeTo(fileOutputStream)
            fileOutputStream.close()
            document.close()

            sharePdf(context, pdfFile, transaksi.id_transaksi)
            return pdfFile
        } catch (e: Exception) {
            e.printStackTrace()
            document.close()
            Toast.makeText(context, "Gagal membuat PDF struk: ${e.message}", Toast.LENGTH_SHORT).show()
            return null
        }
    }

    private fun sharePdf(context: Context, file: File, transactionId: Long) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(
                Intent.EXTRA_TEXT,
                "Struk Pembayaran Teh Kota #TK-$transactionId\nTerima kasih telah berbelanja!"
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val chooser = Intent.createChooser(shareIntent, "Bagikan Struk Transaksi ke...")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }
}
