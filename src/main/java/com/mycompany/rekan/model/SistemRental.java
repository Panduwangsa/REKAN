package com.mycompany.rekan.model;

import java.io.*;
import java.time.LocalDate;
import java.util.*;

/**
 * Repository dan pengelola utama entitas {@link Kendaraan} serta {@link Pelanggan}.
 * Bertanggung jawab menegakkan aturan bisnis, enkapsulasi koleksi, transaksi penyewaan,
 * serta persistensi data menggunakan File I/O ({@code .dat} dan {@code .txt}).
 *
 * @author Muhammad Pandu Wangsa
 * @version 2.0
 */
public class SistemRental {
    private static final String DEFAULT_FILE_DATABASE = "data_rekan.dat";
    private static final String DEFAULT_FILE_LOG = TransaksiSewa.DEFAULT_FILE_LOG;
    private static final int PANJANG_MINIMAL_NAMA_SISTEM = 3;
    private static final int DURASI_SEWA_MINIMAL = 1;

    private String namaSistem;
    private final String fileDatabase;
    private final String fileLog;
    private Garasi garasiUtama;
    private ArrayList<Kendaraan> daftarKendaraan;
    private HashMap<String, Pelanggan> dataPelanggan;

    /**
     * Membuat instansiasi {@code SistemRental} dengan jalur berkas penyimpanan bawaan.
     *
     * @param namaSistem nama identitas sistem rental
     */
    public SistemRental(String namaSistem) {
        this(namaSistem, DEFAULT_FILE_DATABASE, DEFAULT_FILE_LOG);
    }

    /**
     * Membuat instansiasi {@code SistemRental} dengan jalur berkas penyimpanan kustom
     * (digunakan untuk isolasi pengujian unit dan integrasi).
     *
     * @param namaSistem   nama identitas sistem rental
     * @param fileDatabase lokasi berkas serialisasi {@code .dat}
     * @param fileLog      lokasi berkas teks log transaksi {@code .txt}
     */
    public SistemRental(String namaSistem, String fileDatabase, String fileLog) {
        this.namaSistem = namaSistem;
        this.fileDatabase = fileDatabase;
        this.fileLog = fileLog;
        this.garasiUtama = new Garasi("Garasi Utama REKAN", 50);
        this.daftarKendaraan = new ArrayList<>();
        this.dataPelanggan = new HashMap<>();
    }

    public void bukaSistem() {
        garasiUtama.bukaGarasi();
    }

    public String getNamaSistem() {
        return this.namaSistem;
    }

    /**
     * Memperbarui nama identitas sistem rental.
     *
     * @param namaSistem nama baru (minimal 3 karakter)
     * @throws IllegalArgumentException jika nama kosong atau terlalu pendek
     */
    public void setNamaSistem(String namaSistem) {
        if (namaSistem == null || namaSistem.trim().length() < PANJANG_MINIMAL_NAMA_SISTEM) {
            throw new IllegalArgumentException(
                    "Nama sistem minimal " + PANJANG_MINIMAL_NAMA_SISTEM + " karakter.");
        }
        this.namaSistem = namaSistem.trim();
    }

    public int getJumlahKendaraan() {
        return this.daftarKendaraan.size();
    }

    public int getJumlahPelanggan() {
        return this.dataPelanggan.size();
    }

    public Pelanggan getPelanggan(String nik) {
        return dataPelanggan.get(nik);
    }

    public Kendaraan getKendaraanInt(int index) {
        if (index < 0 || index >= daftarKendaraan.size()) {
            throw new IndexOutOfBoundsException("Indeks kendaraan tidak valid.");
        }
        return daftarKendaraan.get(index);
    }

    /**
     * Mengembalikan daftar kendaraan dalam bentuk read-only untuk menjaga enkapsulasi.
     *
     * @return daftar kendaraan yang tidak dapat dimodifikasi dari luar Model
     */
    public List<Kendaraan> getDaftarKendaraan() {
        return Collections.unmodifiableList(this.daftarKendaraan);
    }

