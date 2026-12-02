# 🎸 DOKUMENTASI LENGKAP FITUR BACKEND & DSP AUDIO ENGINE — STRINGLY

Dokumen ini berisi penjelasan komprehensif mengenai seluruh **fitur backend, pemrosesan sinyal digital (DSP), algoritma musik, dan audio engine** yang telah dibangun pada aplikasi **Stringly**.

---

## 📌 DAFTAR FITUR BACKEND YANG DIKERJAKAN

1. **Guitar Tuner Engine & YIN Pitch Detector** (Setem Gitar Real-Time)
2. **Metronome Audio Engine** (Pewaktu Tempo Rendah-Latensi)
3. **Chord Library Catalog & Canvas Diagram Engine** (Katalog 84 Chord & Diagram Fretboard)
4. **Music Chord Transposer & Song Engine** (Sistem Chord Lagu, Transpose & Auto-Scroll)
5. **ChordFeedback — Real-Time Polyphonic Audio DSP Pipeline** (Umpan Balik Deteksi Chord Gitar Real-Time dari Mikrofon)

---

## 1. GUITAR TUNER ENGINE & YIN PITCH DETECTOR

### 🎯 Fungsi Utama
Merekam suara gitar dari mikrofon HP secara *real-time*, menghitung frekuensi nada dominan ($Hz$), menentukan senar gitar yang sedang dipetik (E2, A2, D3, G3, B3, E4), serta menghitung selisih deviasi ketepatan nada (*cents offset*).

### 🛠️ Komponen Kode & Fungsi Utama
- **`app/src/main/java/com/stringly/app/tuner/YinPitchDetector.kt`**:
  - Mengimplementasikan **Algoritma YIN Pitch Detection** untuk estimasi frekuensi fundamental ($f_0$) yang sangat presisi pada sinyal audio monofonik.
  - **Fungsi `detectPitch(pcmBuffer, sampleRate)`**:
    1. **Difference Function**: Menghitung kuadrat selisih autokorelasi sinyal audio:
       $$d(\tau) = \sum_{j=1}^{W} (x[j] - x[j + \tau])^2$$
    2. **Cumulative Mean Normalized Difference Function (CMNDF)**:
       $$d'(\tau) = \frac{d(\tau)}{\frac{1}{\tau} \sum_{j=1}^{\tau} d(j)}$$
       Menghilangkan kecenderungan nilai nol pada lag kecil.
    3. **Absolute Thresholding**: Mencari lag $\tau$ pertama di mana $d'(\tau) < \text{threshold}$ (misal $0.15$).
    4. **Parabolic Interpolation**: Melakukan interpolasi parabola di sekitar puncak lokal $\tau$ untuk mendapatkan resolusi frekuensi sub-bin (*fractional lag*).
    5. **Konversi Frekuensi**: $f_0 = \frac{\text{sampleRate}}{\tau_{\text{interpolated}}}$.

- **`app/src/main/java/com/stringly/app/tuner/GuitarTunerEngine.kt`**:
  - Merekam sampel audio 16-bit PCM dari mikrofon menggunakan Android `AudioRecord`.
  - Mengelola profil tuning: **Standard (EADGBE)**, **Eb Standard**, **Drop D**, **Drop C**.
  - **Kalkulasi Cents Offset**:
    $$\Delta \text{cents} = 1200 \times \log_2\left(\frac{f_{\text{detected}}}{f_{\text{target}}}\right)$$
    - Toleransi nada pas: $|\Delta \text{cents}| \le 5\text{ cents}$.

---

## 2. METRONOME AUDIO ENGINE

### 🎯 Fungsi Utama
Menghasilkan suara ketukan tempo (*click track*) yang sangat stabil dan akurat tanpa adanya jeda/lag (*jitter*) menggunakan sintesis audio digital langsung.

### 🛠️ Komponen Kode & Fungsi Utama
- **`app/src/main/java/com/stringly/app/metronome/MetronomeEngine.kt`**:
  - **Dukungan Tempo**: 30 BPM hingga 300 BPM.
  - **Sinyatur Waktu (Time Signatures)**: 2/4, 3/4, 4/4, 6/8.
  - **Sintesis Audio Lintas-Hardware (`AudioTrack`)**:
    Menghasilkan gelombang sinus (*sine wave*) secara matematis pada buffer PCM 16-bit di memori:
    - Ketukan Pertama (Accent Beat): Gelombang sinus $1000\text{ Hz}$ (suara *high click*).
    - Ketukan Biasa (Normal Beat): Gelombang sinus $800\text{ Hz}$ (suara *low click*).
  - **Logika Pewaktu Rendah-Latensi**:
    Interval waktu antar ketukan dihitung dengan presisi milidetik:
    $$\text{intervalMs} = \frac{60000}{\text{BPM}}$$
    Menggunakan coroutine loop pada `Dispatchers.Default` dengan pengaturan waktu jeda berbasis `System.currentTimeMillis()` untuk mencegah drift tempo.

