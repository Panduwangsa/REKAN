package com.mycompany.rekan.test;

import com.mycompany.rekan.model.*;
import java.io.File;
import java.util.List;

/**
 * Pengujian unit dan integrasi terisolasi untuk lapisan Model REKAN.
 * Jalankan dengan opsi VM {@code -ea} (Enable Assertions).
 */
public class ModelTest {
    public static void main(String[] args) {
        System.out.println("=== MENJALANKAN UNIT & INTEGRATION TEST REKAN ===");

        // TC-01 (Positive): Pembuatan objek Mobil valid
        try {
            Mobil mobil = new Mobil("BE 9001 AA", "Honda Brio", 2024, 300000, 5);
            assert "Honda Brio".equals(mobil.getMerk()) : "Merk kendaraan tidak sesuai";
            assert "BE 9001 AA".equals(mobil.getPlatNomor()) : "Plat nomor tidak sesuai";
            System.out.println("[PASS] TC-01: Pembuatan objek Mobil valid.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-01: " + e.getMessage());
        }

        // TC-02 (Negative): Menolak tahun keluaran di luar rentang 1980-2026
        try {
            new Mobil("BE 9002 BB", "Mobil Masa Depan", 2099, 300000, 5);
            System.out.println("[FAIL] TC-02: Seharusnya melempar IllegalArgumentException.");
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] TC-02: Validasi tahun keluaran menolak input tidak valid.");
        }

        // TC-03 (Negative): Menolak duplikasi plat nomor dan duplikasi NIK di Model
        try {
            SistemRental model = new SistemRental("Uji Duplikasi", "test_dup.dat", "test_dup.txt");
            model.tambahKendaraan(new Motor("BE 1234 XY", "Honda Vario", 2023, 120000, "Matic"));
            try {
                model.tambahKendaraan(new Motor("BE 1234 XY", "Yamaha Aerox", 2024, 140000, "Matic"));
                System.out.println("[FAIL] TC-03: Seharusnya menolak duplikasi plat nomor.");
                return;
            } catch (IllegalArgumentException expected) {
                // Diharapkan masuk ke sini
            }

            model.tambahPelanggan(new Pelanggan("320999", "Andi Wijaya"));
            model.tambahPelanggan(new Pelanggan("320999", "Andi Kedua"));
            System.out.println("[FAIL] TC-03: Seharusnya menolak duplikasi NIK.");
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] TC-03: Duplikasi plat nomor dan NIK ditolak di Model.");
        }

        // TC-04 (Encapsulation): Daftar kendaraan read-only & getJumlahKendaraan akurat
        try {
            SistemRental model = new SistemRental("Uji Enkapsulasi", "test_enc.dat", "test_enc.txt");
            model.tambahKendaraan(new SepedaListrik("BE 7777 EE", "Uwinfly D8P", 2024, 50000, 800));
            assert model.getJumlahKendaraan() == 1 : "Jumlah kendaraan seharusnya 1";
            List<Kendaraan> readOnly = model.getDaftarKendaraan();
            readOnly.clear();
            System.out.println("[FAIL] TC-04: Seharusnya melempar UnsupportedOperationException.");
        } catch (UnsupportedOperationException e) {
            System.out.println("[PASS] TC-04: Enkapsulasi unmodifiableList & getJumlahKendaraan valid.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-04: " + e.getMessage());
        }

        // TC-05 (Business Logic): Transaksi sewa mengubah status & mencegah sewa ganda
        String logUjiSewa = "test_sewa_log.txt";
        try {
            SistemRental model = new SistemRental("Uji Sewa", "test_sewa.dat", logUjiSewa);
            model.tambahPelanggan(new Pelanggan("320555", "Rina Saputri"));
            model.tambahKendaraan(new Mobil("BE 5555 RR", "Suzuki Ertiga", 2023, 320000, 7));

            model.prosesSewa("320555", 0, 2);
            assert model.getKendaraanInt(0).getStatusDipinjam() : "Status kendaraan seharusnya Dipinjam";

            model.prosesSewa("320555", 0, 1);
            System.out.println("[FAIL] TC-05: Seharusnya menolak penyewaan kendaraan yang sedang dipinjam.");
        } catch (IllegalStateException e) {
            System.out.println("[PASS] TC-05: Aturan bisnis penyewaan & pencegahan sewa ganda valid.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-05: " + e.getMessage());
        } finally {
            new File(logUjiSewa).delete();
        }

        // TC-06 (Integration): Persistensi File I/O (.dat dan log .txt)
        String fileDbUji = "test_rekan.dat";
        String fileLogUji = "test_rekan_log.txt";
        try {
            SistemRental modelSimpan = new SistemRental("Uji I/O", fileDbUji, fileLogUji);
            modelSimpan.tambahKendaraan(new Mobil("BE 8888 IO", "Toyota Innova", 2025, 500000, 7));
            modelSimpan.tambahPelanggan(new Pelanggan("320888", "Dian Pratama"));
            modelSimpan.prosesSewa("320888", 0, 3);
            modelSimpan.simpanDataKeFile();

            SistemRental modelMuat = new SistemRental("Uji I/O", fileDbUji, fileLogUji);
            boolean termuat = modelMuat.muatDataDariFile();
            Kendaraan ditemukan = modelMuat.cariKendaraanByPlat("BE 8888 IO");

            assert termuat : "File .dat seharusnya berhasil dimuat";
            assert ditemukan != null && modelMuat.getJumlahKendaraan() == 1 : "Kendaraan gagal dimuat";
            assert modelMuat.getJumlahPelanggan() == 1 : "Pelanggan gagal dimuat";
            assert ditemukan.getStatusDipinjam() : "Status dipinjam gagal dipertahankan";
            assert modelMuat.bacaLogTransaksiTeks().contains("320888") : "Log transaksi tidak tercatat";
            System.out.println("[PASS] TC-06: Integrasi File I/O (.dat & .txt) berhasil.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-06: " + e.getMessage());
        } finally {
            new File(fileDbUji).delete();
            new File(fileLogUji).delete();
        }
    }
}