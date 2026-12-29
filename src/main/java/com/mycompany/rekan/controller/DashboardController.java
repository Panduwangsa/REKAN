package com.mycompany.rekan.controller;

import com.mycompany.rekan.model.*;
import com.mycompany.rekan.view.DialogHelper;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

/**
 * Controller utama untuk {@code DashboardView.fxml} yang menghubungkan antarmuka
 * dengan lapisan Model {@link SistemRental}.
 *
 * @author Muhammad Pandu Wangsa
 * @version 2.0
 */
public class DashboardController {
    private static final String STYLE_ERROR_BORDER = "-fx-border-color: #dc2626;";

    private SistemRental sistemRekan;
    private Runnable onLogoutCallback;
    private final List<Integer> indeksTampil = new ArrayList<>();

    @FXML private Label lblJudulSistem;
    @FXML private Label lblPetugasAktif;
    @FXML private Label lblStatusBar;
    @FXML private Label lblStatistik;

    @FXML private ToggleGroup tgJenisKendaraan;
    @FXML private RadioButton rbMobil;
    @FXML private RadioButton rbMotor;
    @FXML private RadioButton rbSepedaListrik;
    @FXML private TextField tfPlat;
    @FXML private Label lblErrorPlat;
    @FXML private TextField tfMerk;
    @FXML private Label lblErrorMerk;
    @FXML private TextField tfTahun;
    @FXML private Label lblErrorTahun;
    @FXML private TextField tfBiaya;
    @FXML private Label lblErrorBiaya;
    @FXML private Label lblKhusus;
    @FXML private TextField tfKhusus;
    @FXML private Label lblErrorKhusus;
    @FXML private Button btnTambahKendaraan;
    @FXML private Button btnResetKendaraan;
    @FXML private TextField tfCariKendaraan;
    @FXML private ListView<String> lvKendaraan;

    @FXML private TextField tfNik;
    @FXML private Label lblErrorNik;
    @FXML private TextField tfNamaPelanggan;
    @FXML private Label lblErrorNamaPelanggan;
    @FXML private Button btnTambahPelanggan;
    @FXML private Button btnResetPelanggan;
    @FXML private ListView<String> lvPelanggan;

    @FXML private TextField tfNikSewa;
    @FXML private ComboBox<String> cbPilihKendaraan;
    @FXML private TextField tfDurasiSewa;
    @FXML private TextArea taLogTransaksi;

    /**
     * Menyuntikkan referensi Model {@link SistemRental} dan callback logout ke Controller.
     *
     * @param sistemRekan objek Model utama yang dikelola bersama
     * @param namaPetugas nama akun petugas yang sedang login
     * @param onLogout    callback navigasi kembali ke halaman Login
     */
    public void initData(SistemRental sistemRekan, String namaPetugas, Runnable onLogout) {
        this.sistemRekan = sistemRekan;
        this.onLogoutCallback = onLogout;
        lblJudulSistem.setText(sistemRekan.getNamaSistem().toUpperCase());
        lblPetugasAktif.setText("Petugas: " + namaPetugas);
        refreshSemuaTampilan();
    }

    @FXML
    private void handlePilihJenis(ActionEvent event) {
        if (rbMobil.isSelected()) {
            lblKhusus.setText("Jumlah Kursi:");
            tfKhusus.setPromptText("Contoh: 5");
        } else if (rbMotor.isSelected()) {
            lblKhusus.setText("Jenis Transmisi:");
            tfKhusus.setPromptText("Contoh: Matic");
        } else {
            lblKhusus.setText("Kapasitas Baterai (Wh):");
            tfKhusus.setPromptText("Contoh: 800");
        }
        lblErrorKhusus.setText("");
        tfKhusus.setStyle("");
    }

    @FXML
    private void handleAksiKendaraan(ActionEvent event) {
        Object sumber = event.getSource();
        if (sumber == btnTambahKendaraan) {
            prosesTambahKendaraan();
        } else if (sumber == btnResetKendaraan) {
            resetFormKendaraan();
            lblStatusBar.setText("Form kendaraan dibersihkan.");
        }
    }

