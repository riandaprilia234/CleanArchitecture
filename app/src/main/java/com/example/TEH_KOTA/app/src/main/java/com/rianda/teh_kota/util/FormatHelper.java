package com.rianda.teh_kota.util;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class FormatHelper {

    private static final Locale LOCALE_ID = new Locale("in", "ID");

    public static String formatRupiah(double amount) {
        NumberFormat formatter = NumberFormat.getCurrencyInstance(LOCALE_ID);
        formatter.setMaximumFractionDigits(0);
        String formatted = formatter.format(amount);
        // Replace Rp by Rp. with clean spacing
        return formatted.replace("Rp", "Rp ").trim();
    }

    public static String formatDateTime(long timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, HH:mm", LOCALE_ID);
        return sdf.format(new Date(timestamp));
    }

    public static String formatDateOnly(long timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy", LOCALE_ID);
        return sdf.format(new Date(timestamp));
    }

    public static String formatTimeOnly(long timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", LOCALE_ID);
        return sdf.format(new Date(timestamp));
    }

    public static long getStartOfToday() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    public static long getEndOfToday() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        return cal.getTimeInMillis();
    }
}
