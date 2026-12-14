package com.mycompany.rekan.model;

/**
 * Subclass kendaraan bertipe Mobil dengan atribut khusus jumlah kursi.
 */
public class Mobil extends Kendaraan {
    private static final long serialVersionUID = 1L;
    private static final int KURSI_MINIMAL = 2;

    private int jumlahKursi;

    public Mobil(String platNomor, String merk, int tahunKeluaran, int biayaSewa, int jumlahKursi) {
        super(platNomor, merk, tahunKeluaran, biayaSewa);
        if (jumlahKursi < KURSI_MINIMAL) {
            throw new IllegalArgumentException("Jumlah kursi mobil minimal " + KURSI_MINIMAL + ".");
        }
        this.jumlahKursi = jumlahKursi;
    }

    public int getJumlahKursi() {
        return jumlahKursi;
    }

    @Override
    public String getInfoTeks() {
        String teksStatus = this.statusDipinjam ? "Dipinjam" : "Tersedia";
        return String.format("[Mobil] %s | %s (%d) | Rp%d/hari | %d Kursi | [%s]",
                this.platNomor, this.merk, this.tahunKeluaran, this.biayaSewa, this.jumlahKursi, teksStatus);
    }

    @Override
    public void hitungDendaKeterlambatan() {
        System.out.println("-> Aturan Denda Mobil: Rp50.000 / jam keterlambatan.");
    }
}