# Yearly Recap — Data Contract (Neutral, Android + Website)

> **Status:** Kontrak netral untuk dipakai bersama Android (native Compose) dan website (nanti).
> **Scope:** **YEARLY ONLY.** Tidak ada monthly recap di Android. Breakdown bulanan hanya boleh muncul sebagai **Slide 8 (Month by Month)** di dalam yearly recap.
> **Sumber desain:** `Reports/yearly.html` + `Reports/report.css` + `Reports/png/yearly-01.png` … `yearly-09.png` (yang tersedia di environment ini: `yearly.html`, `report.css`, `preview.js`). File `original/report.js` / `Main.html` **belum tersedia** — definisi metrik di bawah ini adalah kontrak yang harus divalidasi ulang begitu file tersebut tersedia. Jangan mengarang definisi baru.

## 1. Periode & identitas

| Field | Tipe | Arti |
|---|---|---|
| `accountId` | string | ID akun terautentikasi. Semua agregasi **hanya** untuk akun ini. |
| `year` | int (YYYY) | Tahun kalender. Periode = 1 Jan 00:00 – 31 Des 23:59 (zona waktu akun). |
| `isCompleteYear` | bool | `true` hanya jika tahun sudah selesai. Tahun berjalan = `false` dan harus ditampilkan transparan sebagai partial. |
| `generatedAt` | ISO-8601 | Waktu agregasi dibuat. |
| `sourceDeviceIds` | string[] | Device yang ikut digabung (hanya jika model event + backend mendukung multi-device untuk akun yang sama). |

## 2. Event input (yang dibutuhkan, belum tentu sudah ada di backend)

Kontrak ini **tidak** mengubah skema Supabase. Jika event di bawah belum ada, implementasi hanya boleh menghitung metrik yang bisa dihitung benar, dan gap-nya didokumentasikan (lihat §7).

```text
ListeningEvent {
  eventId: string
  accountId: string
  trackId: string
  artistId: string            // atau artistIds: string[]
  startedAt: ISO-8601
  listenedSeconds: int        // durasi yang benar-benar didengarkan
  isLoopReplay: bool          // true jika ini putaran ulang (loop) dari lagu yang sama
  deviceId: string
}

AppSessionEvent {
  eventId: string
  accountId: string
  startedAt: ISO-8601
  activeSeconds: int          // waktu aktif di dalam app
  deviceId: string
}
```

**Aturan pemisahan penting:** `listenedSeconds` (menit didengarkan) dan `activeSeconds` (waktu di app) adalah dua metrik berbeda. Jangan pernah menggabungkan atau menukar keduanya.

## 3. Output agregat yearly

```text
YearlyRecapData {
  accountId: string
  year: int
  isCompleteYear: bool

  totalListeningMinutes: int          // SUM(listenedSeconds) / 60, dibulatkan ke bawah
  totalListeningHours: int            // totalListeningMinutes / 60
  totalListeningRemainderMinutes: int // totalListeningMinutes % 60
  totalPlays: int                     // COUNT(ListeningEvent)
  totalLoops: int                     // COUNT WHERE isLoopReplay = true
  loopSharePercent: double?           // totalLoops / totalPlays * 100, null jika totalPlays = 0
  uniqueTrackCount: int               // COUNT DISTINCT trackId
  uniqueArtistCount: int              // COUNT DISTINCT artistId

  totalAppMinutes: int                // SUM(activeSeconds) / 60
  totalAppHours: int                  // totalAppMinutes / 60

  topTracks: TopTrack[0..5]           // diurutkan dari menit dengar (lihat §4)
  topArtists: TopArtist[0..5]         // diurutkan dari menit dengar
  topTrack: TopTrack?                 // = topTracks[0] jika ada

  busiestDay: BusiestDay?             // hari dengan total listenedSeconds terbesar
  personaLabels: PersonaLabel[]       // hanya jika didukung data nyata (lihat §5)

  previousYear: YearlyTotals?         // null jika tidak ada data tahun sebelumnya
  monthlyMinutes: MonthBucket[12]     // JAN..DES, urutan tetap, 0 jika tidak ada data

  hasEnoughData: bool                 // false => tampilkan empty state, jangan tampilkan angka 0 seolah nyata
}
```

