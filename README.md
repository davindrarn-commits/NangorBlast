# Nangor Blast

**Tugas Besar IF2010** 
**Pemrograman Berorientasi Objek**  
**Kelompok K1-D**  

## Deskripsi Program

**Nangor Blast** merupakan proyek permainan berbasis **Java** dengan konsep permainan berbasis grid yang terinspirasi dari Bomberman. Pemain menjelajahi map, menghindari dan mengalahkan musuh, memasang berbagai jenis bom, mengumpulkan power-up, serta mencapai pintu keluar sesuai ketentuan permainan.

Kelompok K1-D mengimplementasikan **Map Type B (Blue Resort)**, dengan mekanisme lingkungan khusus berupa **Water Tile**, **Switch**, dan **Gate**. Water Tile memengaruhi kecepatan gerak pemain, sedangkan Switch mengubah kondisi Gate yang membuka atau menutup jalur.

## Pembagian Tugas Milestone 1

| Anggota | Tanggung jawab |
| --- | --- |
| **Olsen Danilson Sitohang** | Menyiapkan struktur awal pembagian tugas, scaffold repository (Gradle/Maven, Makefile, README awal), diagram **GameWorld, GameState, MainMenu, GameLoop, Score, InputHandler**, dan **Renderer**. |
| **Davindra Rasya Nugroho** | Membuat repository GitHub, class diagram **Map** dan **Tile**, diagram mekanisme **Water Tile, Switch, Gate**, class diagram **Block** (3 jenis), diagram **MapValidator**. |
| **Willhelmina Rachel Silalahi** | Membuat drive terpusat dan dokumen pembagian tugas, class diagram **Player**, abstract class **Bomb** dan turunannya (**NormalBomb, PumpedBomb, RemoteBomb**) serta **Explosion**, menentukan atribut, method, inheritance, dan relasi. |
| **Muhammad Dhafin Faidhulhaq** | Class diagram **Normal Enemy** (patrol/chase), **Boss Leviathan** dan **Power-Up**, menentukan atribut, method, dan relasi antarkelas. |

Hasil rancangan tiap modul akan digabung menjadi class diagram keseluruhan sistem untuk dokumentasi Milestone 1.

## Daftar Fitur dan Status Pengerjaan

| Fitur / Modul | Cakupan | Status implementasi |
| --- | --- | --- |
| **F00 — Inisialisasi** | Pemuatan kondisi awal permainan dan restart | Direncanakan (M2) |
| **F01 — Player** | Pergerakan, nyawa, dan kemampuan pemain | Direncanakan (M2) |
| **F02 — Bomb** | Normal Bomb, Pumped Bomb, Remote Bomb | Direncanakan (M2) |
| **F03 — Explosion** | Penyebaran ledakan, damage, dan chain reaction | Direncanakan (M2) |
| **F04 — Block** | Indestructible, Destructible, Reinforced Block | Direncanakan (M2) |
| **F05 — Enemy** | Normal Enemy (patrol/chase) dan Boss Leviathan | Direncanakan (M2) |
| **F06 — Power-Up** | Peningkatan kemampuan pemain dan item | Direncanakan (M2) |
| **F07 — Map** | Blue Resort, Water Tile, Switch, Gate, dan validasi map | Direncanakan (M2) |
| **F08 — Score** | Pengelolaan skor permainan | Direncanakan (M2) |
| **F09 — Game Flow** | Menu, GameState, GameLoop, pause, WIN/LOSE | Direncanakan (M2) |
| **Antarmuka** | Tampilan menu, permainan, HUD, input, dan renderer | Direncanakan (M2) |

## Kebutuhan

- JDK 17 atau lebih baru
- `make` (Linux/macOS, atau Git Bash/WSL di Windows). Gradle tidak perlu dipasang; proyek memakai Gradle Wrapper (`gradlew`).

## Cara Kompilasi dan Menjalankan

Jalankan dari **folder root repository**, di **terminal sungguhan** (bukan tombol Run di IDE), supaya input keyboard real-time dan file `config/blue_resort.txt` terbaca.

make build    # kompilasi (gradlew installDist)
make run      # build lalu jalankan permainan
make clean    # hapus hasil build


Tanpa `make` (mis. Windows biasa):

gradlew.bat installDist
build\install\NangorBlast\bin\NangorBlast.bat


## Kontrol Permainan

| Tombol | Fungsi |
| --- | --- |
| W A S D / tombol panah | Bergerak |
| Spasi | Memasang bomb |
| E | Detonasi Remote Bomb |
| 1 / 2 / 3 | Memilih Normal / Pumped / Remote Bomb |
| P | Jeda |
| C | Melanjutkan (saat jeda) |
| R | Restart (saat jeda / menang / kalah) |
| Q | Kembali ke menu (saat jeda / menang / kalah) |

## Arsitektur Singkat

- **Thread input** (`InputHandler`) hanya membaca tombol dan memasukkan `Command` ke antrean; ia tidak mengubah state permainan.
- **Thread game loop** (`GameLoop`) tiap siklus mengambil `Command`, memanggil `update(deltaTime)` pada semua `Updatable`, memeriksa kondisi menang/kalah, lalu merender.
- Semua timer dihitung dari `deltaTime`, sehingga jeda cukup dengan berhenti memanggil `update`. Restart membangun ulang `GameWorld` dari inisialisasi.
- `Renderer` hanya membaca `GameWorld` (pemisahan Model - View).

## Aturan Git Tim

- **Selalu kerjakan di branch baru** (`feature/<nama>-<fitur>`), **jangan commit/push langsung ke `main`**.
- **Format commit message**: `<type>: <deskripsi singkat>` (huruf kecil setelah titik dua, tanpa titik di akhir), contoh: `feat: add bomb fuse timer`, `fix: stop player collision bug`, `docs: update README`.
  - Tipe umum: `feat`, `fix`, `docs`, `style`, `refactor`, `test`, `chore`.
- **Alur standar**:
  ```bash
  git checkout main && git pull
  git checkout -b feature/<nama>-<fitur>
  # ... kerjakan & uji dengan make run ...
  git add <berkas-spesifik>
  git diff --staged --stat
  git commit -m "feat: deskripsi perubahan"
  git push -u origin feature/<nama>-<fitur>