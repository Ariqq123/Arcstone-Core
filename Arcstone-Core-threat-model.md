## Executive summary
ArcstoneCore memiliki dua tema risiko utama: bypass kebijakan enchant karena enforcement hanya di jalur anvil/enchant table, dan kelemahan otorisasi di GUI listener yang tidak memvalidasi permission saat klik. Pada konteks server publik, risiko paling relevan adalah integritas aturan game (Protection max II, Fire Aspect off, mace tidak bisa dienchant) yang masih dapat dilanggar lewat sumber item enchanted di luar event yang dicakup listener.

## Scope and assumptions
- In-scope paths:
- `src/main/java/com/arcstone/core/ArcstoneCorePlugin.java`
- `src/main/java/com/arcstone/core/command/ArcstoneAdminCommand.java`
- `src/main/java/com/arcstone/core/listener/EnchantRuleListener.java`
- `src/main/java/com/arcstone/core/listener/AdminGuiListener.java`
- `src/main/java/com/arcstone/core/gui/AdminToggleGui.java`
- `src/main/resources/plugin.yml`
- `src/main/resources/config.yml`
- Out-of-scope:
- Paper internals, JVM internals, OS/container hardening detail, dan plugin lain (dikonfirmasi tidak ada).
- Assumptions:
- Server Paper 1.20+ bersifat publik (untrusted players).
- Player biasa tidak punya akses `/enchant` atau command bypass sejenis.
- Tidak ada plugin lain yang membuat inventory GUI custom.
- Aturan gameplay yang ingin dijaga adalah tidak ada enchant Protection di atas II, Fire Aspect nonaktif, dan mace tidak bisa ditambah enchant.
- Open questions yang bisa mengubah ranking risiko:
- Apakah enchanted loot/trade vanilla (mis. item dari villager/loot chest) dianggap boleh atau juga harus disanitasi oleh plugin.

## System model
### Primary components
- `ArcstoneCorePlugin` menginisialisasi listener/command dan reload config (`src/main/java/com/arcstone/core/ArcstoneCorePlugin.java:18`).
- `ArcstoneAdminCommand` menerima subcommand `reload`, `gui`, `toggle` dengan gate permission `arcstonecore.admin` (`src/main/java/com/arcstone/core/command/ArcstoneAdminCommand.java:27`).
- `AdminToggleGui` membuat inventory GUI admin berdasarkan title dari config (`src/main/java/com/arcstone/core/gui/AdminToggleGui.java:27`).
- `AdminGuiListener` memproses klik/drag pada GUI berdasar title inventory (`src/main/java/com/arcstone/core/listener/AdminGuiListener.java:24`).
- `EnchantRuleListener` menegakkan aturan enchant untuk event `PrepareItemEnchantEvent`, `EnchantItemEvent`, dan `PrepareAnvilEvent` (`src/main/java/com/arcstone/core/listener/EnchantRuleListener.java:31`).
- `config.yml` menyimpan toggle kebijakan enchant dan judul GUI (`src/main/resources/config.yml:1`).

### Data flows and trust boundaries
- Public Player -> Enchanting/Anvil event callbacks -> `EnchantRuleListener`; data: `ItemStack`, `EnchantmentOffer`, map enchant; channel: Bukkit in-process event bus; security guarantees: tidak ada auth khusus (semua player bisa trigger); validasi/enforcement: null checks, clamp level Protection, remove Fire Aspect, cancel enchant mace (`src/main/java/com/arcstone/core/listener/EnchantRuleListener.java:31`).
- Admin Player -> `/arcstonecore` command -> `ArcstoneAdminCommand`; data: args command dan state toggle; channel: Bukkit command dispatch; security guarantees: permission check `sender.hasPermission("arcstonecore.admin")`; validasi: parser subcommand dan enum option (`src/main/java/com/arcstone/core/command/ArcstoneAdminCommand.java:28`).
- Player inventory click/drag -> `AdminGuiListener`; data: title inventory, slot index, click action; channel: inventory event callbacks; security guarantees: identifikasi GUI hanya via title string, tanpa re-check permission; validasi: bounds `rawSlot` pada top inventory (`src/main/java/com/arcstone/core/listener/AdminGuiListener.java:25`).
- Operator config file -> `reloadConfig()` -> `RuleSettings`; data: YAML boolean/int toggle; channel: local filesystem; security guarantees: bergantung ACL host/panel; validasi: `protection-cap.max-level` di-clamp 1..2 (`src/main/java/com/arcstone/core/config/RuleSettings.java:23`).

#### Diagram
```mermaid
flowchart TD
P["Public Player"]
A["Admin Player"]
E["Enchant Events"]
G["GUI Events"]
C["Admin Command"]
R["ArcstoneCore Runtime"]
F["Config File"]

P -->|item actions| E
E -->|event data| R
A -->|command args| C
C -->|validated toggle| R
A -->|inventory clicks| G
G -->|slot actions| R
F -->|reload yaml| R
R -->|enforce rules| P
```

