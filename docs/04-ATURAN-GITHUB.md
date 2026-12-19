# Aturan GitHub Kelompok (Wajib Dibaca)

> Baca ini sebelum commit pertama. Konsep proyek: [01-PANDUAN-TEKNIS](01-PANDUAN-TEKNIS.md).

## Aturan Utama (ingat 5 ini saja)
1. **Jangan pernah kerja langsung di `main`.** `main` = versi yang sudah pasti jalan.
2. **Satu orang punya satu branch** untuk modulnya sendiri.
3. **Commit sedikit-sedikit tapi sering.** Jangan menumpuk lalu commit sekali di akhir.
4. **Masuk ke `main` hanya lewat Pull Request (PR)**, dan harus dicek 1 teman dulu.
5. **Commit pakai akun GitHub sendiri.** Dosen menilai dari riwayat commit, jadi jangan titip ke teman.

---

## Nama Branch

| Orang | Modul | Branch |
|---|---|---|
| Bintang Aura Aprilian | Pengguna & Autentikasi | `refactor/auth` |
| Averose Arthur | Data Master | `refactor/catalog` |
| Attaqi Fadhil Arifianto | Transaksi | `refactor/order` |
| Hafidz Azki | Laporan & Keuangan | `refactor/report` |
| Bersama | Proyek Java + kode bersama (`Main`, `Database`, dll.) | `refactor/core` |

---

## Langkah Pertama Kali (cukup sekali)

```bash
git clone <link-repo>
cd <nama-folder>
git config user.name "Nama Kamu"
git config user.email "email-github-kamu@gmail.com"
git checkout -b refactor/auth        # ganti dengan branch kamu
git push -u origin refactor/auth
```

> Email harus **sama dengan email akun GitHub**. Kalau berbeda, commit kamu tidak tercatat atas namamu.

---

## Rutinitas Setiap Kali Mau Ngoding

**1. Ambil update terbaru dulu**
```bash
git checkout main
git pull
git checkout refactor/auth           # branch kamu
git merge main
```

**2. Ngoding seperti biasa** ✍️

**3. Simpan dan kirim**
```bash
git add .
git commit -m "refactor(auth): add User class"
git push
```

Ulangi langkah 2 dan 3 setiap selesai satu bagian kecil.

---

## Cara Menulis Pesan Commit

Formatnya: **`jenis(modul): apa yang dikerjakan`**. Tulis dalam bahasa Inggris dan singkat.

| Jenis | Kapan dipakai | Contoh |
|---|---|---|
| `refactor` | Mengubah struktur kode ke OOP | `refactor(order): move SQL to OrderRepository` |
| `feat` | Menambah hal baru | `feat(report): add CSV exporter` |
| `fix` | Membetulkan error | `fix(auth): fix login session bug` |
| `docs` | Dokumen atau diagram | `docs: add class diagram` |
| `test` | Kode untuk testing / stub | `test(order): add payment stub` |
| `chore` | Urusan lain-lain (setup, config) | `chore: import original PBL code` |

❌ Jangan: `update`, `fix`, `asdf`, `final`, `final banget`
✅ Pakai: `refactor(catalog): add Product entity`

---

## Cara Membuat Pull Request (PR)

Buat PR kalau satu bagian sudah selesai dan **sudah dites jalan**.

1. Buka repo di GitHub, lalu klik **"Compare & pull request"**.
2. Pastikan arahnya: `refactor/auth` → `main`.
3. Isi judul dan keterangan singkat, misalnya:
   ```
   Judul: refactor(auth): add User hierarchy

   - Tambah class User, Pembeli, Staff, Admin
   - Ganti cek role pakai if menjadi method
   - Sudah dites: login 3 peran berhasil
   ```
4. Di kolom **Reviewers**, pilih 1 teman.
5. Tunggu disetujui (Approve), baru klik **Merge**.

**Kalau kamu jadi reviewer:** buka tab **Files changed**, cek sekilas, coba jalankan kalau sempat, lalu klik **Approve** atau tulis komentar kalau ada yang aneh.

> 💡 Pecah jadi PR kecil-kecil (misal: 1 PR untuk entity, 1 PR untuk repository). Jangan 1 PR raksasa di akhir.

---

## Kalau Muncul Conflict 😵

Conflict terjadi kalau dua orang mengubah baris yang sama.

1. Buka file yang bermasalah dan cari tanda seperti ini:
   ```
   <<<<<<< HEAD
   kode kamu
   =======
   kode teman
   >>>>>>> main
   ```
2. Pilih kode yang benar (atau gabungkan), lalu **hapus tanda-tandanya**.
3. Simpan dan kirim:
   ```bash
   git add .
   git commit -m "fix: resolve merge conflict"
   git push
   ```
4. Kalau bingung, **jangan asal hapus kode teman.** Tanya di grup dulu.

---

## 🚫 DILARANG
- `git push --force`, karena bisa menghapus kerjaan orang lain
- Commit file `.env` (berisi password database)
- Commit hasil kompilasi Java (`out/`, `build/`, `dist/`, `*.class`) dan file IDE pribadi (`nbproject/private/`, `.vscode/`, `.idea/`). Folder `lib/` berisi JAR **boleh** di-commit.
- Mengubah file modul orang lain tanpa bilang dulu
- Commit semua kerjaan sekali di akhir, karena nilai kerja tim dihitung dari commit yang merata
- Merge PR sendiri tanpa dicek teman

---

## ✅ Target Minimal Tiap Orang
- Commit **minimal 2–3 kali per minggu**
- Minimal **3–5 PR** sampai proyek selesai
- Pernah **me-review PR teman** minimal 1–2 kali

---

> 💡 **Kalau ragu, tanya di grup dulu sebelum push.** Lebih baik telat 10 menit daripada merusak `main`.
