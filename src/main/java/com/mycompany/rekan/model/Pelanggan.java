package com.mycompany.rekan.model;

import java.io.Serializable;

/**
 * Merepresentasikan entitas pelanggan penyewa kendaraan pada sistem REKAN.
 * Menegakkan aturan validasi format NIK (6–16 digit angka) dan panjang minimal nama.
 *
 * @author Muhammad Pandu Wangsa
 * @version 2.0
 */
public class Pelanggan implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final String POLA_NIK = "\\d{6,16}";
    public static final int PANJANG_MINIMAL_NAMA = 3;

    private String nik;
    private String nama;

    /**
     * Membuat objek pelanggan baru setelah memvalidasi NIK dan nama lengkap.
     *
     * @param nik  nomor induk pelanggan (6 hingga 16 digit angka)
     * @param nama nama lengkap pelanggan (minimal 3 karakter)
     * @throws IllegalArgumentException jika format NIK atau nama tidak valid
     */
    public Pelanggan(String nik, String nama) {
        if (nik == null || !nik.trim().matches(POLA_NIK)) {
            throw new IllegalArgumentException("NIK harus berupa angka sebanyak 6 sampai 16 digit.");
        }
        if (nama == null || nama.trim().length() < PANJANG_MINIMAL_NAMA) {
            throw new IllegalArgumentException("Nama pelanggan minimal " + PANJANG_MINIMAL_NAMA + " karakter.");
        }
        this.nik = nik.trim();
        this.nama = nama.trim();
    }

    public String getNik() { return nik; }
    public String getNama() { return nama; }

    @Override
    public String toString() {
        return nik + " — " + nama;
    }
}