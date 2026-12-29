package com.mycompany.rekan.model;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;

/**
 * Layanan pencatatan transaksi penyewaan kendaraan dan penulisan log ke berkas teks.
 *
 * @author Muhammad Pandu Wangsa
 * @version 2.0
 */
public class TransaksiSewa {
    public static final String DEFAULT_FILE_LOG = "log_transaksi.txt";

    /**
     * Memproses transaksi sewa menggunakan jalur berkas log bawaan.
     *
     * @param p      pelanggan penyewa
     * @param k      kendaraan yang disewa
     * @param durasi durasi sewa dalam satuan hari
     * @return ringkasan struk penyewaan
     * @throws IOException jika penulisan berkas log gagal
     */
    public static String prosesSewa(Pelanggan p, Kendaraan k, int durasi) throws IOException {
        return catatTransaksi(p, k, durasi, LocalDate.now(), DEFAULT_FILE_LOG);
    }

    /**
     * Menghitung total biaya sewa, mengubah status kendaraan menjadi dipinjam,
     * dan mencatat riwayat transaksi ke berkas teks dengan {@code try-with-resources}.
     *
     * @param p           pelanggan penyewa
     * @param k           kendaraan yang disewa
     * @param durasi      durasi sewa dalam hari (harus > 0)
     * @param tanggalSewa tanggal transaksi dilakukan
     * @param pathLog     lokasi berkas teks log transaksi
     * @return ringkasan struk penyewaan untuk ditampilkan pada antarmuka
     * @throws IOException jika terjadi kesalahan saat menulis file log
     */
    public static String catatTransaksi(Pelanggan p, Kendaraan k, int durasi,
            LocalDate tanggalSewa, String pathLog) throws IOException {
        long total = (long) k.getBiayaSewa() * durasi;
        k.setStatusDipinjam(true);

        StringBuilder struk = new StringBuilder();
        struk.append("Tanggal   : ").append(tanggalSewa).append("\n");
        struk.append("Penyewa   : ").append(p.getNama()).append(" (").append(p.getNik()).append(")\n");
        struk.append("Kendaraan : ").append(k.getMerk()).append(" [").append(k.getPlatNomor()).append("]\n");
        struk.append("Durasi    : ").append(durasi).append(" hari\n");
        struk.append("Total     : Rp").append(total).append("\n");
        struk.append("Status    : Berhasil dicatat ke log transaksi.");

        try (FileWriter pipaTulis = new FileWriter(pathLog, true)) {
            String log = "[" + tanggalSewa + "] Penyewa: " + p.getNama() + " (" + p.getNik() + ")"
                    + " | Kendaraan: " + k.getMerk() + " (" + k.getPlatNomor() + ")"
                    + " | Durasi: " + durasi + " hr | Total: Rp" + total + "\n";
            pipaTulis.write(log);
        }

        return struk.toString();
    }
}