    @FXML
    private void handleKeyFormKendaraan(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            prosesTambahKendaraan();
        }
    }

    private void prosesTambahKendaraan() {
        if (!validasiInputKendaraan()) {
            return;
        }
        try {
            Kendaraan kendaraanBaru = buatKendaraanDariForm();
            String merkTersimpan = kendaraanBaru.getMerk();
            sistemRekan.tambahKendaraan(kendaraanBaru);
            resetFormKendaraan();
            refreshSemuaTampilan();
            lblStatusBar.setText("Kendaraan \"" + merkTersimpan + "\" berhasil ditambahkan.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Berhasil",
                    "Kendaraan berhasil ditambahkan ke " + sistemRekan.getNamaSistem() + ".");
        } catch (NumberFormatException e) {
            setErrorField(tfTahun, lblErrorTahun, "Pastikan tahun, biaya, kursi/baterai berupa angka bulat.");
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Tipe Data",
                    "NumberFormatException Terdeteksi",
                    "Kolom Tahun Keluaran, Biaya Sewa, Jumlah Kursi, dan Kapasitas Baterai wajib berupa angka bulat.");
        } catch (IllegalArgumentException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Aturan Bisnis Dilanggar",
                    "Data Tidak Memenuhi Ketentuan", e.getMessage());
        }
    }

    private boolean validasiInputKendaraan() {
        bersihkanErrorKendaraan();
        boolean isValid = true;

        if (tfPlat.getText().trim().isEmpty()) {
            setErrorField(tfPlat, lblErrorPlat, "Plat nomor wajib diisi.");
            isValid = false;
        }
        if (tfMerk.getText().trim().isEmpty()) {
            setErrorField(tfMerk, lblErrorMerk, "Merk kendaraan wajib diisi.");
            isValid = false;
        }
        if (tfTahun.getText().trim().isEmpty()) {
            setErrorField(tfTahun, lblErrorTahun, "Tahun keluaran wajib diisi.");
            isValid = false;
        }
        if (tfBiaya.getText().trim().isEmpty()) {
            setErrorField(tfBiaya, lblErrorBiaya, "Biaya sewa per hari wajib diisi.");
            isValid = false;
        }
        if (tfKhusus.getText().trim().isEmpty()) {
            setErrorField(tfKhusus, lblErrorKhusus, "Kolom spesifikasi khusus wajib diisi.");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Gagal",
                    "Data Kendaraan Belum Lengkap",
                    "Periksa kembali kolom bertanda merah sebelum menyimpan.");
        }
        return isValid;
    }

    private Kendaraan buatKendaraanDariForm() {
        String plat = tfPlat.getText().trim();
        String merk = tfMerk.getText().trim();
        int tahun = Integer.parseInt(tfTahun.getText().trim());
        int biaya = Integer.parseInt(tfBiaya.getText().trim());
        String khusus = tfKhusus.getText().trim();

        if (rbMobil.isSelected()) {
            return new Mobil(plat, merk, tahun, biaya, Integer.parseInt(khusus));
        } else if (rbMotor.isSelected()) {
            return new Motor(plat, merk, tahun, biaya, khusus);
        } else {
            return new SepedaListrik(plat, merk, tahun, biaya, Integer.parseInt(khusus));
        }
    }

    @FXML
    private void handleLiveSearch(KeyEvent event) {
        muatListKendaraan(tfCariKendaraan.getText());
        lblStatusBar.setText("Filter pencarian aktif: \"" + tfCariKendaraan.getText() + "\"");
    }

    @FXML
    private void handleKlikDaftarKendaraan(MouseEvent event) {
        int idxList = lvKendaraan.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) {
            return;
        }
        Kendaraan terpilih = sistemRekan.getKendaraanInt(indeksTampil.get(idxList));
        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Detail Kendaraan",
                    terpilih.getMerk() + " (" + terpilih.getPlatNomor() + ")",
                    terpilih.getDetailLengkap());
        } else if (event.getButton() == MouseButton.SECONDARY) {
            lblStatusBar.setText("Item terpilih: " + terpilih.getMerk() + " [" + terpilih.getPlatNomor() + "]");
        }
    }

    @FXML
    private void handleCariExact(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Cari Kendaraan (Exact)", "Pencarian Berdasarkan Plat Nomor",
                "Masukkan plat nomor lengkap (misal: BE 1111 XX):", "");
        hasil.ifPresent(platCari -> {
            try {
                Kendaraan ditemukan = sistemRekan.cariKendaraanByPlat(platCari);
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Kendaraan Ditemukan",
                        ditemukan.getMerk(), ditemukan.getDetailLengkap());
            } catch (KendaraanTidakDitemukanException e) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Tidak Ditemukan",
                        "Custom Exception Tertangkap", e.getMessage());
            }
        });
    }

    @FXML
    private void handleKembalikanKendaraan(ActionEvent event) {
        int idxList = lvKendaraan.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Dipilih",
                    "Pilih kendaraan yang akan dikembalikan dari daftar terlebih dahulu.");
            return;
        }
        int idxAsli = indeksTampil.get(idxList);
        try {
            Kendaraan target = sistemRekan.getKendaraanInt(idxAsli);
            sistemRekan.kembalikanKendaraan(idxAsli);
            refreshSemuaTampilan();
            lblStatusBar.setText("Kendaraan " + target.getPlatNomor() + " berhasil dikembalikan.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Pengembalian Berhasil",
                    "Status " + target.getMerk() + " (" + target.getPlatNomor() + ") kini kembali Tersedia.");
        } catch (IllegalStateException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Tidak Dapat Diproses", e.getMessage());
        }
    }

    @FXML
    private void handleHapusKendaraan(ActionEvent event) {
        int idxList = lvKendaraan.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Dipilih",
                    "Pilih kendaraan yang ingin dihapus dari daftar terlebih dahulu.");
            return;
        }
        int idxAsli = indeksTampil.get(idxList);
        Kendaraan target = sistemRekan.getKendaraanInt(idxAsli);
        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Penghapusan",
                "Hapus Kendaraan: " + target.getMerk() + " (" + target.getPlatNomor() + ")",
                "Apakah Anda yakin ingin menghapus unit ini secara permanen?");
        if (setuju) {
            try {
                sistemRekan.hapusKendaraan(idxAsli);
                refreshSemuaTampilan();
                lblStatusBar.setText("Kendaraan \"" + target.getMerk() + "\" telah dihapus.");
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Terhapus", "Data kendaraan berhasil dihapus.");
            } catch (IllegalStateException e) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Penghapusan Ditolak", e.getMessage());
            }
        }
    }

    @FXML
    private void handleAksiPelanggan(ActionEvent event) {
        if (event.getSource() == btnResetPelanggan) {
            resetFormPelanggan();
            return;
        }
        prosesDaftarPelanggan();
    }

    private void prosesDaftarPelanggan() {
        if (!validasiInputPelanggan()) {
            return;
        }
        String nik = tfNik.getText().trim();
        String nama = tfNamaPelanggan.getText().trim();
        try {
            sistemRekan.tambahPelanggan(new Pelanggan(nik, nama));
            resetFormPelanggan();
            refreshSemuaTampilan();
            lblStatusBar.setText("Pelanggan baru terdaftar: " + nama + " (" + nik + ").");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Pendaftaran Sukses",
                    "Pelanggan " + nama + " berhasil ditambahkan ke sistem.");
        } catch (IllegalArgumentException e) {
            setErrorField(tfNik, lblErrorNik, e.getMessage());
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Pendaftaran Ditolak", e.getMessage());
        }
    }

    private boolean validasiInputPelanggan() {
        bersihkanErrorPelanggan();
        boolean isValid = true;
        String nik = tfNik.getText().trim();
        String nama = tfNamaPelanggan.getText().trim();

        if (nik.isEmpty()) {
            setErrorField(tfNik, lblErrorNik, "NIK wajib diisi.");
            isValid = false;
        } else if (!nik.matches(Pelanggan.POLA_NIK)) {
            setErrorField(tfNik, lblErrorNik, "NIK harus berupa angka 6 sampai 16 digit.");
            isValid = false;
        }

        if (nama.isEmpty()) {
            setErrorField(tfNamaPelanggan, lblErrorNamaPelanggan, "Nama pelanggan wajib diisi.");
            isValid = false;
        } else if (nama.length() < Pelanggan.PANJANG_MINIMAL_NAMA) {
            setErrorField(tfNamaPelanggan, lblErrorNamaPelanggan,
                    "Nama minimal " + Pelanggan.PANJANG_MINIMAL_NAMA + " karakter.");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Pelanggan Gagal",
                    "Periksa kembali format NIK dan Nama Lengkap.");
        }
        return isValid;
    }

    @FXML
    private void handleProsesSewa(ActionEvent event) {
        String nik = tfNikSewa.getText().trim();
        int idxKendaraan = cbPilihKendaraan.getSelectionModel().getSelectedIndex();
        String teksDurasi = tfDurasiSewa.getText().trim();

        if (nik.isEmpty() || idxKendaraan < 0 || teksDurasi.isEmpty()) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Form Belum Lengkap",
                    "Lengkapi NIK penyewa, pilihan kendaraan, dan durasi hari.");
            return;
        }

        try {
            int durasi = Integer.parseInt(teksDurasi);
            String struk = sistemRekan.prosesSewa(nik, idxKendaraan, durasi);
            tfNikSewa.clear();
            tfDurasiSewa.clear();
            refreshSemuaTampilan();
            lblStatusBar.setText("Transaksi sewa berhasil dicatat untuk NIK " + nik + ".");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Struk Penyewaan",
                    "Transaksi Berhasil", struk);
        } catch (NumberFormatException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Format Salah",
                    "Durasi sewa harus berupa angka bulat.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Penyewaan Ditolak", e.getMessage());
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Mencatat Log",
                    "Gagal menulis log transaksi: " + e.getMessage());
        }
    }

    @FXML
    private void handleMuatLog(ActionEvent event) {
        taLogTransaksi.setText(sistemRekan.bacaLogTransaksiTeks());
        lblStatusBar.setText("File log_transaksi.txt berhasil dimuat ulang.");
    }

    @FXML
    private void handleUbahNamaSistem(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Ubah Nama Sistem", "Pembaruan Identitas Sistem REKAN",
                "Masukkan nama sistem baru:", sistemRekan.getNamaSistem());
        hasil.ifPresent(namaBaru -> {
            try {
                sistemRekan.setNamaSistem(namaBaru);
                lblJudulSistem.setText(sistemRekan.getNamaSistem().toUpperCase());
                lblStatusBar.setText("Nama sistem diperbarui menjadi: " + sistemRekan.getNamaSistem());
            } catch (IllegalArgumentException e) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Nama Tidak Valid", e.getMessage());
            }
        });
    }

    /**
     * Menyimpan data aplikasi ke berkas serialisasi {@code data_rekan.dat}.
     * Dipanggil melalui tombol Simpan maupun pintasan papan ketik {@code Ctrl+S}.
     */
    @FXML
    public void handleSimpanData() {
        try {
            sistemRekan.simpanDataKeFile();
            lblStatusBar.setText("Data berhasil disimpan ke data_rekan.dat.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Penyimpanan Berhasil",
                    "Seluruh data kendaraan dan pelanggan berhasil diserialisasi ke data_rekan.dat.");
        } catch (IOException e) {
            lblStatusBar.setText("Gagal menyimpan data: " + e.getMessage());
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Menyimpan",
                    "Terjadi kesalahan saat menulis data_rekan.dat: " + e.getMessage());
        }
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Logout", "Keluar dari Dashboard",
                "Data akan disimpan otomatis sebelum kembali ke halaman Login. Lanjutkan?");
        if (setuju && onLogoutCallback != null) {
            try {
                sistemRekan.simpanDataKeFile();
            } catch (IOException e) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Peringatan Simpan Data",
                        "Gagal menyimpan otomatis saat logout: " + e.getMessage());
            }
            onLogoutCallback.run();
        }
    }

    private void refreshSemuaTampilan() {
        muatListKendaraan(tfCariKendaraan.getText());

        lvPelanggan.getItems().clear();
        for (Pelanggan p : sistemRekan.getDaftarPelanggan()) {
            lvPelanggan.getItems().add("NIK: " + p.getNik() + " — " + p.getNama());
        }

        cbPilihKendaraan.getItems().clear();
        for (Kendaraan k : sistemRekan.getDaftarKendaraan()) {
            String status = k.getStatusDipinjam() ? "[Dipinjam]" : "[Tersedia]";
            cbPilihKendaraan.getItems().add(k.getPlatNomor() + " — " + k.getMerk() + " " + status);
        }

        taLogTransaksi.setText(sistemRekan.bacaLogTransaksiTeks());
        lblStatistik.setText("Kendaraan: " + sistemRekan.getJumlahKendaraan()
                + " | Pelanggan: " + sistemRekan.getJumlahPelanggan());
    }

    private void muatListKendaraan(String filter) {
        lvKendaraan.getItems().clear();
        indeksTampil.clear();
        String kunci = (filter == null) ? "" : filter.trim().toLowerCase();
        List<Kendaraan> semua = sistemRekan.getDaftarKendaraan();
        for (int i = 0; i < semua.size(); i++) {
            Kendaraan k = semua.get(i);
            if (kunci.isEmpty()
                    || k.getMerk().toLowerCase().contains(kunci)
                    || k.getPlatNomor().toLowerCase().contains(kunci)) {
                lvKendaraan.getItems().add((indeksTampil.size() + 1) + ". " + k.getInfoTeks());
                indeksTampil.add(i);
            }
        }
    }

    private void setErrorField(TextField field, Label labelError, String pesan) {
        field.setStyle(STYLE_ERROR_BORDER);
        labelError.setText(pesan);
    }

    private void bersihkanErrorKendaraan() {
        tfPlat.setStyle("");   lblErrorPlat.setText("");
        tfMerk.setStyle("");   lblErrorMerk.setText("");
        tfTahun.setStyle("");  lblErrorTahun.setText("");
        tfBiaya.setStyle("");  lblErrorBiaya.setText("");
        tfKhusus.setStyle(""); lblErrorKhusus.setText("");
    }

    private void resetFormKendaraan() {
        bersihkanErrorKendaraan();
        tfPlat.clear();
        tfMerk.clear();
        tfTahun.clear();
        tfBiaya.clear();
        tfKhusus.clear();
        rbMobil.setSelected(true);
        handlePilihJenis(null);
    }

    private void bersihkanErrorPelanggan() {
        tfNik.setStyle("");           lblErrorNik.setText("");
        tfNamaPelanggan.setStyle(""); lblErrorNamaPelanggan.setText("");
    }

    private void resetFormPelanggan() {
        bersihkanErrorPelanggan();
        tfNik.clear();
        tfNamaPelanggan.clear();
    }
}