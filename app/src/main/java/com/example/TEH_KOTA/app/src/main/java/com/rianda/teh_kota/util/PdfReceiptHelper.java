package com.rianda.teh_kota.util;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.ParcelFileDescriptor;
import android.print.PageRange;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintDocumentInfo;
import android.print.PrintManager;
import android.widget.Toast;

import com.rianda.teh_kota.data.entity.DetailTransaksiEntity;
import com.rianda.teh_kota.data.entity.TransaksiEntity;
import com.rianda.teh_kota.data.entity.UserEntity;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;

public class PdfReceiptHelper {

    public static File generateReceiptPdf(
            Context context,
            TransaksiEntity transaksi,
            List<DetailTransaksiEntity> detailList,
            UserEntity kasir
    ) {
        PdfDocument document = new PdfDocument();

        int pageWidth = 350;
        int dynamicHeight = 450 + (detailList != null ? detailList.size() * 40 : 0);
        int pageHeight = Math.max(550, dynamicHeight);

        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        Paint paint = new Paint();
        paint.setAntiAlias(true);

        // Background
        paint.setColor(Color.WHITE);
        canvas.drawRect(0, 0, pageWidth, pageHeight, paint);

        int y = 35;

        // Title Header
        paint.setColor(Color.parseColor("#1B5E20")); // Teh Kota Green
        paint.setTextSize(18);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("TEH KOTA", pageWidth / 2f, y, paint);

        y += 18;
        paint.setColor(Color.parseColor("#4E7D55"));
        paint.setTextSize(10);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
        canvas.drawText("Segarnya Asli, Manisnya Pas", pageWidth / 2f, y, paint);

        y += 15;
        paint.setColor(Color.DKGRAY);
        String outlet = kasir != null && kasir.getId_outlet() != null ? kasir.getId_outlet() : "OUTLET-01";
        canvas.drawText("Outlet: " + outlet, pageWidth / 2f, y, paint);

        // Divider
        y += 15;
        paint.setColor(Color.LTGRAY);
        paint.setStrokeWidth(1.2f);
        canvas.drawLine(20, y, pageWidth - 20, y, paint);

        // Metadata
        y += 20;
        paint.setColor(Color.BLACK);
        paint.setTextSize(10);
        paint.setTextAlign(Paint.Align.LEFT);
        canvas.drawText("No. Struk : #" + transaksi.getId_transaksi(), 20, y, paint);

        y += 15;
        canvas.drawText("Tanggal   : " + FormatHelper.formatDateTime(transaksi.getWaktu_transaksi()), 20, y, paint);

        y += 15;
        String kasirName = kasir != null ? kasir.getNama() : "Kasir";
        canvas.drawText("Kasir     : " + kasirName, 20, y, paint);

        y += 15;
        canvas.drawText("Metode    : " + transaksi.getMetode_bayar(), 20, y, paint);

        // Divider
        y += 15;
        paint.setColor(Color.LTGRAY);
        canvas.drawLine(20, y, pageWidth - 20, y, paint);

        // Items Header
        y += 18;
        paint.setColor(Color.DKGRAY);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        canvas.drawText("ITEM PESANAN", 20, y, paint);
        paint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText("SUBTOTAL", pageWidth - 20, y, paint);

        y += 8;
        paint.setColor(Color.LTGRAY);
        canvas.drawLine(20, y, pageWidth - 20, y, paint);

        // Item Rows
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
        if (detailList != null) {
            for (DetailTransaksiEntity item : detailList) {
                y += 20;
                paint.setColor(Color.BLACK);
                paint.setTextAlign(Paint.Align.LEFT);
                String itemName = item.getNama_produk() != null ? item.getNama_produk() : "Produk";
                canvas.drawText(itemName + " (x" + item.getQty() + ")", 20, y, paint);

                paint.setTextAlign(Paint.Align.RIGHT);
                canvas.drawText(FormatHelper.formatRupiah(item.getSubtotal()), pageWidth - 20, y, paint);

                if (item.getCatatan_topping() != null && !item.getCatatan_topping().trim().isEmpty() && !item.getCatatan_topping().equalsIgnoreCase("Normal")) {
                    y += 14;
                    paint.setColor(Color.GRAY);
                    paint.setTextSize(9);
                    paint.setTextAlign(Paint.Align.LEFT);
                    canvas.drawText("  - " + item.getCatatan_topping(), 20, y, paint);
                    paint.setTextSize(10);
                }
            }
        }

        // Divider
        y += 18;
        paint.setColor(Color.LTGRAY);
        canvas.drawLine(20, y, pageWidth - 20, y, paint);

        // Totals
        y += 22;
        paint.setColor(Color.BLACK);
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        canvas.drawText("Total Tagihan", 20, y, paint);
        paint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText(FormatHelper.formatRupiah(transaksi.getTotal_tagihan()), pageWidth - 20, y, paint);

        y += 18;
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
        paint.setTextAlign(Paint.Align.LEFT);
        canvas.drawText("Uang Diterima", 20, y, paint);
        paint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText(FormatHelper.formatRupiah(transaksi.getUang_diterima()), pageWidth - 20, y, paint);

        y += 18;
        paint.setTextAlign(Paint.Align.LEFT);
        canvas.drawText("Kembalian", 20, y, paint);
        paint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText(FormatHelper.formatRupiah(transaksi.getKembalian()), pageWidth - 20, y, paint);

        // Footer
        y += 30;
        paint.setColor(Color.LTGRAY);
        canvas.drawLine(20, y, pageWidth - 20, y, paint);

        y += 20;
        paint.setColor(Color.parseColor("#1B5E20"));
        paint.setTextSize(11);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("Terima Kasih atas Kunjungan Anda!", pageWidth / 2f, y, paint);

        y += 15;
        paint.setColor(Color.GRAY);
        paint.setTextSize(9);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
        canvas.drawText("Simpan struk ini sebagai bukti pembayaran sah.", pageWidth / 2f, y, paint);

        document.finishPage(page);

        // Save PDF file
        File pdfDir = new File(context.getCacheDir(), "receipts");
        if (!pdfDir.exists()) {
            pdfDir.mkdirs();
        }

        File file = new File(pdfDir, "Struk_TehKota_" + transaksi.getId_transaksi() + ".pdf");
        try (FileOutputStream fos = new FileOutputStream(file)) {
            document.writeTo(fos);
        } catch (IOException e) {
            e.printStackTrace();
            document.close();
            return null;
        } finally {
            document.close();
        }

        return file;
    }