## Assets and security objectives
| Asset | Why it matters | Security objective (C/I/A) |
|---|---|---|
| Enchantment policy state (`disable-fire-aspect`, `disable-mace-enchant`, protection cap) | Menentukan fairness gameplay server publik | Integrity, Availability |
| Permission boundary `arcstonecore.admin` | Mencegah player biasa mengubah aturan global | Integrity |
| Item enchant metadata pemain | Langsung mempengaruhi combat balance dan ekonomi item | Integrity |
| Main-thread server performance | Event spam/toggle spam dapat mengganggu TPS | Availability |
| `config.yml` di disk | Sumber kebijakan persist antar restart/reload | Integrity, Availability |

## Attacker model
### Capabilities
- Player publik bisa bebas melakukan interaksi anvil/enchant table berulang.
- Player publik bisa memanfaatkan mekanik vanilla untuk memperoleh item enchanted dari sumber non-command.
- Attacker bisa mencoba menyalahgunakan workflow admin jika ada celah otorisasi GUI.

### Non-capabilities
- Tidak punya akses `/enchant` atau command admin.
- Tidak ada plugin lain untuk membuka GUI custom arbitrer.
- Tidak diasumsikan attacker punya akses shell/panel server (kecuali threat terpisah untuk hardening host).

## Entry points and attack surfaces
| Surface | How reached | Trust boundary | Notes | Evidence (repo path / symbol) |
|---|---|---|---|---|
| `/arcstonecore` command | Chat command oleh admin | Admin -> Plugin runtime | Ada permission check sebelum aksi | `src/main/java/com/arcstone/core/command/ArcstoneAdminCommand.java:27` |
| GUI click/drag | Klik inventory title sama dengan GUI | Player -> Plugin runtime | Tidak ada permission check di listener | `src/main/java/com/arcstone/core/listener/AdminGuiListener.java:24` |
| Enchant table prepare/apply | Interaksi enchant table | Public player -> Plugin runtime | Menangani offer dan hasil enchant | `src/main/java/com/arcstone/core/listener/EnchantRuleListener.java:31` |
| Anvil prepare result | Interaksi anvil combine/rename | Public player -> Plugin runtime | Sanitasi Fire Aspect/Protection dan blok enchant baru pada mace | `src/main/java/com/arcstone/core/listener/EnchantRuleListener.java:98` |
| Config reload/write | `reload` command, GUI reload/toggle | Admin/operator -> Filesystem/runtime | Menulis config sinkron dan reload pada main thread | `src/main/java/com/arcstone/core/ArcstoneCorePlugin.java:48` |

## Top abuse paths
1. Goal: melanggar policy Protection max II. Langkah: attacker memperoleh armor/item ber-Protection III/IV dari sumber vanilla non-anvil/enchant table -> plugin tidak men-scan item existing -> item tetap dipakai. Dampak: integrity aturan enchant turun.
2. Goal: memakai Fire Aspect meski dinonaktifkan. Langkah: attacker memperoleh weapon Fire Aspect dari sumber item existing -> plugin hanya memfilter jalur anvil/enchant table -> enchant tetap aktif di combat. Dampak: fairness PvP terganggu.
3. Goal: ubah toggle plugin tanpa hak admin. Langkah: attacker menemukan cara membuka inventory dengan title GUI yang sama -> klik slot toggle/reload -> listener memproses tanpa check permission. Dampak: aturan global berubah.
4. Goal: menurunkan availability server. Langkah: akun admin (atau akun yang berhasil abuse GUI) spam toggle -> tiap aksi melakukan `saveConfig()` + `reloadConfig()` sinkron -> spike I/O dan potensi lag. Dampak: TPS menurun.
5. Goal: menyamarkan abuse konfigurasi. Langkah: attacker dengan hak admin mengubah toggle via GUI -> tidak ada audit log terstruktur ke console/file -> perubahan sulit ditelusuri cepat. Dampak: deteksi dan respons insiden terlambat.