---

## 3. CHORD LIBRARY CATALOG & CANVAS DIAGRAM ENGINE

### 🎯 Fungsi Utama
Menyediakan katalog database 84 chord gitar lengkap (12 root kromatik $\times$ 7 kualitas chord) beserta 192 bentuk voicing, serta menggambar diagram fretboard gitar horizontal interaktif yang ramah pengguna.

### 🛠️ Komponen Kode & Fungsi Utama
- **`app/src/main/java/com/stringly/app/chordlibrary/model/ChordLibraryCatalog.kt`**:
  - Sumbu data tunggal (*Single Source of Truth*) yang memuat **84 Chord Definitions** (Major, Minor, Dominant 7, Major 7, Add9, Sus2, Sus4).
  - Menyimpan data **192 Voicings**:
    - `frets`: Array 6 senar (low E2 hingga high e4, $-1 = \text{muted}$, $0 = \text{open}$, $1..24 = \text{fret}$).
    - `fingerNumbers`: Array 6 nomor jari ($0 = \text{open/muted}$, $1 = \text{telunjuk}$, $2 = \text{tengah}$, $3 = \text{manis}$, $4 = \text{kelingking}$).
    - `baseFret`: Posisi fret dasar (misal $1, 3, 5$).
    - `barres`: Daftar segmen barre chord (`fret`, `firstStringIndex`, `lastStringIndex`, `fingerNumber`).
  - **Fungsi API Lookup**:
    - `getEntriesForSection(sectionRoot)`: Mengambil chord untuk seksi A–G.
    - `getEntriesForRoot(root)`: Mengambil chord berdasarkan root (termasuk enharmonis seperti $C\# \leftrightarrow Db$).
    - `getEntry(root, qualityId)`: Mengambil entri chord spesifik.

- **`app/src/main/java/com/stringly/app/ui/components/GuitarFretboardDiagram.kt`**:
  - Menggambar fretboard gitar horizontal menggunakan Jetpack Compose `Canvas`:
    1. **Nomor Jari (1–4)**: Digambar di tengah dot oranye menggunakan `TextMeasurer` dengan font tebal berwarna putih.
    2. **Kapsul Barre Chord**: Digambar sebagai kapsul vertikal membulat (*rounded capsule*) melintasi rentang senar dengan nomor jari barre di tengahnya.
    3. **Indikator Base Fret (`3fr`)**: Digambar di ruang margin atas di atas garis senar teratas tanpa menumpuk dengan penanda X/O.
    4. **Penanda X/O**: Digambar di sebelah kiri nut sejajar dengan garis senarnya masing-masing.

---

## 4. MUSIC CHORD TRANSPOSER & SONG ENGINE

### 🎯 Fungsi Utama
Membaca dan mengurai lagu dari file `songs.json`, menyediakan fitur **Transpose Chord Real-Time** (menaikkan/menurunkan nada lagu), serta **Auto-Scroll** lirik/chord.

### 🛠️ Komponen Kode & Fungsi Utama
- **`app/src/main/java/com/stringly/app/musicchord/repository/SongRepository.kt`**:
  - Mengurai file `songs.json` dari assets aplikasi menjadi struktur objek Kotlin `Song` dan `ChordMarker`.
- **`app/src/main/java/com/stringly/app/musicchord/transpose/ChordTransposer.kt`**:
  - **Fungsi `transposeChord(chordName, semitones)`**:
    1. Mengurai nama chord menjadi nada dasar (*root*) dan akhiran (*suffix/quality*), misal `Cmaj7` $\rightarrow$ root `C`, suffix `maj7`.
    2. Menghitung indeks pitch class dasar $PC \in [0..11]$.
    3. Menggeser pitch class sesuai jumlah semitone:
       $$PC_{\text{new}} = (PC_{\text{old}} + \text{semitones}) \pmod{12}$$
    4. Mengonversi kembali pitch class baru ke notasi nada standar (misal $+2$ semitones: $C \rightarrow D$, $Am \rightarrow Bm$, $F\#m \rightarrow G\#m$).
    5. Menjaga kualitas chord asli (`m`, `7`, `maj7`, `add9`, `sus4`, dll.) tetap utuh.
- **`app/src/main/java/com/stringly/app/musicchord/autoscroll/AutoScrollController.kt`**:
  - Mengontrol kecepatan gulir otomatis halaman lirik dan chord lagu berdasarkan parameter BPM/kecepatan pengguna.

---

## 5. CHORDFEEDBACK — REAL-TIME POLYPHONIC AUDIO DSP PIPELINE

Fitur paling kompleks pada aplikasi ini adalah **ChordFeedback Engine**, yaitu sistem analisis sinyal audio polifonik *real-time* yang mampu mendeteksi chord gitar yang dipetik pengguna melalui mikrofon HP dan memberikan umpan balik (*Correct, Incorrect, Unclear, Unsupported*).

Pengerjaan ChordFeedback dibagi menjadi beberapa Stage terstruktur:

```
[Mikrofon HP] 
      │
      ▼ (ChordAudioCaptureEngine — Stage 3)
[ChordAudioFrame: ShortArray 16-bit PCM + SampleRate]
      │
      ▼ (ChordFeedbackAudioPipeline — Stage 4D: Window 16384, Hop 8192)
[Window PCM 16,384 Sampel]
      │
      ▼ (ChordSignalProcessor — Stage 4A: Normalisasi, DC Removal, Hann Window)
[RealFft — Stage 4A: Radix-2 Cooley-Tukey FFT]
      │
      ▼
[ChordSpectrum: 8,193 Bin Spektrum Amplitudo]
      │
      ▼ (ChromaExtractor — Stage 4B: Filter [70-1400Hz], MIDI = 69 + 12*log2(f/440))
[ChromaFeatures: Vektor Energi 12 Pitch Class C..B]
      │
      ▼ (MajorChordClassifier — Stage 4C: Template Matching 7 Major A-G)
[ChordDetectionResult: Status (CORRECT / INCORRECT / UNCLEAR / UNSUPPORTED)]
      │
      ▼
[Layar UI / QA Test Screen — Stage 2 & 4D]
```

### 🛠️ Rincian Komponen Kode & Logika Matematika

#### **A. Model Data & Audio Referensi (`ChordModels.kt` & Assets)**
- **`app/src/main/java/com/stringly/app/chordfeedback/model/ChordModels.kt`**:
  - Mendefinisikan ke-7 Chord Major Utama (**A, B, C, D, E, F, G Major**) beserta daftar pitch class nada penyusunnya (*triad pitch classes*):
    - **A Major**: $[9, 1, 4]$ ($A, C\#, E$)
    - **B Major**: $[11, 3, 6]$ ($B, D\#, F\#$)
    - **C Major**: $[0, 4, 7]$ ($C, E, G$)
    - **D Major**: $[2, 6, 9]$ ($D, F\#, A$)
    - **E Major**: $[4, 8, 11]$ ($E, G\#, B$)
    - **F Major**: $[5, 9, 0]$ ($F, A, C$)
    - **G Major**: $[7, 11, 2]$ ($G, B, D$)
  - Menyimpan lokasi file rekaman audio gitar asli: `audio/chord_feedback/guitar_chord_[A-G]_major.wav`.

#### **B. Pemutar Audio Referensi (`ChordReferencePlayer.kt` & `ChordReferenceRepository.kt`)**
- Memutar rekaman audio gitar asli saat pengguna mengetuk kartu chord pada layar QA.
- Menggunakan `MediaPlayer.prepareAsync()` untuk penyiapan audio tanpa memblokir thread UI.
- Mengirimkan status pemutaran reaktif via `StateFlow<ReferencePlaybackState>` (`IDLE`, `PREPARING`, `PLAYING`, `COMPLETED`, `STOPPED`, `ERROR`).

#### **C. Engine Penangkap Mikrofon (`ChordAudioCaptureEngine.kt` — Stage 3)**
- Merekam audio dari mikrofon secara independen pada `Dispatchers.IO`.
- **Inisialisasi Sample Rate**: Memprioritaskan frekuensi $44,100\text{ Hz}$, dengan fallback otomatis ke $48,000\text{ Hz}$ jika perangkat tidak mendukung.
- **Transmisi Frame PCM**: Mengalirkan objek `ChordAudioFrame` (berisi array `pcmSamples`, `sampleRate`, `timestampNanos`, dan `frameNumber`) melalui `SharedFlow`. Array PCM di-copy secara stabil (`copyOf()`) agar tidak bermutasi saat dibaca oleh consumer DSP.
- **Metrik Sinyal**: Menghitung $RMS$ ter-normalisasi ($0..1$), Amplitudo Puncak (*Peak*), serta deteksi *Clipping* ($|sample| \ge 32760$).

#### **D. Transformasi Fourier Cepat & Pemroses Sinyal (`RealFft.kt` & `ChordSignalProcessor.kt` — Stage 4A)**
- **`RealFft.kt`**:
  - Algoritma **Radix-2 Cooley-Tukey FFT** murni dalam bahasa Kotlin.
  - Menerima array $N$ sampel bernilai riil (di mana $N = 2^k \ge 2$).
  - Melakukan permutasi bit-reversal dan kalkulasi kupu-kupu (*butterfly computation*) menggunakan faktor *twiddle* trigonometri $\mathrm{e}^{-j 2\pi k / N}$.
  - Menghasilkan spektrum magnitudo kompleks satu-sisi $X_k = \sqrt{\text{Re}_k^2 + \text{Im}_k^2}$ untuk $k \in 0 \dots N/2$.
- **`ChordSignalProcessor.kt`**:
  - Ukuran jendela FFT tetap $N = 16,384$ sampel.
  - **Normalisasi PCM**: Mengonversi PCM 16-bit ke skala $[-1.0, 1.0]$: $s_i = \frac{\text{pcm}_i}{32768.0}$.
  - **Pembersihan DC Offset**: Menghitung rerata bias DC $M = \frac{1}{N} \sum s_i$ dan menguranginya dari setiap sampel.
  - **Jendela Hann (Hann Windowing)**: Menerapkan koefisien jendela Hann simetris $w_i = 0.5 \times (1 - \cos(\frac{2\pi i}{N - 1}))$.
  - **Normalisasi Gain Koheren Persis**: Jumlah koefisien jendela Hann eksak $W_{\text{sum}} = \sum w_i = \frac{N - 1}{2} = 8191.5$.
  - **Skala Amplitudo Spektrum Satu-Sisi**:
    - Bin DC ($k = 0$) & Nyquist ($k = 8192$): $\text{mag}[k] = \frac{X_k}{8191.5}$.
    - Bin Lainnya ($k \in 1 \dots 8191$): $\text{mag}[k] = \frac{2 \times X_k}{8191.5}$.
    - Menghasilkan model `ChordSpectrum` berukuran $8,193$ bin dengan resolusi frekuensi $\frac{\text{sampleRate}}{16384} \approx 2.69165\text{ Hz/bin}$.

#### **E. Ekstraktor Vektor Energi Chroma (`ChromaExtractor.kt` — Stage 4B)**
- Mengonversi $8,193$ bin spektrum amplitudo menjadi vektor energi 12 pitch class kromatik ($C=0, C\#=1, D=2, D\#=3, E=4, F=5, F\#=6, G=7, G\#=8, A=9, A\#=10, B=11$).
- **Filter Frekuensi**: Hanya memproses bin dalam rentang nada dasar gitar $70.0\text{ Hz} \le f \le 1400.0\text{ Hz}$.
- **Konversi Frekuensi ke MIDI**:
  $$\text{midi} = \text{round}\left(69.0 + 12.0 \times \log_2\left(\frac{f}{440.0}\right)\right)$$
- **Penentuan Pitch Class**: $\text{pc} = ((\text{midi} \bmod 12) + 12) \bmod 12$.
- **Akumulasi Daya Spektral**: Masing-masing bin menyumbangkan daya $P = \text{magnitude}^2$ ke $\text{rawEnergies}[\text{pc}]$.
- **Normalisasi Terhadap Puncak**: Mengonversi energi ke skala $[0.0, 1.0]$ relatif terhadap energi pitch class terbesar. Menggunakan threshold `MIN_ENERGY_THRESHOLD = 1e-6` agar hening/derau latar tidak ter-normalisasi menjadi nilai 1.0 palsu.

#### **F. Klasifikasi Chord Major (`MajorChordClassifier.kt` — Stage 4C)**
- Mencocokkan vektor `ChromaFeatures` 12 dimensi terhadap ke-7 template chord Major (A–G).
- **Skor Triad Completeness**:
  $$\text{completeness} = \frac{\text{jumlah nada triad yang bernilai energi } \ge 0.20}{3.0} \in [0.0, 1.0]$$
- **Skor Chord Similarity**:
  $$\text{similarity} = \frac{\sum_{p \in \text{Triad}} \text{energi}_p}{\sum_{i=0}^{11} \text{energi}_i} \in [0.0, 1.0]$$
- **Pemenang Yakin (*Confident Winner*)**:
  Membutuhkan:
  - $\text{similarity}_1 \ge 0.65$
  - $\text{completeness}_1 = 1.0$ (ketiganya bernilai $\ge 0.20$)
  - Selisih margin kemenangan $\text{similarity}_1 - \text{similarity}_2 \ge 0.08$
- **Penentuan Status**:
  - Pemenang Yakin & Cocok dengan Target $\rightarrow$ **`CORRECT`**
  - Pemenang Yakin & Beda dari Target $\rightarrow$ **`INCORRECT`**
  - Energi $< 10^{-6}$ / Sinyal Ambigu $\rightarrow$ **`UNCLEAR`**
  - Ada $\ge 3$ nada jelas tapi tidak cocok dengan ke-7 template Major $\rightarrow$ **`UNSUPPORTED`**

#### **G. Integrasi Pipeline Audio Real-Time (`ChordFeedbackAudioPipeline.kt` — Stage 4D)**
- Mengintegrasikan penangkapan mikrofon Stage 3 dengan pemrosesan DSP Stage 4A, 4B, dan 4C secara *end-to-end*.
- **Akumulasi Window & Overlap 50%**: Mengakumulasi sampel PCM hingga $16,384$ sampel, lalu menggeser buffer sebesar $8,192$ sampel untuk window berikutnya.
- **Handling Diskontinuitas**: Mengacak dan mereset buffer parsial jika terjadi lompatan nomor frame (`frameNumber`) atau perubahan sample rate.
- **Atomisitas Target Snapshot (`TargetSnapshot`)**: Menggunakan versi target atomik untuk membuang hasil klasifikasi usang (*stale result*) jika pengguna mengganti target chord saat pemrosesan window sedang berlangsung.

---

## 📊 REKAPITULASI RANGKUMAN TEKNIS FITUR BACKEND

| Nama Fitur | Komponen Utama | Input Sinyal / Data | Algoritma Utama | Output Hasil |
|---|---|---|---|---|
| **Guitar Tuner** | `GuitarTunerEngine.kt`, `YinPitchDetector.kt` | Mikrofon (AudioRecord PCM 16-bit) | YIN Pitch Detection (CMNDF & Parabolic Interpolation) | Frekuensi Hz, Senar Gitar, Cents Offset |
| **Metronome** | `MetronomeEngine.kt` | Parameter BPM & Time Signature | Sintesis Gelombang Sinus `AudioTrack` Rendah-Latensi | Suara Ketukan Tempo (*Accent/Normal Click*) |
| **Chord Library** | `ChordLibraryCatalog.kt`, `GuitarFretboardDiagram.kt` | Database Master JSON (84 Chord, 192 Voicings) | Canvas Custom Drawing, Fret Offset & Barre Capsule | Tampilan Katalog & Diagram Fretboard Interaktif |
| **Song Chord Engine** | `SongRepository.kt`, `ChordTransposer.kt`, `AutoScrollController.kt` | Asset `songs.json` | Semitone Pitch Shift & Normalisasi Modulo 12 | Chord Lagu Ter-Transpose & Auto-Scroll Lirik |
| **ChordFeedback DSP** | `ChordAudioCaptureEngine.kt`, `RealFft.kt`, `ChordSignalProcessor.kt`, `ChromaExtractor.kt`, `MajorChordClassifier.kt`, `ChordFeedbackAudioPipeline.kt` | Mikrofon Real-Time (PCM 16-bit 44.1kHz) | Radix-2 Cooley-Tukey FFT, Hann Windowing, Chroma 12-Pitch Class, Template Matching | Status `CORRECT`, `INCORRECT`, `UNCLEAR`, `UNSUPPORTED` & Skor Akurasi |

---

## ✅ VERIFIKASI PENGUJIAN OTOMASI (UNIT TESTS)

Seluruh komponen backend dan DSP di atas dilengkapi dengan **91 Unit Test Otomatis** yang lulus 100%:
```bash
> Task :app:testDebugUnitTest
91 passed, 0 skipped, 0 failed

BUILD SUCCESSFUL
```

Dokumen ini dapat digunakan sebagai referensi lengkap saat menjelaskan fitur-fitur backend, logika matematika, serta arsitektur kode aplikasi **Stringly**.
