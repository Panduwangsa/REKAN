

package com.mycompany.rekan;

import com.mycompany.rekan.Kendaraan;

public class SepedaListrik extends Kendaraan {
    private int kapasitasBaterai; 

    public SepedaListrik(String platNomor, String merk, int tahunKeluaran, int biayaSewa, int kapasitasBaterai) throws Exception {
        super(platNomor, merk, tahunKeluaran, biayaSewa);
        this.kapasitasBaterai = kapasitasBaterai;
    }

    public int getKapasitasBaterai() { return this.kapasitasBaterai; }
    public void setKapasitasBaterai(int kapasitasBaterai) { this.kapasitasBaterai = kapasitasBaterai; }

    @Override
    public void tampilkanInfo() {
        String teksStatus = this.getStatusDipinjam() ? "Dipinjam" : "Tersedia";
        System.out.printf("[Sepeda Listrik] Plat: %-7s | Merk: %-12s | Tahun: %d | Sewa: Rp%-7d | Baterai: %d Wh | Status: %s\n",
            this.getPlatNomor(), this.getMerk(), this.getTahunKeluaran(), this.getBiayaSewa(), this.kapasitasBaterai, teksStatus);
    }
     
    @Override
    public String getInfoTeks() {
        String teksStatus = this.getStatusDipinjam() ? "Dipinjam" : "Tersedia";
        return String.format("[Sepeda Listrik] %s | %s (%d) | Rp%d/hari | %d Wh | [%s]",
            this.getPlatNomor(), this.getMerk(), this.getTahunKeluaran(), this.getBiayaSewa(), this.kapasitasBaterai, teksStatus);
    }
    @Override
    public void caraSewa() { System.out.println("-> Syarat Sewa Sepeda Listrik: Jaminan Kartu Pelajar dan KTP."); }

    @Override
    public void hitungDendaKeterlambatan() { System.out.println("-> Denda Sepeda Listrik: Rp 10.000 / hari."); }
}