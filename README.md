# REKAN (Rental Kendaraan)

Aplikasi desktop untuk mengelola penyewaan mobil, motor, dan sepeda listrik. Proyek individu Muhammad Pandu Wangsa, dibuat bertahap selama praktikum Pemrograman Berorientasi Objek, Ilmu Komputer Universitas Lampung.

![Tab manajemen kendaraan](docs/kendaraan.jpg)

## Fitur

- **Kendaraan:** tambah, hapus, kembalikan, dan lihat detail kendaraan. Pencarian bisa langsung saat mengetik atau dengan plat nomor lengkap.
- **Pelanggan:** daftarkan pelanggan dengan NIK dan nama.
- **Transaksi:** proses sewa, hitung total biaya, tampilkan struk, dan simpan riwayatnya.
- **Validasi:** plat nomor dan NIK ganda ditolak, dan kendaraan yang sedang dipinjam tidak bisa disewa lagi atau dihapus.
- **Penyimpanan:** data kendaraan dan pelanggan disimpan ke `data_rekan.dat`, riwayat sewa ke `log_transaksi.txt`.

![Tab transaksi sewa dan log](docs/transaksi.jpg)

## Cara menjalankan

Butuh JDK 21 atau lebih baru dan Maven. JavaFX diunduh otomatis oleh Maven.

```bash
git clone https://github.com/Panduwangsa/REKAN.git
cd REKAN
mvn compile exec:java
```

Di NetBeans, buka folder proyeknya lalu tekan **Run**.

Login dengan username `admin` dan password `1234`. Akun ini hanya untuk demo.

## Menjalankan tes

```bash
mvn test-compile
java -ea -cp "target/classes;target/test-classes" com.mycompany.rekan.test.ModelTest
```

Di Linux atau macOS, ganti `;` dengan `:`. Ada enam kasus uji untuk validasi data, aturan sewa, dan penyimpanan berkas.

## Susunan kode

| Bagian | Isi |
|---|---|
| `model` | Kendaraan dan turunannya, pelanggan, transaksi, serta aturan bisnis |
| `controller` | Penghubung tampilan dan model |
| `view` | Dialog pesan |
| `resources/fxml` | Tampilan login dan dashboard |

`Mobil`, `Motor`, dan `SepedaListrik` mewarisi kelas abstrak `Kendaraan`.