## Threat model table
| Threat ID | Threat source | Prerequisites | Threat action | Impact | Impacted assets | Existing controls (evidence) | Gaps | Recommended mitigations | Detection ideas | Likelihood | Impact severity | Priority |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| TM-001 | Public player | Player dapat memperoleh item enchanted dari sumber non-anvil/enchant table | Gunakan item Protection III/IV atau Fire Aspect yang tidak pernah melewati listener sanitize | Aturan enchant inti bisa dibypass | Item enchant metadata, policy state | Enforcement pada `PrepareItemEnchantEvent`, `EnchantItemEvent`, `PrepareAnvilEvent` (`src/main/java/com/arcstone/core/listener/EnchantRuleListener.java:31`) | Tidak ada sanitasi untuk item existing saat join/inventory/equipment update | Tambah enforcement saat item digunakan/dipindah (mis. inventory events, equip events) dan/atau periodic sanitizer task untuk item pemain online | Log setiap item yang disanitasi/ditolak dengan UUID pemain + enchant | Medium | High | high |
| TM-002 | Public player | Attacker bisa membuka inventory dengan title GUI yang sama | Klik slot toggle/reload agar listener mengubah config tanpa hak admin | Integritas rule global dan availability bisa terganggu | Permission boundary, policy state | Permission check ada di command path (`src/main/java/com/arcstone/core/command/ArcstoneAdminCommand.java:28`) | `AdminGuiListener` tidak cek permission dan identifikasi GUI berbasis title string (`src/main/java/com/arcstone/core/listener/AdminGuiListener.java:25`) | Tambah `player.hasPermission("arcstonecore.admin")` pada listener dan gunakan custom `InventoryHolder` untuk identitas GUI (bukan title) | Audit log unauthorized click attempt + alert jika ada click di GUI tanpa permission | Low | High | medium |
| TM-003 | Malicious/compromised admin | Hak admin atau jalur abuse TM-002 | Spam toggle/reload sehingga `saveConfig` + `reloadConfig` berjalan sinkron berulang | Lag/TPS drop sementara | Server performance availability | Permission `arcstonecore.admin` default op (`src/main/resources/plugin.yml:16`) | Tidak ada rate limit/debounce untuk operasi write+reload | Tambah cooldown per sender, debounce writes, atau queue write async dengan flush terkontrol | Metrik jumlah toggle per menit + monitor TPS drop saat command dipakai | Low | Medium | low |
| TM-004 | Malicious admin / insider abuse | Hak admin valid | Ubah rule lewat GUI/command tanpa jejak audit terstruktur | Sulit investigasi saat abuse policy terjadi | Auditability, policy integrity | Pesan feedback hanya ke player yang klik (`src/main/java/com/arcstone/core/listener/AdminGuiListener.java:56`) | Tidak ada log structured ke console/file yang mencatat actor dan perubahan | Tambah `getLogger().info` berisi actor UUID, source (GUI/command), old->new value, timestamp | Alert dari parser log saat toggle sering berubah | Medium | Medium | medium |
| TM-005 | Host-level attacker | Akses filesystem panel/host | Edit `config.yml` lalu reload untuk mematikan aturan | Semua kontrol plugin bisa dimatikan permanen | Config integrity, policy state | Clamp protection max 1..2 (`src/main/java/com/arcstone/core/config/RuleSettings.java:26`) | Tidak ada integritas file check; sepenuhnya bergantung ke hardening host | Perketat ACL panel/OS, least privilege user server, file integrity monitoring untuk `plugins/ArcstoneCore/config.yml` | Pantau hash file config dan alert saat berubah di luar maintenance window | Low | High | low |

## Criticality calibration
- Critical:
- Non-admin dari internet bisa menonaktifkan semua rule plugin secara konsisten tanpa prasyarat khusus.
- Pemain bisa melakukan bypass rule secara massal dan otomatis hingga berdampak luas ke ekonomi/PvP seluruh server.
- High:
- Bypass konsisten terhadap aturan enchant inti (Protection > II / Fire Aspect aktif) pada server publik.
- Perubahan kebijakan global yang mempengaruhi semua player dan sulit dipulihkan cepat.
- Medium:
- Abuse yang butuh kondisi tambahan (mis. akses GUI title collision atau akun admin compromise) tetapi berdampak nyata.
- Ketiadaan audit yang memperlambat respons insiden dan memperpanjang dampak.
- Low:
- Isu yang memerlukan akses host-level atau privilege tinggi non-default.
- Gangguan performa sementara dari spam admin yang bisa dihentikan cepat.

## Focus paths for security review
| Path | Why it matters | Related Threat IDs |
|---|---|---|
| `src/main/java/com/arcstone/core/listener/EnchantRuleListener.java` | Titik enforcement utama kebijakan enchant; coverage event menentukan ada/tidaknya bypass | TM-001 |
| `src/main/java/com/arcstone/core/listener/AdminGuiListener.java` | Tidak ada check permission dan GUI diidentifikasi via title string | TM-002, TM-004 |
| `src/main/java/com/arcstone/core/gui/AdminToggleGui.java` | Menentukan representasi GUI dan mekanisme slot toggle | TM-002 |
| `src/main/java/com/arcstone/core/command/ArcstoneAdminCommand.java` | Boundary command admin, parsing input, dan aksi reload/toggle | TM-003, TM-004 |
| `src/main/java/com/arcstone/core/ArcstoneCorePlugin.java` | Menulis config sinkron dan reload state global | TM-003, TM-005 |
| `src/main/java/com/arcstone/core/config/RuleSettings.java` | Validasi nilai config dan clamp policy | TM-005 |
| `src/main/resources/plugin.yml` | Definisi permission default op dan command exposure | TM-002, TM-003 |
| `src/main/resources/config.yml` | Source of truth toggle kebijakan yang bisa disalahgunakan jika integrity lemah | TM-005 |
