package com.mycompany.rekan;

import java.time.LocalDate;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.*;

public class DashboardController {

    private SistemRental sistemRekan;
    private Runnable onLogoutCallback;

    @FXML private Label lblAppTitle, lblPetugasAktif, lblStatistik, lblStatusBar, lblKhusus;
    @FXML private ComboBox<String> cbJenis;
    @FXML private DatePicker dpTanggalMasuk;
    @FXML private TextField tfPlat, tfMerk, tfTahun, tfBiaya, tfKhusus;
    @FXML private CheckBox chkTersedia;
    @FXML private TextArea taCatatan, taDaftarKendaraan;
    @FXML private TextField tfNikSewa, tfPlatSewa, tfDurasiSewa, tfCari;

    @FXML
    public void initialize() {
        cbJenis.getItems().addAll("Mobil", "Motor", "Sepeda Listrik");
        cbJenis.setValue("Mobil");
        dpTanggalMasuk.setValue(LocalDate.now());
    }

    public void initData(SistemRental sistem, String petugas, Runnable onLogout) {
        this.sistemRekan = sistem;
        this.onLogoutCallback = onLogout;
        lblPetugasAktif.setText("Petugas: " + petugas);
        perbaruiTampilanKendaraan();
        lblStatusBar.setText("Berhasil login sebagai " + petugas + ".");
    }

    @FXML
    private void handlePilihJenis(ActionEvent event) {
        String jenis = cbJenis.getValue();
        if ("Mobil".equals(jenis)) {
            lblKhusus.setText("Jumlah Kursi:");
            tfKhusus.setPromptText("Contoh: 5");
        } else if ("Motor".equals(jenis)) {
            lblKhusus.setText("Jenis Transmisi:");
            tfKhusus.setPromptText("Contoh: Matic");
        } else {
            lblKhusus.setText("Kapasitas Baterai (Wh):");
            tfKhusus.setPromptText("Contoh: 800");
        }
    }