    /**
     * Mengembalikan daftar pelanggan dalam bentuk read-only untuk menjaga enkapsulasi.
     *
     * @return daftar pelanggan yang tidak dapat dimodifikasi dari luar Model
     */
    public List<Pelanggan> getDaftarPelanggan() {
        return Collections.unmodifiableList(new ArrayList<>(this.dataPelanggan.values()));
    }

    /**
     * Menambahkan kendaraan baru ke daftar dengan validasi keunikan plat nomor.
     *
     * @param kendaraanBaru objek {@link Kendaraan} yang akan didaftarkan
     * @throws IllegalArgumentException jika objek null atau plat nomor sudah terdaftar
     */
    public void tambahKendaraan(Kendaraan kendaraanBaru) {
        if (kendaraanBaru == null) {
            throw new IllegalArgumentException("Objek kendaraan tidak boleh null.");
        }
        for (Kendaraan k : daftarKendaraan) {
            if (k.getPlatNomor().equalsIgnoreCase(kendaraanBaru.getPlatNomor())) {
                throw new IllegalArgumentException(
                        "Plat nomor " + kendaraanBaru.getPlatNomor() + " sudah terdaftar (duplikasi ditolak).");
            }
        }
        daftarKendaraan.add(kendaraanBaru);
    }

    /**
     * Mendaftarkan pelanggan baru ke HashMap dengan pencegahan duplikasi NIK.
     *
     * @param pelangganBaru objek {@link Pelanggan} yang akan didaftarkan
     * @throws IllegalArgumentException jika objek null atau NIK sudah terdaftar
     */
    public void tambahPelanggan(Pelanggan pelangganBaru) {
        if (pelangganBaru == null) {
            throw new IllegalArgumentException("Objek pelanggan tidak boleh null.");
        }
        if (dataPelanggan.containsKey(pelangganBaru.getNik())) {
            throw new IllegalArgumentException(
                    "NIK " + pelangganBaru.getNik() + " sudah terdaftar (duplikasi ditolak).");
        }
        dataPelanggan.put(pelangganBaru.getNik(), pelangganBaru);
    }

    /**
     * Menghapus kendaraan berdasarkan indeks daftar.
     *
     * @param index posisi kendaraan pada daftar
     * @throws IllegalStateException jika kendaraan masih berstatus sedang dipinjam
     */
    public void hapusKendaraan(int index) {
        Kendaraan target = getKendaraanInt(index);
        if (target.getStatusDipinjam()) {
            throw new IllegalStateException(
                    "Kendaraan " + target.getPlatNomor() + " sedang dipinjam dan tidak dapat dihapus.");
        }
        daftarKendaraan.remove(index);
    }

    /**
     * Mengembalikan status kendaraan yang sedang disewa menjadi tersedia kembali.
     *
     * @param index posisi kendaraan pada daftar
     * @throws IllegalStateException jika kendaraan memang belum berstatus dipinjam
     */
    public void kembalikanKendaraan(int index) {
        Kendaraan target = getKendaraanInt(index);
        if (!target.getStatusDipinjam()) {
            throw new IllegalStateException(
                    "Kendaraan " + target.getPlatNomor() + " saat ini sudah berstatus Tersedia.");
        }
        target.setStatusDipinjam(false);
    }

    /**
     * Mencari kendaraan secara eksak berdasarkan plat nomor.
     *
     * @param platNomor nomor polisi kendaraan yang dicari
     * @return objek {@link Kendaraan} yang cocok
     * @throws KendaraanTidakDitemukanException jika plat nomor kosong atau tidak terdaftar
     */
    public Kendaraan cariKendaraanByPlat(String platNomor) throws KendaraanTidakDitemukanException {
        if (platNomor == null || platNomor.isBlank()) {
            throw new KendaraanTidakDitemukanException("Plat nomor pencarian tidak boleh kosong.");
        }
        for (Kendaraan k : daftarKendaraan) {
            if (k.getPlatNomor().equalsIgnoreCase(platNomor.trim())) {
                return k;
            }
        }
        throw new KendaraanTidakDitemukanException(
                "Kendaraan dengan plat '" + platNomor.trim() + "' tidak ditemukan di sistem.");
    }

