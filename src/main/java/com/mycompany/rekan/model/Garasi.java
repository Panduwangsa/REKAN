package com.mycompany.rekan.model;

/**
 * Merepresentasikan fasilitas garasi utama milik sistem rental kendaraan.
 *
 * @author Muhammad Pandu Wangsa
 * @version 2.0
 */
public class Garasi {
    private String namaGarasi;
    private int kapasitasUnit;

    public Garasi(String namaGarasi, int kapasitasUnit) {
        this.namaGarasi = namaGarasi;
        this.kapasitasUnit = kapasitasUnit;
    }

    public void bukaGarasi() {
        System.out.println("-> [" + namaGarasi + "] dibuka. Kapasitas maksimal: " + kapasitasUnit + " unit.");
    }

    public String getNamaGarasi() {
        return namaGarasi;
    }

    public int getKapasitasUnit() {
        return kapasitasUnit;
    }
}