    // 1. Parameter ActionEvent (event.getSource)
    @FXML
    private void handleTombolForm(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnReset".equals(sumber.getId())) {
            resetFormKendaraan();
            lblStatusBar.setText("Form tambah kendaraan dibersihkan.");
            return;
        }
        prosesTambahKendaraan();
    }

    // 2. Parameter KeyEvent (KeyCode.ENTER)
    @FXML
    private void handleEnterTambah(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            prosesTambahKendaraan();
        }
    }

    private void prosesTambahKendaraan() {
        String jenis = cbJenis.getValue();
        String plat = tfPlat.getText().trim().toUpperCase();
        String merk = tfMerk.getText().trim();
        String teksTahun = tfTahun.getText().trim();
        String teksBiaya = tfBiaya.getText().trim();
        String teksKhusus = tfKhusus.getText().trim();
        LocalDate tglMasuk = dpTanggalMasuk.getValue();

        // VALIDASI 1: Presence Check (Kolom wajib & DatePicker)
        if (plat.isEmpty() || merk.isEmpty() || teksTahun.isEmpty() || teksBiaya.isEmpty() || teksKhusus.isEmpty() || tglMasuk == null) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Input Belum Lengkap", "Semua kolom wajib dan tanggal masuk harus diisi!");
            return;
        }

        // VALIDASI 2: Format Regex Plat Nomor & Panjang Merk
        if (!plat.matches("^[A-Z]{1,2}\\s\\d{1,4}\\s[A-Z]{1,3}$")) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Format Plat Salah", "Format plat nomor harus sesuai pola (Contoh valid: BE 4444 AA).");
            return;
        }
        if (merk.length() < 3) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Merk Terlalu Pendek", "Nama merk kendaraan minimal 3 karakter.");
            return;
        }

        // ERROR HANDLING: try-catch berlapis di GUI
        try {
            int tahun = Integer.parseInt(teksTahun);
            int biaya = Integer.parseInt(teksBiaya);

            // VALIDASI 3: Rentang Nilai (Boundary Check)
            if (tahun < 2000 || tahun > 2026) {
                throw new IllegalArgumentException("Tahun keluaran harus berada di antara 2000 - 2026.");
            }
            if (biaya <= 0) {
                throw new IllegalArgumentException("Biaya sewa per hari harus lebih dari Rp0.");
            }

            Kendaraan baru;
            if ("Mobil".equals(jenis)) {
                baru = new Mobil(plat, merk, tahun, biaya, Integer.parseInt(teksKhusus));
            } else if ("Motor".equals(jenis)) {
                baru = new Motor(plat, merk, tahun, biaya, teksKhusus);
            } else {
                baru = new SepedaListrik(plat, merk, tahun, biaya, Integer.parseInt(teksKhusus));
            }

            baru.setStatusDipinjam(!chkTersedia.isSelected());
            sistemRekan.tambahKendaraan(baru);
            resetFormKendaraan();
            perbaruiTampilanKendaraan();
            lblStatusBar.setText("Sukses: Kendaraan \"" + merk + "\" berhasil ditambahkan.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Berhasil", "Kendaraan " + merk + " (" + plat + ") berhasil ditambahkan!");

        } catch (NumberFormatException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Tipe Data", "Tahun, biaya sewa, jumlah kursi, dan baterai wajib diisi angka bulat!");
        } catch (IllegalArgumentException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Aturan Bisnis Dilanggar", e.getMessage());
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Error Sistem", e.getMessage());
        }
    }

    @FXML
    private void handleProsesSewa(ActionEvent event) {
        try {
            String nik = tfNikSewa.getText().trim();
            String plat = tfPlatSewa.getText().trim();
            String teksDurasi = tfDurasiSewa.getText().trim();

            if (nik.isEmpty() || plat.isEmpty() || teksDurasi.isEmpty()) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Input Sewa Kosong", "Isi NIK pelanggan, plat nomor, dan durasi hari terlebih dahulu!");
                return;
            }

            int durasi = Integer.parseInt(teksDurasi);
            if (durasi <= 0) {
                throw new IllegalArgumentException("Durasi sewa minimal 1 hari.");
            }

            Pelanggan p = sistemRekan.getPelanggan(nik);
            Kendaraan k = sistemRekan.cariKendaraanByPlat(plat);

            if (p == null) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Pelanggan Tidak Ditemukan", "NIK " + nik + " belum terdaftar!");
                return;
            }
            if (k == null) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Kendaraan Tidak Ditemukan", "Plat nomor " + plat + " tidak ada di garasi!");
                return;
            }
            if (k.getStatusDipinjam()) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Sedang Dipinjam", "Kendaraan " + plat + " sedang disewa!");
                return;
            }

            TransaksiSewa.prosesSewa(p, k, durasi);
            tfNikSewa.clear();
            tfPlatSewa.clear();
            tfDurasiSewa.clear();
            perbaruiTampilanKendaraan();
            lblStatusBar.setText("Sukses: " + k.getMerk() + " disewa oleh " + p.getNama() + " (" + durasi + " hari).");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Transaksi Sewa Berhasil",
                "Penyewa: " + p.getNama() + "\nKendaraan: " + k.getMerk() + " (" + k.getPlatNomor() + ")\nDurasi: " + durasi + " hari");

        } catch (NumberFormatException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Format Durasi Salah", "Durasi sewa harus berupa angka!");
        } catch (IllegalArgumentException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Validasi Sewa Gagal", e.getMessage());
        }
    }

    // 3. TextInputDialog dengan Optional
    @FXML
    private void handleUbahNama(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks("Ubah Nama Sistem", "Masukkan nama sistem rental baru:", sistemRekan.getNamaSistem());
        hasil.ifPresent(namaBaru -> {
            if (!namaBaru.trim().isEmpty()) {
                sistemRekan.setNamaSistem(namaBaru.trim());
                perbaruiTampilanKendaraan();
                lblStatusBar.setText("Nama sistem diperbarui menjadi: " + namaBaru.trim());
            }
        });
    }

    // 4. Alert CONFIRMATION dengan Optional
    @FXML
    private void handleHapusKendaraan(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks("Hapus Kendaraan", "Masukkan plat nomor kendaraan yang ingin dihapus:", "");
        hasil.ifPresent(platHapus -> {
            Kendaraan target = sistemRekan.cariKendaraanByPlat(platHapus);
            if (target == null) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Tidak Ditemukan", "Kendaraan dengan plat " + platHapus + " tidak ditemukan.");
                return;
            }
            if (DialogHelper.tampilkanKonfirmasi("Konfirmasi Hapus", "Yakin ingin menghapus " + target.getMerk() + " (" + target.getPlatNomor() + ")?")) {
                sistemRekan.getDaftarKendaraan().remove(target);
                perbaruiTampilanKendaraan();
                lblStatusBar.setText("Kendaraan " + target.getPlatNomor() + " berhasil dihapus.");
            }
        });
    }

    @FXML
    private void handleSimpanFile(ActionEvent event) {
        sistemRekan.simpanDataKeFile();
        lblStatusBar.setText("Data kendaraan & pelanggan berhasil disimpan ke data_rekan.dat.");
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Data Tersimpan", "Seluruh data berhasil disimpan ke data_rekan.dat!");
    }

    @FXML
    private void handleRefresh(ActionEvent event) {
        tfCari.clear();
        perbaruiTampilanKendaraan();
        lblStatusBar.setText("Daftar kendaraan berhasil dimuat ulang.");
    }

    @FXML
    private void handleLihatPelanggan(ActionEvent event) {
        taDaftarKendaraan.setText(sistemRekan.getSemuaPelangganTeks());
        lblStatusBar.setText("Menampilkan daftar seluruh pelanggan terdaftar (" + sistemRekan.getJumlahPelanggan() + " orang).");
    }

    @FXML
    private void handleLogTransaksi(ActionEvent event) {
        taDaftarKendaraan.setText(sistemRekan.getLogTransaksiTeks());
        lblStatusBar.setText("Menampilkan riwayat transaksi dari log_transaksi.txt.");
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        if (DialogHelper.tampilkanKonfirmasi("Konfirmasi Logout", "Simpan data dan kembali ke halaman Login?")) {
            sistemRekan.simpanDataKeFile();
            if (onLogoutCallback != null) onLogoutCallback.run();
        }
    }

    @FXML
    private void handleLiveSearch(KeyEvent event) {
        String kataKunci = tfCari.getText();
        taDaftarKendaraan.setText(sistemRekan.cariKendaraanLiveTeks(kataKunci));
        lblStatusBar.setText("Filter pencarian aktif: \"" + kataKunci + "\"");
    }

    // 5. Parameter MouseEvent (event.getClickCount)
    @FXML
    private void handleKlikDaftar(MouseEvent event) {
        if (event.getClickCount() == 2) {
            tfCari.clear();
            perbaruiTampilanKendaraan();
            lblStatusBar.setText("Double-click terdeteksi: Daftar kendaraan disegarkan.");
        }
    }

    private void perbaruiTampilanKendaraan() {
        taDaftarKendaraan.setText(sistemRekan.getSemuaKendaraanTeks());
        lblStatistik.setText(
            "Sistem: " + sistemRekan.getNamaSistem() + "\n"
            + "Total Kendaraan : " + sistemRekan.getJumlahKendaraan() + "\n"
            + "Total Pelanggan : " + sistemRekan.getJumlahPelanggan()
        );
    }

    private void resetFormKendaraan() {
        tfPlat.clear();
        tfMerk.clear();
        tfTahun.clear();
        tfBiaya.clear();
        tfKhusus.clear();
        taCatatan.clear();
        chkTersedia.setSelected(true);
    }
}