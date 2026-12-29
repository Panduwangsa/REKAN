package com.mycompany.rekan.model;

import java.io.Serializable;

/**
 * Kelas abstrak induk yang merepresentasikan entitas kendaraan pada sistem REKAN.
 * Mengimplementasikan {@link Serializable} untuk mendukung persistensi data berbasis File I/O.
 *
 * @author Muhammad Pandu Wangsa
 * @version 2.0
 */
public abstract class Kendaraan implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final int TAHUN_KELUARAN_MINIMAL = 1980;
    public static final int TAHUN_KELUARAN_MAKSIMAL = 2026;
    public static final int BIAYA_SEWA_MINIMAL = 10000;

    protected String platNomor;
    protected String merk;
    protected int tahunKeluaran;
    protected int biayaSewa;
    protected boolean statusDipinjam = false;

    /**
     * Membuat objek kendaraan baru dengan penegakan aturan validasi domain.
     *
     * @param platNomor     nomor polisi kendaraan (wajib diisi)
     * @param merk          merk dan tipe kendaraan (wajib diisi)
     * @param tahunKeluaran tahun produksi kendaraan (1980–2026)
     * @param biayaSewa     tarif sewa per hari (minimal Rp10.000)
     * @throws IllegalArgumentException jika ada parameter yang melanggar aturan bisnis
     */
    public Kendaraan(String platNomor, String merk, int tahunKeluaran, int biayaSewa) {
        if (platNomor == null || platNomor.isBlank()) {
            throw new IllegalArgumentException("Plat nomor kendaraan tidak boleh kosong.");
        }
        if (merk == null || merk.isBlank()) {
            throw new IllegalArgumentException("Merk kendaraan tidak boleh kosong.");
        }
        if (tahunKeluaran < TAHUN_KELUARAN_MINIMAL || tahunKeluaran > TAHUN_KELUARAN_MAKSIMAL) {
            throw new IllegalArgumentException(
                    "Tahun keluaran harus antara " + TAHUN_KELUARAN_MINIMAL
                    + " dan " + TAHUN_KELUARAN_MAKSIMAL + ".");
        }
        if (biayaSewa < BIAYA_SEWA_MINIMAL) {
            throw new IllegalArgumentException(
                    "Biaya sewa minimal Rp" + BIAYA_SEWA_MINIMAL + " per hari.");
        }

        this.platNomor = platNomor.trim().toUpperCase();
        this.merk = merk.trim();
        this.tahunKeluaran = tahunKeluaran;
        this.biayaSewa = biayaSewa;
    }

    public String getPlatNomor() { return this.platNomor; }
    public String getMerk() { return this.merk; }
    public int getTahunKeluaran() { return this.tahunKeluaran; }
    public int getBiayaSewa() { return this.biayaSewa; }
    public boolean getStatusDipinjam() { return this.statusDipinjam; }
    public void setStatusDipinjam(boolean statusDipinjam) { this.statusDipinjam = statusDipinjam; }

    public String getInfoTeks() {
        String teksStatus = this.statusDipinjam ? "Dipinjam" : "Tersedia";
        return String.format("Plat: %s | Merk: %s (%d) | Rp%d/hari | [%s]",
                this.platNomor, this.merk, this.tahunKeluaran, this.biayaSewa, teksStatus);
    }

    public String getDetailLengkap() {
        String teksStatus = this.statusDipinjam ? "Sedang Dipinjam" : "Tersedia untuk Disewa";
        return getInfoTeks()
                + "\nPlat Nomor : " + this.platNomor
                + "\nMerk       : " + this.merk
                + "\nTahun      : " + this.tahunKeluaran
                + "\nTarif Sewa : Rp" + this.biayaSewa + "/hari"
                + "\nStatus     : " + teksStatus;
    }

    public void tampilkanInfo() {
        System.out.println(getInfoTeks());
    }

    public void caraSewa() {
        System.out.println("Kendaraan disewa dengan menyerahkan identitas asli di loket REKAN.");
    }

    public abstract void hitungDendaKeterlambatan();
}