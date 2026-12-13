package com.kedaioma.dao;

/** Galat akses data. Pesannya sudah siap ditampilkan oleh lapisan view. */
public class DaoException extends RuntimeException {

    public DaoException(String pesan) {
        super(pesan);
    }

    public DaoException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}
