# ArcstoneCore - Wiki Player

## Tentang Plugin
ArcstoneCore adalah plugin aturan enchant untuk server Paper 1.20+.
Fungsinya menjaga balance PvP dan progression agar enchant tertentu tidak terlalu overpowered.

## Aturan Enchant di Server

### 1) Protection maksimal level II
- Enchant `Protection` hanya diizinkan sampai level `II`.
- Jika item atau buku punya `Protection III/IV`, levelnya akan diturunkan ke `II`.

### 2) Fire Aspect dinonaktifkan
- `Fire Aspect` tidak bisa didapat dari enchanting table.
- `Fire Aspect` juga tidak bisa ditambahkan lewat anvil.
- Jika ada item/buku yang punya `Fire Aspect`, enchant tersebut akan dihapus.

### 3) Sharpness maksimal level IV
- Enchant `Sharpness` hanya diizinkan sampai level `IV`.
- Jika item atau buku punya `Sharpness V+`, levelnya akan diturunkan ke `IV`.

### 4) Mace tidak bisa dienchant
- Mace tidak bisa diberi enchant baru.
- Jika ditemukan mace yang sudah ber-enchant, enchant pada mace akan dibersihkan.

### 5) Mending dari trade villager dibuat lebih langka
- Saat villager generate trade baru, trade yang berisi `Mending` tidak selalu lolos.
- Peluang lolosnya bisa diatur admin di config.

### 6) Mending dari fishing loot dibuat lebih langka
- Saat memancing dan dapat loot dengan `Mending`, loot tersebut tidak selalu dipertahankan.
- Peluang lolosnya bisa diatur admin di config.

## Yang Akan Player Rasakan di Gameplay
- Hasil enchant di enchanting table bisa berubah mengikuti aturan server.
- Kombinasi anvil tertentu bisa gagal (result kosong) kalau melanggar aturan.
- Enchant terlarang bisa otomatis hilang saat item diproses sistem server.
- Mending dari villager/fishing akan terasa lebih susah didapat dibanding vanilla biasa.

## FAQ

### Kenapa enchant saya tiba-tiba hilang atau turun level?
Karena enchant tersebut melanggar aturan server (misalnya Fire Aspect, Protection di atas II, atau Sharpness di atas IV).

### Kenapa mace saya tidak bisa dienchant?
Memang dibatasi oleh aturan server untuk menjaga balance.

### Apakah aturan ini bisa berubah?
Bisa. Admin server dapat menyalakan/mematikan aturan tanpa restart penuh server.

## Catatan Untuk Player
- Selalu cek ulang hasil item di anvil/enchanting table sebelum menekan konfirmasi.
- Jika kamu merasa item berubah tidak wajar, laporkan ke staff dan sertakan detail itemnya.
