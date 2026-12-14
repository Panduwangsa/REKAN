package com.mycompany.rekan.model;

/**
 * Subclass kendaraan bertipe Sepeda Listrik dengan atribut khusus kapasitas baterai (Wh).
 */
public class SepedaListrik extends Kendaraan {
    private static final long serialVersionUID = 1L;

    private int kapasitasBaterai;

    public SepedaListrik(String platNomor, String merk, int tahunKeluaran, int biayaSewa, int kapasitasBaterai) {
        super(platNomor, merk, tahunKeluaran, biayaSewa);
        if (kapasitasBaterai <= 0) {
            throw new IllegalArgumentException("Kapasitas baterai (Wh) harus lebih dari 0.");
        }
        this.kapasitasBaterai = kapasitasBaterai;
    }

    public int getKapasitasBaterai() {
        return kapasitasBaterai;
    }

    @Override
    public String getInfoTeks() {
        String teksStatus = this.statusDipinjam ? "Dipinjam" : "Tersedia";
        return String.format("[Sepeda Listrik] %s | %s (%d) | Rp%d/hari | %d Wh | [%s]",
                this.platNomor, this.merk, this.tahunKeluaran, this.biayaSewa, this.kapasitasBaterai, teksStatus);
    }

    @Override
    public void hitungDendaKeterlambatan() {
        System.out.println("-> Aturan Denda Sepeda Listrik: Rp10.000 / jam keterlambatan.");
    }
}