    /**
     * Memvalidasi aturan bisnis penyewaan dan mencatat log transaksi ke berkas teks.
     *
     * @param nik            NIK pelanggan terdaftar
     * @param indexKendaraan indeks kendaraan yang akan disewa
     * @param durasi         durasi sewa dalam hari (minimal 1 hari)
     * @return ringkasan struk penyewaan untuk ditampilkan pada antarmuka
     * @throws IOException              jika gagal menulis log ke berkas teks
     * @throws IllegalArgumentException jika NIK tidak terdaftar atau durasi tidak valid
     * @throws IllegalStateException    jika kendaraan sedang dipinjam
     */
    public String prosesSewa(String nik, int indexKendaraan, int durasi) throws IOException {
        if (nik == null || nik.isBlank()) {
            throw new IllegalArgumentException("NIK penyewa wajib diisi.");
        }
        if (durasi < DURASI_SEWA_MINIMAL) {
            throw new IllegalArgumentException("Durasi sewa minimal " + DURASI_SEWA_MINIMAL + " hari.");
        }
        Pelanggan penyewa = dataPelanggan.get(nik.trim());
        if (penyewa == null) {
            throw new IllegalArgumentException(
                    "NIK \"" + nik.trim() + "\" belum terdaftar. Daftarkan pelanggan terlebih dahulu.");
        }
        Kendaraan kendaraan = getKendaraanInt(indexKendaraan);
        if (kendaraan.getStatusDipinjam()) {
            throw new IllegalStateException(
                    "Kendaraan \"" + kendaraan.getMerk() + " (" + kendaraan.getPlatNomor() + ")\" sedang dipinjam.");
        }
        return TransaksiSewa.catatTransaksi(penyewa, kendaraan, durasi, LocalDate.now(), fileLog);
    }

    /**
     * Menyimpan seluruh data kendaraan dan pelanggan ke berkas biner (.dat)
     * menggunakan Object Serialization dan {@code try-with-resources}.
     *
     * @throws IOException jika terjadi kegagalan penulisan berkas
     */
    public void simpanDataKeFile() throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileDatabase))) {
            oos.writeObject(this.daftarKendaraan);
            oos.writeObject(this.dataPelanggan);
        }
    }

    /**
     * Memuat kembali data kendaraan dan pelanggan dari berkas biner (.dat).
     *
     * @return {@code true} jika berkas ditemukan dan berhasil dimuat, {@code false} jika berkas belum ada
     * @throws IOException            jika terjadi kegagalan pembacaan berkas
     * @throws ClassNotFoundException jika struktur kelas serialisasi tidak sesuai
     */
    @SuppressWarnings("unchecked")
    public boolean muatDataDariFile() throws IOException, ClassNotFoundException {
        File fileDb = new File(fileDatabase);
        if (!fileDb.exists()) {
            return false;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fileDb))) {
            this.daftarKendaraan = (ArrayList<Kendaraan>) ois.readObject();
            this.dataPelanggan = (HashMap<String, Pelanggan>) ois.readObject();
            return true;
        }
    }

    /**
     * Membaca seluruh isi berkas teks log transaksi menggunakan {@code try-with-resources}.
     *
     * @return isi log transaksi dalam bentuk teks
     */
    public String bacaLogTransaksiTeks() {
        File berkasLog = new File(fileLog);
        if (!berkasLog.exists()) {
            return "Belum ada catatan transaksi pada " + fileLog + ".";
        }
        StringBuilder sb = new StringBuilder();
        try (Scanner mesinBaca = new Scanner(berkasLog)) {
            while (mesinBaca.hasNextLine()) {
                sb.append(mesinBaca.nextLine()).append("\n");
            }
        } catch (FileNotFoundException e) {
            return "Gagal membaca file log: " + e.getMessage();
        }
        return sb.toString();
    }
}