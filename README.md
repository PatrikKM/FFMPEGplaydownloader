# FFMPEGplaydownloader (v1.9.0)

Samostatná univerzální Android aplikace (APK) v **Kotlinu** a **Jetpack Compose** s vestavěným **`yt-dlp`**, **`FFmpeg`** (`youtubedl-android 0.18.1`) a přehrávačem **`Media3 ExoPlayer 1.5.1`**.

> Aktuální verze: **`1.9.0`** (`versionCode = 12`) • Balíček: `com.ffmpegplaydownloader.app` • Android **7.0+ (API 24–35)**

---

## Obsah
- [Podporované architektury a požadavky](#podporované-architektury-a-požadavky)
- [Hlavní funkce](#hlavní-funkce)
  - [1. Vyhledávání (YouTube + YouTube Music, NLP & Hlasový vstup)](#1-vyhledávání-youtube--youtube-music-nlp--hlasový-vstup)
  - [2. Přehrávač Media3 ExoPlayer, Fullscreen, PiP & Pozadí](#2-přehrávač-media3-exoplayer-fullscreen-pip--pozadí)
  - [3. Zvukové efekty: 5pásmový Equalizér, Bass Boost & Loudness](#3-zvukové-efekty-5pásmový-equalizér-bass-boost--loudness)
  - [4. Rychlost přehrávání, opakování, Shuffle & Časovač vypnutí](#4-rychlost-přehrávání-opakování-shuffle--časovač-vypnutí)
  - [5. Stahování & FFmpeg konverze (Online i Offline v Knihovně)](#5-stahování--ffmpeg-konverze-online-i-offline-v-knihovně)
  - [6. Volitelný import `cookies.txt` (Netscape)](#6-volitelný-import-cookiestxt-netscape)
  - [7. Fronta, Oblíbené, Historie, Knihovna & Bezpečné ukončení aplikace](#7-fronta-oblíbené-historie-knihovna--bezpečné-ukončení-aplikace)
- [Architektura projektu](#architektura-projektu)
- [Oprávnění v AndroidManifest.xml](#oprávnění-v-androidmanifestxml)
- [Sestavení, podepsání (`apksigner`) a instalace přes ADB](#sestavení-podepsání-apksigner-a-instalace-přes-adb)
- [Podpora projektu](#podpora-projektu)

---

## Podporované architektury a požadavky

Univerzální APK obsahuje nativní knihovny pro všechny hlavní Android ABI (`useLegacyPackaging = true`, `android:extractNativeLibs="true"`):
- `arm64-v8a`
- `armeabi-v7a`
- `x86_64`
- `x86`

Minimální verze systému je **Android 7.0 (`minSdk = 24`)**, cílová a kompilační verze **Android 15 (`compileSdk = 35`, `targetSdk = 35`)**.

---

## Hlavní funkce

### 1. Vyhledávání (YouTube + YouTube Music, NLP & Hlasový vstup)
- **Souběžné vyhledávání na YouTube i YouTube Music** (`YtDlpRepository`, `YouTubeMusicClient`):
  - **YouTube** přes vestavěný `yt-dlp` a **YouTube Music** přímo přes `WEB_REMIX` InnerTube API (`music.youtube.com/youtubei/v1/search`), včetně podpory přímých `youtube.com`, `youtu.be` a `music.youtube.com` URL.
  - **Příjem sdílených odkazů**: přes systémové menu *Sdílet* (`Intent.ACTION_SEND`, `text/plain` v `MainActivity`) lze odkaz z jiné aplikace otevřít přímo ve vyhledávání.
  - **Výběr zdroje (`SearchSourceFilter`)**: `✨ Vše (YT + YT Music)`, `▶ YouTube`, `🎧 YouTube Music`.
- **Inteligentní vyhledávání v přirozeném jazyce (`NaturalLanguageSearchEngine`)**:
  - Lokální (on-device) analýza konverzačních dotazů v **češtině i angličtině** — odstraňuje výplňové fráze, detekuje hudební vs. video záměr, nálady a situace (soustředění, spaní, trénink/fitko, do auta, akusticky, živě, instrumentální, 80./90. léta, české titulky), přidává vhodné štítky záměru a sestavuje optimalizované dotazy pro YouTube i YT Music.
  - Karta **Inteligentní analýza dotazu** zobrazuje interpretaci dotazu a umožňuje jedním klepnutím vyhledat dotaz doslovně (**Hledat doslova**) nebo přepnout čip **Chytré: ZAP / VYP**.
- **🎙️ Hlasové vyhledávání v češtině (`VoiceSearchController`)**:
  - Tlačítko mikrofonu přímo vedle vyhledávacího pole: při uděleném oprávnění `RECORD_AUDIO` spouští inline rozpoznávání `SpeechRecognizer` (`cs-CZ`) s živým přepisem v dialogu `VoiceSearchDialog`, animovaným indikátorem hlasitosti (`voiceRmsNormalized`) a klikatelnými ukázkami příkazů (*„Pusť rovnou klidný jazz“*, *„Najdi písničky od Kabát na YT Music“*, *„Dokument o vesmíru s českými titulky“*, *„Energický mix do fitka“*).
  - **Systémový fallback**: pokud přímé rozpoznávání není dostupné nebo uživatel zvolí tlačítko **Systémový mikrofon**, bezpečně se otevře systémový dialog `RecognizerIntent.ACTION_RECOGNIZE_SPEECH`.
  - **Hlasové příkazy pro okamžité přehrání**: fráze typu *„Pusť rovnou…“* nebo *„Přehraj hned…“* po dokončení vyhledávání automaticky spustí první nalezený výsledek (`autoPlayFirstResult`). Během diktování aplikace přehrávání dočasně pozastaví (`wasPlayingBeforeVoice`) a při zrušení bez výsledku jej opět obnoví.
- **Rozlišení platforem (`PlatformBadge`, `ResultPlatformFilter`)**:
  - Barevné štítky platforem (`🎧 YT Music`, `▶ YouTube`, `🌐 Web`, `📁 Lokální`) na kartách výsledků, v přehrávači i v seznamech + rychlé filtrační čipy nad výsledky s počty položek (`Vše`, `🎧 YT Music`, `▶ YouTube`, `🌐 Web`).
- **Aktualizace `yt-dlp`**: automatická kontrola při spuštění aplikace i ruční aktualizace tlačítkem **🔄 Aktualizovat** v hlavičce (`YoutubeDL.UpdateChannel._STABLE`).

### 2. Přehrávač Media3 ExoPlayer, Fullscreen, PiP & Pozadí
- **Tři režimy streamování (`StreamMode`) & chytrá automatická oprava formátu (v1.8.0)** (`YtDlpRepository`, `MediaPlayerController`):
  - `⚡ Rychlé video (MP4)` — progresivní nebo kompatibilní `avc1` (H.264) + `mp4a` (AAC) MP4 stream s okamžitým startem a ověřenou zvukovou stopou; podle hardwarových dekodérů zařízení (`MediaCodecList`) upřednostňuje spolehlivě podporované kodeky před nekompatibilními variantami.
  - `🎞️ HQ Mux (1080p+ video+zvuk)` — oddělený obrazový a zvukový DASH stream sloučený v reálném čase přes `MergingMediaSource` (striktě bez míchání `.m3u8`/`.mpd` do `MergingMediaSource`).
  - `🎵 Pouze zvuk (Audio stream)` — úsporný poslech bez videa se zobrazením náhledu a štítku platformy.
  - **Automatické samoopravení při chybě (`PlaybackAttempt`)**: pokud některý kandidát selže (např. chybějící zvuk, nekompatibilní kodek nebo vadné titulky), přehrávač přes `mainHandler.post` bezpečně přepne na další kompatibilní formát (případně bez titulků) a po vyčerpání kandidátů jednorázově obnoví čerstvou adresu streamu bez zobrazení surové interní chyby.
- **📺 Sdílení, Broadcast, Chromecast & Zrcadlení (v1.8.0)** (`ShareCastHelper`, `ShareAndCastDialog`):
  - Tlačítko **Sdílet** / **Sdílet / Cast** je dostupné přímo u karet výsledků vyhledávání, ve Frontě, Oblíbených, Historii, Knihovně i v ovládání přehrávače (portrét i Fullscreen HUD).
  - **Chromecast, TV & Zrcadlení**: rychlé otevření systémového nastavení Cast / Wireless Display / Zrcadlení obrazovky a odeslání přímého video či audio streamu (i lokálního souboru přes `FileProvider`) do externích Cast/DLNA přehrávačů (VLC, Web Video Caster, BubbleUPnP, Kodi aj.).
  - **Sdílet & Broadcast**: systémový Broadcast do aplikací, kopírování odkazu nebo přímé URL streamu do schránky i otevření v prohlížeči či původní aplikaci.
- **Časová osa a rychlé skoky**: interaktivní posuvník a tlačítka `⏮ 0:00`, `-30s`, `-10s`, Play/Pause, `+10s`, `+30s`.
- **České titulky**: automatické vyhledání českých stop (`cs` / `ces` / `cze`, oficiálních i automaticky generovaných ve formátech VTT/SRT/TTML) s možností zapnutí/vypnutí přímo v přehrávači.
- **Přehrávání na pozadí i při vypnuté obrazovce (`PlaybackService : MediaSessionService`)**:
  - Sdílený engine `PlayerEngine` zajišťuje plynulý chod jako foreground služba (`FOREGROUND_SERVICE_MEDIA_PLAYBACK`, `WAKE_MODE_NETWORK`) s ovládáním na zamykací obrazovce a v systémové notifikaci.
- **Fullscreen v režimu na šířku (`FullscreenPlayerOverlay`)**:
  - Automatické přepnutí do `SCREEN_ORIENTATION_SENSOR_LANDSCAPE`, skrytí systémových lišt, přepínání poměru obrazu (`Přizpůsobit` / `Vyplnit` — `RESIZE_MODE_FIT` / `RESIZE_MODE_ZOOM`), dedikované audio pódium (včetně lokální hudby bez náhledu) a plovoucí ovládací HUD.
- **Obraz v obraze — Picture-in-Picture (`PipHelper`)**:
  - Podpora na Androidu 8.0+ (`supportsPictureInPicture="true"`), ručně tlačítkem PiP i automaticky při opuštění aplikace během přehrávání (`onUserLeaveHint()`), s poměrem stran `16:9` pro video a `1:1` pro audio.
- **Automatické pokračování (`ResumePositionStore`)**:
  - Průběžné ukládání rozposlouchané pozice pro online i lokální média do `filesDir/resume_positions.json` (až 200 položek; ukládá se od 5. sekundy a při dosažení 94 % délky se záznam automaticky vyčistí).

### 3. Zvukové efekty: 5pásmový Equalizér, Bass Boost & Loudness
- Hardwarové audio efekty připojené přímo k `audioSessionId` přehrávače (`Equalizer`, `BassBoost`, `LoudnessEnhancer`) v dialogu `EqualizerDialog`:
  - **5 frekvenčních pásem**: `60 Hz`, `230 Hz`, `910 Hz`, `3.6 kHz`, `14 kHz` (vč. živého náhledu frekvenční křivky).
  - **Předvolby (`EqualizerPreset`)**: `Plochý`, `🎸 Bass Boost`, `🤘 Rock`, `🎤 Pop`, `🎷 Jazz`, `🎻 Klasika`, `🎧 Elektronika`, `🎙️ Vokály`, `🎚️ Vlastní`.
  - **Bass Boost** (posuvník `0–1000`) a **Normalizace hlasitosti (`LoudnessEnhancer`, `+650 mB`)**.
  - Trvalé uložení nastavení v `filesDir/equalizer.json` (`PersistenceRepository`).

### 4. Rychlost přehrávání, opakování, Shuffle & Časovač vypnutí
- Ovládání v modálním okně `SleepTimerAndSpeedDialog` (`PlaybackExtrasManager`):
  - **Rychlost přehrávání**: `0.5x`, `0.75x`, `1.0x`, `1.25x`, `1.5x`, `2.0x`.
  - **Opakování (`RepeatModeOption`)**: `Vypnuto`, `Opakovat 1` (nativní plynulá smyčka v ExoPlayeru), `Opakovat vše` (cyklování fronty).
  - **Náhodné přehrávání (`Shuffle`)**: náhodný výběr následující položky z fronty.
  - **Časovač vypnutí (`SleepTimerPreset`)**: `15 min`, `30 min`, `45 min`, `60 min` nebo `Po skladbě` s živým odpočtem `MM:SS` / `H:MM:SS`.

### 5. Stahování & FFmpeg konverze (Online i Offline v Knihovně)
- **Online stahování přes `yt-dlp` + `FFmpeg`** (`DownloadDialog`, `YtDlpRepository`):
  - **Audio formáty**: `MP3 — 320 kbps` (vč. obalu & metadat), `MP3 — 192 kbps` (vč. obalu & metadat), `FLAC`, `M4A (AAC)` (vč. obalu & metadat), `WAV`, `OPUS`.
  - **Video formáty**: `MP4 — 4K / 2K (best)`, `MP4 — 1080p`, `MP4 — 720p`, `MP4 — 480p`, `MKV — bezztrátové sloučení stop`.
  - **Doplňkové volby**: časový výřez **Od–Do** (`--download-sections` + `--force-keyframes-at-cuts`), vložení českých titulků (`--embed-subs`) a normalizace hlasitosti (`loudnorm=I=-16:TP=-1.5:LRA=11`).
  - **Cílová složka**: `Downloads/FFMPEGplaydownloader` (případně fallback do `Android/data/com.ffmpegplaydownloader.app/files/Download/FFMPEGplaydownloader`), automatická registrace do `MediaStore` přes `MediaScannerConnection`.
- **⚙️ Offline lokální FFmpeg nástroje v Knihovně (`LocalFfmpegProcessor`, `LocalFfmpegDialog`)**:
  - Zpracovávají již stažené soubory přímo v zařízení pomocí nativní binárky `libffmpeg.so` bez připojení k internetu, s živým ukazatelem průběhu a rychlosti:
    1. `🎵 Extrahovat MP3 (320 kbps)` (`_320k.mp3`, `libmp3lame`, ID3v2.3)
    2. `🎵 Extrahovat M4A (AAC)` (`_audio.m4a`, `aac 256k`, `+faststart`)
    3. `✂️ Oříznout Od–Do` (`_trim.<ext>`, `-c copy`, formát času `SS`, `MM:SS` nebo `HH:MM:SS`)
    4. `🔊 Normalizovat hlasitost (Loudnorm)` (`_loudnorm.<ext>`, `loudnorm=I=-16:TP=-1.5:LRA=11`)
    5. `📦 Zmenšit video na 720p (MP4)` (`_720p.mp4`, `libx264 -preset veryfast -crf 24 + aac 128k`, pro video soubory)

### 6. Volitelný import `cookies.txt` (Netscape)
- V menu hlavičky **⋮ → Cookies** se otevře `CookiesSettingsDialog` (`CookiesRepository`):
  - Umožňuje vybrat textový soubor `cookies.txt` ve formátu Netscape (7 sloupců oddělených tabulátorem, včetně `#HttpOnly_`, limit 5 MB) z prohlížeče s ověřeným věkem.
  - Validovaný soubor se ukládá **výhradně lokálně** v soukromém úložišti aplikace (`filesDir/user_cookies.txt` a `filesDir/cookies_config.json`) a používá se výhradně jako `--cookies` pro požadavky `yt-dlp` (přehrávání, stahování a přímé URL). Oba soubory jsou výslovně vyloučeny ze systémových záloh i přenosu zařízení (`res/xml/backup_rules.xml`, `res/xml/data_extraction_rules.xml`).
  - Cookies lze kdykoli jedním přepínačem **pozastavit/aktivovat** nebo trvale **odstranit** (včetně automatického vyčištění mezipaměti streamů `ytDlpRepo.clearStreamCache()`).

### 7. Fronta, Oblíbené, Historie, Lokální knihovna, Motiv & Bezpečné ukončení aplikace
- **6 spodních záložek (`MainTab`)**:
  - `Hledat` • `Fronta` (`queue.json`) • `Oblíbené` (`favorites.json`) • `Historie` (`history.json`, posledních 100 položek) • `Stahování` (živý průběh, ETA, zrušení) • `Knihovna` (deduplikovaný počet položek napříč úložištěm, staženými soubory a SAF složkami).
- **📁 Lokální knihovna, složky a playlisty (novinka v1.9.0)** (`LocalMediaRepository`, `LocalLibraryComponents`):
  - **4 sekce (`LibrarySection`)**: `Soubory` (automatický sken zařízení přes `MediaStore` s filtrováním Hudba/Video i textovým vyhledáváním), `Složky` (složky ze zařízení i trvale přidané SAF složky přes `OpenDocumentTree`), `Playlisty` (vlastní playlisty v `local_playlists.json` — vytvoření, přejmenování, mazání, přidávání souborů) a `Stažené` (`Downloads/FFMPEGplaydownloader` + offline FFmpeg nástroje).
  - **Import playlistů `.m3u` / `.m3u8` / `.pls`**: podpora BOM, `#EXTINF`, komentářů, `file://` URI, URL-enkódovaných cest (`%20`), relativních cest s rozlišením duplicitních názvů podle nadřazené složky i automatického doskenování zařízení při studeném startu.
  - **Externí otevírání**: registrace `ACTION_VIEW`, `ACTION_SEND` a `ACTION_SEND_MULTIPLE` pro `audio/*`, `video/*` a playlisty přímo ze správce souborů.
- **🌓 Systémový světlý a tmavý motiv (novinka v1.9.0)** (`Theme.kt`, `values-night/themes.xml`):
  - Aplikace automaticky respektuje systémové nastavení světlého a tmavého režimu (`isSystemInDarkTheme()`), včetně barev stavové a navigační lišty a všech dialogů.
- **Přehlednější hlavička & potvrzovací dialogy** (`TopStudioHeader`, `MainScreen`):
  - Nástroje jsou přehledně sbalené pod menu **⋮** (`Aktualizovat yt-dlp`, `Cookies`, `Vymazat historii`, `Nápověda / README`, `Buy Me a Coffee`), vedle něj je výrazné tlačítko **Ukončit**.
  - Vyhledávací pole má viditelné tlačítko vymazání a nevratné akce (**Vymazat historii**, **Vymazat oblíbené**, **Smazat playlist**, **Smazat soubor**) jsou chráněny potvrzovacím dialogem.
- **📖 README / Nápověda přímo v aplikaci (`ReadmeDialog` v menu `⋮`)**:
  - Vestavěný prohlížeč dokumentace načítá aktuální `README.md` přibalený přímo v APK (`assets/README.md`, synchronizováno při sestavení úlohou `syncReadmeToAssets`).
  - Podporuje živé vyhledávání (`"Hledat v README..."`), formátované vykreslení Markdownu (nadpisy, seznamy, citace, tabulky, oddělovače, vodorovně posuvné bloky kódu) i tlačítko **Kopírovat** pro zkopírování celého obsahu do schránky.
- **☕ Buy Me a Coffee (v menu `⋮`)**:
  - Bezpečně otevře stránku podpory [`https://buymeacoffee.com/patrikmohler`](https://buymeacoffee.com/patrikmohler) v externím prohlížeči (`Intent.ACTION_VIEW` s ošetřením `ActivityNotFoundException` a záložním stavovým bannerem).
- **⏻ Elegantní ukončení aplikace (`Ukončit` v `TopStudioHeader`)**:
  - Tlačítko **Ukončit** (`Icons.Default.PowerSettingsNew`) v pravém horním rohu hlavičky zobrazí potvrzovací dialog (`"Ukončit aplikaci?"`), který upozorní i na případné běžící úlohy stahování nebo lokálního FFmpeg zpracování.
  - Po potvrzení (`MainViewModel.confirmExitApp()`):
    1. Uloží aktuální pozici přehrávání do `ResumePositionStore`.
    2. Zruší časovač vypnutí, hlasové vyhledávání (`VoiceSearchController`), vyhledávací/načítací korutiny, aktivní stahování `yt-dlp` (`ytDlpRepo.cancelDownload(...)`) a lokální FFmpeg procesy (`localFfmpegProcessor.cancelAll()`).
    3. Korektně vypne přehrávač a foreground službu `PlaybackService` přes `MediaPlayerController.shutdownAll()` → `PlayerEngine.shutdown(context)` (včetně uvolnění `ExoPlayer` a `stopService(...)`).
    4. Čistě zavře okno i úlohu v přehledu posledních aplikací (`activity?.finishAndRemoveTask()`).
  - **Zachování přehrávání na pozadí**: běžný odchod tlačítkem Domů nebo Zpět službu `PlaybackService` neukončuje (`onCleared()` volá pouze `playerController.release()`, nikoli `shutdownAll()`), takže přehrávání na pozadí i při vypnuté obrazovce funguje beze změny; navíc při odchodu během přehrávání se automaticky aktivuje PiP (pokud není otevřen dialog ukončení). Při odstranění karty ze seznamu nedávných aplikací v pozastaveném stavu `PlaybackService.onTaskRemoved()` notifikaci čistě odstraní (`stopForeground(STOP_FOREGROUND_REMOVE)`).

---

## Architektura projektu

```text
app/src/main/java/com/ffmpegplaydownloader/app/
├── FFmpegPlayDownloaderApp.kt          # Inicializace YoutubeDL a FFmpeg při startu aplikace
├── MainActivity.kt                     # Runtime oprávnění, Share/View intent, PiP callbacky, motiv lišt
├── data/
│   ├── CookiesRepository.kt            # Validace, lokální uložení a správa Netscape cookies.txt
│   ├── LocalFfmpegProcessor.kt         # Offline spouštění libffmpeg.so + parser průběhu
│   ├── LocalMediaRepository.kt         # MediaStore sken, SAF složky, M3U/PLS parser a přirozené řazení
│   ├── NaturalLanguageSearchEngine.kt  # CZ/EN NLP analýza dotazů, hlasové příkazy, řazení výsledků
│   ├── PersistenceRepository.kt        # JSON perzistence fronty, oblíbených, historie, playlistů, SAF URI a equalizéru
│   ├── ShareCastHelper.kt              # Broadcast sdílení, Chromecast / externí přehrávač a systémové zrcadlení
│   ├── YouTubeMusicClient.kt           # InnerTube WEB_REMIX API klient pro YouTube Music
│   └── YtDlpRepository.kt              # Vyhledávání, detekce dekodérů, stream cache, titulky, stahování a Knihovna
├── model/
│   └── MediaModels.kt                  # Datové modely a enumy (MediaPlatform, StreamMode, LocalPlaylist...)
├── player/
│   ├── MediaPlayerController.kt        # ExoPlayer ovládání, MergingMediaSource, auto-recovery, Equalizér/BassBoost/Loudness, shutdownAll()
│   ├── PipHelper.kt                    # Picture-in-Picture (API 26+) s poměrem 16:9 / 1:1
│   ├── PlaybackExtrasManager.kt        # Předvolby rychlosti, opakování a časovače vypnutí
│   ├── PlaybackService.kt              # MediaSessionService + PlayerEngine singleton pro chod na pozadí
│   └── ResumePositionStore.kt          # Perzistence pozic přehrávání (resume_positions.json)
├── ui/
│   ├── components/
│   │   ├── CookiesSettingsDialog.kt    # Dialog pro import a správu cookies.txt
│   │   ├── DownloadDialog.kt           # Dialog pro online stahování a FFmpeg parametry
│   │   ├── EqualizerDialog.kt          # 5pásmový Equalizér, Bass Boost a normalizace
│   │   ├── FullscreenPlayerOverlay.kt  # Krajinný fullscreen přehrávač (včetně lokálního audio pódia) s HUD
│   │   ├── LocalFfmpegDialog.kt        # Dialog pro lokální offline FFmpeg úlohy
│   │   ├── LocalLibraryComponents.kt   # UI komponenty pro Soubory, Složky, Playlisty a filtry Knihovny
│   │   ├── MainScreen.kt               # Hlavní obrazovka, TopStudioHeader, hlasový dialog, potvrzovací dialogy, záložky
│   │   ├── PlatformBadge.kt            # Štítky platforem (YT Music / YouTube / Web / Lokální)
│   │   ├── PlayerSection.kt            # Karta přehrávače, posuvník, titulky, režimy streamu
│   │   ├── ReadmeDialog.kt             # Vestavěný prohlížeč README.md / nápovědy z APK assets
│   │   ├── ShareAndCastDialog.kt       # Modální menu pro Sdílení, Broadcast, Chromecast a Zrcadlení obrazovky
│   │   └── SleepTimerAndSpeedDialog.kt # Dialog rychlosti, opakování, shuffle a časovače
│   └── theme/Theme.kt                  # Světlé a tmavé barevné schéma aplikace (AppColors)
├── viewmodel/
│   └── MainViewModel.kt                # Stav aplikace (MainUiState), koordinace všech modulů a confirmExitApp()
└── voice/
    └── VoiceSearchController.kt        # Správa SpeechRecognizer (cs-CZ) a RecognizerIntent fallbacku

app/src/main/res/xml/
├── backup_rules.xml                    # Vyloučení cookies ze záloh Android < 12
├── data_extraction_rules.xml           # Vyloučení cookies z cloud backup i device transfer (Android 12+)
└── file_paths.xml                      # FileProvider cesty pro sdílení/Cast lokálních souborů

app/src/test/java/com/ffmpegplaydownloader/app/
├── data/
│   ├── CookiesRepositoryParserTest.kt  # JVM testy Netscape cookies parseru
│   ├── LocalFfmpegProcessorTimestampTest.kt # JVM testy parseru časů Od–Do
│   ├── LocalMediaRepositoryParserTest.kt    # JVM testy M3U/PLS parserů a přirozeného řazení
│   └── NaturalLanguageSearchEngineTest.kt   # JVM testy NLP analýzy a slučování výsledků
└── model/
    └── MediaModelsAndExtrasTest.kt     # JVM testy isLocalAudio(), toMediaItem() a formátování
```

---

## Oprávnění v AndroidManifest.xml

| Oprávnění | Účel |
|---|---|
| `INTERNET`, `ACCESS_NETWORK_STATE` | Vyhledávání, streamování, stahování a aktualizace `yt-dlp` |
| `POST_NOTIFICATIONS` | Ovládací notifikace přehrávače na pozadí (Android 13+) |
| `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK` | Služba `PlaybackService` pro přehrávání na pozadí a při vypnuté obrazovce |
| `WAKE_LOCK` | Udržení síťového a audio přehrávání při vypnutém displeji |
| `RECORD_AUDIO` | Přímé hlasové vyhledávání v češtině (`SpeechRecognizer`) |
| `READ_MEDIA_VIDEO`, `READ_MEDIA_AUDIO` | Skenování a přehrávání hudby, videí a stažených souborů v Knihovně na Androidu 13+ |
| `WRITE_EXTERNAL_STORAGE` (≤ API 29), `READ_EXTERNAL_STORAGE` (≤ API 32) | Zápis a čtení médií a složky `Downloads/FFMPEGplaydownloader` na starších verzích Androidu |

---

## Sestavení, podepsání (`apksigner`) a instalace přes ADB

### Požadavky prostředí (Windows / PowerShell)
- **JDK 17** (např. Android Studio JBR nebo Temurin 17 — projekt používá `JavaVersion.VERSION_17`)
- **Android SDK** (`compileSdk = 35`, `build-tools`, `platform-tools`)

### 1. Sestavení Debug APK
```powershell
$env:JAVA_HOME = "$env:USERPROFILE\.jdks\jbr-17.0.14"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
.\gradlew.bat assembleDebug
```
Výstupní Debug APK: `app/build/outputs/apk/debug/app-debug.apk`

### 2. Sestavení podepsaného Release APK
Konfigurace podepisování v `app/build.gradle.kts` načítá údaje ze souboru `keystore.properties` v kořeni repozitáře:
```properties
storeFile=keystore/ffmpegplaydownloader-release.jks
storePassword=VAS_HESLO_KEYSTORE
keyAlias=ffmpegplaydownloader
keyPassword=VAS_HESLO_KLICE
```
Sestavení Release APK:
```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
.\gradlew.bat assembleRelease
```
Výstupní Release APK: `app/build/outputs/apk/release/app-release.apk`

### 3. Ověření nebo ruční podepsání přes `apksigner`
Ověření podpisu výsledného APK (včetně v2/v3 schématu):
```powershell
& "$env:ANDROID_HOME\build-tools\35.0.0\apksigner.bat" verify --verbose --print-certs app\build\outputs\apk\release\app-release.apk
```
Pokud sestavujete nepodepsaný APK (`app-release-unsigned.apk`), lze jej po zarovnání pomocí `zipalign` podepsat příkazem:
```powershell
& "$env:ANDROID_HOME\build-tools\35.0.0\zipalign.exe" -p -f 4 app-release-unsigned.apk app-release-aligned.apk
& "$env:ANDROID_HOME\build-tools\35.0.0\apksigner.bat" sign `
  --ks keystore\ffmpegplaydownloader-release.jks `
  --ks-key-alias ffmpegplaydownloader `
  --out app-release-signed.apk `
  app-release-aligned.apk
```

### 4. Instalace do zařízení přes ADB
```powershell
adb devices
adb install -r app\build\outputs\apk\release\app-release.apk
```
*(Pro Debug variantu nahraďte cestu za `app\build\outputs\apk\debug\app-debug.apk`.)*

### 5. Spuštění JVM unit testů
```powershell
.\gradlew.bat testDebugUnitTest
```
*(Na Linuxu/macOS použijte `./gradlew testDebugUnitTest`.)*

### 6. Automatické sestavení APK přes GitHub Actions
Soubor `.github/workflows/android-ci.yml` zajišťuje automatické testy a sestavení APK bez nutnosti lokálního Android SDK:
- Každý **push** do `main` a každý **Pull Request** spustí `testDebugUnitTest` + `assembleDebug` a nahraje stažitelný artefakt **`FFMPEGplaydownloader-debug-apk`** (uchován 30 dní).
- Vytvoření a pushnutí tagu ve formátu `v*` (např. `v1.9.0`) nebo ruční spuštění workflow (**Actions → Android CI & APK Build → Run workflow** s volbou `publish_release = true`) navíc publikuje **GitHub Release** s přímým odkazem na `.apk` ke stažení rovnou do telefonu.
- Volitelné repozitářové secrets `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` a `KEY_PASSWORD` zapnou automatické sestavení podepsaného Release APK (`FFMPEGplaydownloader-release-apk`).

---

## Podpora projektu

Pokud vám **FFMPEGplaydownloader** pomáhá a chcete podpořit další vývoj:
- ☕ **Buy Me a Coffee**: [`https://buymeacoffee.com/patrikmohler`](https://buymeacoffee.com/patrikmohler) (dostupné také přímo přes tlačítko **☕ Buy Me a Coffee** v horní liště aplikace).