    // Mencetak Struk ke Printer Thermal POS / Android Print Manager
    public static void printReceiptPdf(Context context, File pdfFile, TransaksiEntity transaksi) {
        if (pdfFile == null || !pdfFile.exists()) {
            Toast.makeText(context, "File dokumen nota tidak ditemukan", Toast.LENGTH_SHORT).show();
            return;
        }

        PrintManager printManager = (PrintManager) context.getSystemService(Context.PRINT_SERVICE);
        if (printManager == null) {
            Toast.makeText(context, "Layanan Print Manager tidak tersedia", Toast.LENGTH_SHORT).show();
            return;
        }

        final String jobName = "Nota_TehKota_" + (transaksi != null ? transaksi.getId_transaksi() : System.currentTimeMillis());

        printManager.print(jobName, new PrintDocumentAdapter() {
            @Override
            public void onLayout(PrintAttributes oldAttributes, PrintAttributes newAttributes, CancellationSignal cancellationSignal, LayoutResultCallback callback, Bundle extras) {
                if (cancellationSignal.isCanceled()) {
                    callback.onLayoutCancelled();
                    return;
                }

                PrintDocumentInfo info = new PrintDocumentInfo.Builder(jobName + ".pdf")
                        .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                        .setPageCount(1)
                        .build();

                callback.onLayoutFinished(info, true);
            }

            @Override
            public void onWrite(PageRange[] pages, ParcelFileDescriptor destination, CancellationSignal cancellationSignal, WriteResultCallback callback) {
                try (InputStream input = new FileInputStream(pdfFile);
                     OutputStream output = new FileOutputStream(destination.getFileDescriptor())) {

                    byte[] buf = new byte[1024];
                    int bytesRead;
                    while ((bytesRead = input.read(buf)) > 0) {
                        if (cancellationSignal.isCanceled()) {
                            callback.onWriteCancelled();
                            return;
                        }
                        output.write(buf, 0, bytesRead);
                    }

                    callback.onWriteFinished(new PageRange[]{PageRange.ALL_PAGES});
                } catch (Exception e) {
                    callback.onWriteFailed(e.getMessage());
                }
            }
        }, new PrintAttributes.Builder().build());
    }
}
