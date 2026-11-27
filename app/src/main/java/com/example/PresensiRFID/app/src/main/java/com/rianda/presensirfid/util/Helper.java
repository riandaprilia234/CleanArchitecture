package com.rianda.presensirfid.util;

public final class Helper {

    public static final long PIN_ROTASI_MS = 60_000L; // sejalan dengan 60000 di rules

    private static final String KARAKTER_KODE = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();
    private Helper() {}

public static String uid() {
    return FirebaseAuth.getInstance().getCurrentUser().getUid();
}

public static String nz(String s) {
    return s == null ? "" : s;
}

public static String buatPin() {
    return String.format("%06d", RANDOM.nextInt(1_000_000));
}

public static String buatKodeMk() {
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < 6; i++) {
        sb.append(KARAKTER_KODE.charAt(RANDOM.nextInt(KARAKTER_KODE.length())));
    }
    return sb.toString();
}

public static void catatLog(String aksi, String detail) {
    if (FirebaseAuth.getInstance().getCurrentUser() == null) return;
    Map<String, Object> data = new HashMap<>();
    data.put("aktor", uid());
    data.put("aksi", aksi);
    data.put("detail", detail);
    data.put("waktu", ServerValue.TIMESTAMP);
    Ref.logAktivitas().push().setValue(data);
}

public static void pindahKe(Context c, Class<?> kelas) {
    Intent i = new Intent(c, kelas);
    i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
    c.startActivity(i);
}

public static void toast(Context c, String pesan) {
    Toast.makeText(c, pesan, Toast.LENGTH_SHORT).show();
}
}
