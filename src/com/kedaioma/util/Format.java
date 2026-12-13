package com.kedaioma.util;

/** Pemformat tampilan yang dipakai bersama oleh form. */
public final class Format {

    private Format() {
    }

    /** Contoh: 15000 menjadi "Rp15,000" (mengikuti locale sistem). */
    public static String rupiah(long nilai) {
        return "Rp" + String.format("%,d", nilai);
    }
}
