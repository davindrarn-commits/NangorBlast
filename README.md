# Nangor Blast

**Tugas Besar IF2010**
**Pemrograman Berorientasi Objek**
**Kelompok K1-D**

## Deskripsi Program

**Nangor Blast** merupakan permainan berbasis **Java** dengan konsep grid yang terinspirasi dari Bomberman. Pemain mengendalikan Deeper untuk menjelajahi map, menghindari dan mengalahkan musuh, memasang berbagai jenis bom, mengumpulkan power-up, lalu mencapai pintu keluar setelah seluruh musuh dan Boss dikalahkan.

Kelompok K1-D mengimplementasikan **Map Type B (Blue Resort)** dengan Boss **Leviathan**. Mekanisme lingkungannya adalah **Water Tile**, **Switch**, dan **Gate**. Water Tile memperlambat gerak pemain 50%, sedangkan Switch membuka atau menutup seluruh Gate sekaligus.

Antarmuka permainan berupa **GUI (Java Swing)** lengkap dengan sprite, HUD, animasi pemain, peringatan serangan Boss, dan bar health Boss.

## Pembagian Tugas

| Anggota | Tanggung jawab |
| --- | --- |
| **Olsen Danilson Sitohang** | Struktur awal pembagian tugas, scaffold repository (Gradle, Makefile, README awal), **GameWorld, GameState, GameLoop, Score, Command/CommandSource**, dan **Renderer**. |
| **Davindra Rasya Nugroho** | Repository GitHub, **Map**, mekanisme **Water Tile, Switch, Gate**, **Block** (Indestructible dan Destructible), dan **MapValidator**. |
| **Willhelmina Rachel Silalahi** | Drive terpusat dan dokumen pembagian tugas, **Player**, **Bomb** beserta turunannya (**NormalBomb, PumpedBomb, RemoteBomb**), dan **Explosion**. |
| **Muhammad Dhafin Faidhulhaq** | **Normal Enemy** (patrol/chase), **Boss Leviathan** beserta pola serangannya, dan **Power-Up**. |

## Daftar Fitur dan Status Pengerjaan

| Fitur / Modul | Cakupan | Status |
| --- | --- | --- |
| **F00 - Inisialisasi** | Pemuatan map, spawn entitas, validasi map, restart | Selesai |
| **F01 - Player** | Pergerakan, nyawa, respawn, invulnerability, aksi bomb | Selesai |
| **F02 - Bomb** | Normal Bomb, Pumped Bomb, Remote Bomb | Selesai |
| **F03 - Explosion** | Penyebaran ledakan, damage, chain reaction | Selesai |
| **F04 - Block** | Indestructible dan Destructible Block (drop Power-Up 30%) | Sebagian: Reinforced Block belum diimplementasikan (tidak dipakai pada Blue Resort) |
| **F05 - Enemy** | 3 Patrol Enemy, 2 Chase Enemy, Boss Leviathan (4 pola serangan, 2 fase) | Selesai |
| **F06 - Power-Up** | Bomb Up, Fire Up, Speed Up, Remote Detonator, Heart | Selesai |
| **F07 - Map** | Blue Resort, Water Tile, Switch, Gate, validasi map | Selesai |
| **F08 - Score** | Skor musuh dan Boss, bonus nyawa dan timer saat menang | Selesai |
| **F09 - Game Flow** | Menu, GameState, GameLoop, pause, WIN/LOSE | Selesai |
| **B01 - GUI** | Antarmuka grafis dengan Java Swing | Selesai |
| B02 - Bomb Kick | - | Tidak diimplementasikan |
| B03 - Map Maker | - | Tidak diimplementasikan |
| B04 - Local Multiplayer | - | Tidak diimplementasikan |

## Kebutuhan

- JDK 17 atau lebih baru
- `make` (Linux/macOS, atau Git Bash/WSL di Windows). Gradle tidak perlu dipasang; proyek memakai Gradle Wrapper (`gradlew`).
- Lingkungan dengan layar grafis (GUI Swing tidak dapat berjalan pada terminal tanpa display).

## Cara Kompilasi dan Menjalankan

Jalankan dari **folder root repository** agar file `config/blue_resort.txt` dan folder `assets/` terbaca.

```
make build    # kompilasi (gradlew installDist)
make run      # build lalu jalankan permainan (GUI)
make clean    # hapus hasil build
```

Tanpa `make` (mis. Windows biasa):

```
gradlew.bat installDist
build\install\NangorBlast\bin\NangorBlast.bat
```

Argumen opsional: `[path map] [path folder assets]`, contoh `NangorBlast config/blue_resort.txt assets`.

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

- **Input** (`SwingInputHandler`) hanya menerjemahkan tombol dari event thread Swing menjadi `Command` dan memasukkannya ke antrean; ia tidak mengubah state permainan.
- **Thread game loop** (`GameLoop`) tiap siklus mengambil `Command`, memanggil `update(deltaTime)` pada semua `Updatable`, memeriksa kondisi menang/kalah, lalu memanggil renderer.
- Semua timer dihitung dari `deltaTime`, sehingga jeda cukup dengan berhenti memanggil `update`. Restart membangun ulang `GameWorld` dari inisialisasi.
- **Renderer** (`GamePanel`) hanya membaca `GameWorld` (pemisahan Model - View).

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
  ```