### 3.1 TopTrack / TopArtist

```text
TopTrack {
  rank: int               // 1..5
  trackId: string
  title: string
  artistName: string
  coverUrl: string?        // URL artwork asli jika tersedia; null => placeholder tonal (bukan tile musik berwarna)
  plays: int               // COUNT event untuk track ini
  listeningMinutes: int    // SUM(listenedSeconds)/60 untuk track ini
  loops: int               // COUNT WHERE isLoopReplay untuk track ini
  shareOfListeningPercent: double?  // listeningMinutes / totalListeningMinutes * 100
}

TopArtist {
  rank: int
  artistId: string
  name: string
  coverUrl: string?
  plays: int
  listeningMinutes: int
}
```

### 3.2 BusiestDay & Persona

```text
BusiestDay {
  date: YYYY-MM-DD
  dayOfWeek: string        // mis. "Rabu" (lokal)
  listeningMinutes: int
}

PersonaLabel {
  code: string             // mis. "NIGHT OWL" — hanya jika aturan di §5 terpenuhi
  description: string
}
```

### 3.3 PreviousYear (Evolution)

```text
YearlyTotals {
  year: int
  totalListeningMinutes: int
  totalPlays: int
  totalAppMinutes: int
  totalLoops: int
}

EvolutionDelta {
  listeningMinutesPercent: double?  // null jika previousYear == null atau previous = 0
  playsPercent: double?
  appMinutesPercent: double?
  loopSharePercent: double?         // share tahun ini, bukan delta
}
```

**Aturan:** Jika `previousYear == null`, Slide 7 menampilkan “not enough data” / “belum ada data tahun sebelumnya”. **Dilarang mengarang persen YoY.**

### 3.4 MonthBucket (Slide 8 — satu-satunya breakdown bulanan yang diizinkan)

```text
MonthBucket {
  month: 1..12             // 1 = JAN … 12 = DES, urutan selalu 12 item
  label: string             // "JAN".."DES" (lokal: JAN, FEB, MAR, APR, MEI, JUN, JUL, AGU, SEP, OKT, NOV, DES)
  listeningMinutes: int     // 0 jika tidak ada event di bulan itu
}
```

Total Slide 8 harus sama dengan `totalListeningMinutes` (selisih hanya boleh karena pembulatan per-bucket; dokumentasikan jika terjadi).

## 4. Definisi urutan (harus divalidasi ke `original/report.js`)

Berdasarkan `yearly.html` (subtitle “diurutkan dari menit dengar”):

- **Top Songs & Top Artists diurutkan dari `listeningMinutes` DESC**, bukan dari jumlah putar. Jika seri, tie-breaker yang dipakai harus didokumentasikan (usulan: `plays DESC`, lalu `title/artistName ASC`) dan diselaraskan dengan `report.js` begitu tersedia.
- **Top Song percentile** (“Top X% dari total waktu dengar kamu”) = `shareOfListeningPercent` dari TopTrack #1. Jika `report.js` mendefinisikan percentile secara berbeda, definisi `report.js` yang menang.
- **Busiest day** = tanggal kalender dengan `SUM(listenedSeconds)` terbesar.
- **Loop replay** = event dengan `isLoopReplay = true`. Definisi “loop” (mis. lagu sama diputar ulang tanpa jeda vs. repeat mode) **belum terverifikasi** tanpa `report.js` — jangan menebak.

## 5. Persona labels (Slide 6)

Label seperti `NIGHT OWL`, `MARATHONER`, `RESIDENT` di `yearly.html` adalah **contoh ilustratif**. Di produksi, label hanya boleh tampil jika ada aturan berbasis data nyata yang terverifikasi dari `report.js`, contoh:

