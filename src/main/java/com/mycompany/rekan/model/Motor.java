package com.mycompany.rekan.model;

/**
 * Subclass kendaraan bertipe Motor dengan atribut khusus jenis transmisi.
 */
public class Motor extends Kendaraan {
    private static final long serialVersionUID = 1L;

    private String jenisTransmisi;

    public Motor(String platNomor, String merk, int tahunKeluaran, int biayaSewa, String jenisTransmisi) {
        super(platNomor, merk, tahunKeluaran, biayaSewa);
        if (jenisTransmisi == null || jenisTransmisi.isBlank()) {
            throw new IllegalArgumentException("Jenis transmisi motor tidak boleh kosong.");
        }
        this.jenisTransmisi = jenisTransmisi.trim();
    }

    public String getJenisTransmisi() {
        return jenisTransmisi;
    }

    @Override
    public String getInfoTeks() {
        String teksStatus = this.statusDipinjam ? "Dipinjam" : "Tersedia";
        return String.format("[Motor] %s | %s (%d) | Rp%d/hari | %s | [%s]",
                this.platNomor, this.merk, this.tahunKeluaran, this.biayaSewa, this.jenisTransmisi, teksStatus);
    }

    @Override
    public void hitungDendaKeterlambatan() {
        System.out.println("-> Aturan Denda Motor: Rp15.000 / jam keterlambatan.");
    }
}