- `NIGHT OWL`: mayoritas `listenedSeconds` terjadi di jam malam (rentang jam harus dari `report.js`).
- `MARATHONER`: ada satu hari dengan `listenedSeconds` melebihi ambang dari `report.js`.
- `RESIDENT`: jumlah hari aktif melebihi ambang dari `report.js`.

Jika aturan belum terverifikasi → Slide 6 menampilkan busiest day saja (jika ada) atau empty state. **Jangan hardcode label sample.**

## 6. Aturan integritas (wajib)

1. **Sample values di `yearly.html` (9.063 menit, 3.021 putar, Day 1 / HONNE, dll.) adalah konten preview ilustratif. Dilarang dikirim sebagai statistik produksi.**
2. Jangan memfabrikasi top songs/artists, tanggal, menit, loop count, percentile, atau persen YoY.
3. Bedakan “minutes listened” vs “time in app” di semua UI dan field.
4. Agregasi multi-device hanya untuk akun yang sama dan hanya jika model event + backend mendukungnya.
5. Hormati batas akun & sign-out. Data satu akun tidak boleh bocor ke akun lain. Cache recap harus di-key per `accountId` + `year` dan dibersihkan saat sign-out.
6. Tahun berjalan = partial. Jangan menyiratkan tahun sudah lengkap sebelum selesai.
7. Jika `hasEnoughData == false` (tidak ada event / di bawah ambang yang disepakati), tampilkan empty state yang dirancang (“riwayat dengar belum cukup”), bukan slide dengan angka 0.
8. **Tidak ada perubahan skema/RLS/policy Supabase di task ini.** Jika kontrak backend belum ada, dokumentasikan kontrak yang hilang dan minta persetujuan sebelum perubahan backend.

## 7. Gap kontrak yang masih terbuka

| # | Gap | Dampak | Tindakan |
|---|---|---|---|
| G1 | `original/report.js` tidak tersedia | Definisi loop, persona, percentile, tie-breaker belum terverifikasi | Minta file; sementara pakai §4 sebagai usulan, jangan klaim final |
| G2 | `original/Main.html` tidak tersedia | Integrasi report/statistics website belum bisa direferensikan | Minta file; Android tetap native, tanpa WebView |
| G3 | `assets/covers/` tidak tersedia | Artwork top songs/artists belum bisa diuji dengan aset asli | Pakai `coverUrl` dari repository; fallback tonal, bukan tile musik |
| G4 | `assets/font.woff2` + `font-license.txt` tidak tersedia | Lisensi font belum bisa diverifikasi | **Jangan bundle font.** Pakai system font terdekat; dokumentasikan di `YEARLY_RECAP_SPEC.md` |
| G5 | `png/yearly-01..09.png` tidak tersedia | Verifikasi visual pixel-perfect belum bisa dilakukan | Acuan visual = `yearly.html` + `report.css`; minta PNG untuk QA final |
| G6 | Event model Android (listening/app-session) belum terverifikasi ada di backend | Metrik mungkin belum bisa dihitung dari data nyata | Implementasi agregasi murni + repository interface; data nyata menyusul kontrak backend |

## 8. Contoh payload (ilustratif, BUKAN data produksi)

```json
{
  "accountId": "acct_example",
  "year": 2025,
  "isCompleteYear": false,
  "totalListeningMinutes": 9063,
  "totalPlays": 3021,
  "totalLoops": 477,
  "uniqueTrackCount": 5,
  "uniqueArtistCount": 5,
  "totalAppMinutes": 9783,
  "topTracks": [
    { "rank": 1, "trackId": "t1", "title": "Day 1", "artistName": "HONNE", "plays": 876, "listeningMinutes": 2628, "loops": 141, "shareOfListeningPercent": 29.0 }
  ],
  "monthlyMinutes": [
    { "month": 1, "label": "JAN", "listeningMinutes": 660 }
  ],
  "previousYear": null,
  "hasEnoughData": true
}
```

> Angka di atas disalin dari `yearly.html` hanya untuk menunjukkan bentuk payload. Jangan pernah menggunakannya sebagai data pengguna nyata.
