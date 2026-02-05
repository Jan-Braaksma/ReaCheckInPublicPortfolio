# Rea Check-In

[![en](https://img.shields.io/badge/lang-English-blue.svg)](README.md)

## Inhoudsopgave

- [Wat is deze app?](#wat-is-deze-app)
- [Functies](#functies)
- [Technologie Stack](#technologie-stack)
- [Probleemoplossing](#probleemoplossing)
- [Architectuur](#architectuur)
- [API Documentatie](#api-documentatie)
- [Backend URL Configuratie](#backend-url-configuratie)
- [Build Varianten](#build-varianten)
- [Onderhoud](#onderhoud)
- [De APK Bouwen](#de-apk-bouwen)

## Wat is deze app?

Rea Check-In is een aanwezigheidsregistratie-app voor Rea College. Studenten kunnen in- en uitchecken op verschillende campuslocaties via tablets die in elke ruimte staan. Wanneer een student in- of uitcheckt, verschijnt de wijziging direct op alle apparaten — zonder te hoeven vernieuwen. De app is ontworpen om continu te draaien op tablets in een kiosk-opstelling, waarbij het scherm altijd aan blijft en klaar is voor gebruik.

![App Screenshot](screenshots/app-preview.png)

## Functies

- **Real-time synchronisatie** — Check-ins worden direct gesynchroniseerd via WebSocket
- **Locatie- en ruimtefiltering** — Bekijk studenten per specifieke locatie of ruimte
- **Deep link ondersteuning** — Open de app direct naar een specifieke locatie via URL
- **Kiosk-modus gereed** — Scherm blijft aan, ontworpen voor dedicated tabletgebruik
- **Offline-bestendig** — Automatische herverbinding met exponentiële backoff

## Technologie Stack

| Technologie                  | Doel                                              |
|------------------------------|---------------------------------------------------|
| **Kotlin**                   | Primaire programmeertaal                          |
| **Jetpack Compose**          | Moderne declaratieve UI                           |
| **Material 3**               | Design systeem                                    |
| **Retrofit + OkHttp**        | REST API communicatie                             |
| **WebSocket**                | Real-time updates                                 |
| **Kotlin Coroutines & Flow** | Asynchrone programmering                          |
| **Clean Architecture**       | Projectstructuur (presentation/domain/data lagen) |

## Probleemoplossing

### WebSocket verbindingsproblemen
- Druk op de retry-knop in de app
- Controleer of de WebSocket server draait
- Herstart het apparaat

### Deep links werken niet
> **Let op:** Deep links werken niet met Chrome "Toevoegen aan startscherm" snelkoppelingen vanwege Google beveiligingsmaatregelen
- Controleer het juiste URL-formaat: `https://example.com/checkin?location={id}&room={name}`
- Controleer of App Links geverifieerd zijn in de apparaatinstellingen
- Controleer of `manifestPlaceholders["deepLinkHost"]` overeenkomt met je domein
- Bij aanhoudende problemen, gebruik Android Studio's App Links Assistant (Tools → App Links Assistant) voor debugging

### APK installeert niet
- Voor Intune-ingeschreven tablets: APK zou automatisch gedownload moeten worden via Intune
- Updates moeten handmatig geïnstalleerd worden via de Play Store — tablets zijn altijd op de voorgrond en voldoen niet aan de vereisten voor auto-updates
- Apparaat moet Android 14+ draaien (minimaal SDK 34)
- Schakel "Installeren van onbekende bronnen" in bij handmatige sideloading
- Verwijder eventuele bestaande versies met een andere handtekening

### Gradle sync problemen
- File > Invalidate Caches and Restart
- Controleer of Android SDK 35 geïnstalleerd is
- Controleer de internetverbinding voor het downloaden van dependencies

### Nog steeds problemen?
Als bovenstaande stappen niet hielpen, probeer het volgende:
1. Heb je geprobeerd het uit en weer aan te zetten?
2. Is de backend server bijgewerkt? Dit kan API endpoints of WebSocket verbindingen breken
3. Is het apparaat verbonden met internet?
4. Gebruik je de juiste build variant (debug vs release)?

## Architectuur

Het project volgt **Clean Architecture** met drie hoofdlagen:

```
app/src/main/java/net/reacollege/reacheckin/
├── presentation/    # UI laag
│   ├── components/  # Herbruikbare Compose componenten
│   ├── list/        # Gebruikerslijst scherm + ViewModel
│   ├── select/      # Ruimteselectie scherm + ViewModel
│   └── splash/      # Splash/deep link afhandeling
├── domain/          # Business logic laag
│   ├── model/       # Datamodellen (User, Location)
│   ├── repository/  # Repository interfaces
│   └── usecase/     # Business logic use cases
├── data/            # Data laag
│   ├── api/         # Retrofit API definities
│   ├── local/       # Lokale preferences
│   ├── repository/  # Repository implementaties
│   └── websocket/   # WebSocket manager
├── ui/theme/        # Compose theming
└── utils/           # Utility classes
```

## API Documentatie

De app communiceert met een backend server via REST API en WebSocket.

### REST Endpoints

| Methode | Endpoint                                 | Beschrijving                                        |
|---------|------------------------------------------|-----------------------------------------------------|
| `GET`   | `rooms.php`                              | Retourneert lijst van alle locaties en ruimtes      |
| `GET`   | `students.php?location={id}&room={name}` | Retourneert gefilterde lijst van gebruikers         |
| `GET`   | `student.php?id={userId}`                | Retourneert een enkele gebruiker op ID              |
| `POST`  | `update-check.php`                       | Werkt check-in status van gebruiker bij (JSON body) |

### WebSocket

- **URL**: `wss://example.com:443/` (productie) of `ws://dev.example.com:80/` (debug)
- **Berichttypen**:
  - `checkbox-changed` — Check-in status van gebruiker gewijzigd
  - `checkout-all` — Alle gebruikers uitgecheckt
  - `ping` / `pong` — Keepalive mechanisme

## Backend URL Configuratie

Als de backend server wijzigt, pas de URLs aan in [`app/build.gradle.kts`](app/build.gradle.kts):

```kotlin
buildTypes {
    debug {
        buildConfigField("String", "API_BASE_URL", "\"https://dev.example.com/\"")
        buildConfigField("String", "WS_BASE_URL", "\"ws://dev.example.com:80/\"")
        manifestPlaceholders["deepLinkHost"] = "dev.example.com"
    }
    release {
        buildConfigField("String", "API_BASE_URL", "\"https://example.com/\"")
        buildConfigField("String", "WS_BASE_URL", "\"wss://example.com:443/\"")
        manifestPlaceholders["deepLinkHost"] = "example.com"
    }
}
```

Deze waarden worden benaderd via `BuildConfig` in:
- [`InitializeRetrofit.kt`](app/src/main/java/net/reacollege/reacheckin/data/api/InitializeRetrofit.kt) — REST API base URL
- [`WebSocketManager.kt`](app/src/main/java/net/reacollege/reacheckin/data/websocket/WebSocketManager.kt) — WebSocket URL

Als REST endpoint paden wijzigen (bijv. `rooms.php` hernoemd), pas deze aan in:
- [`CheckinApi.kt`](app/src/main/java/net/reacollege/reacheckin/data/api/CheckinApi.kt) — Retrofit interface definities

## Build Varianten

| Variant     | API Server           | WebSocket Server           | Deep Link Host       |
|-------------|----------------------|----------------------------|----------------------|
| **debug**   | `dev.example.com` | `ws://dev.example.com:80/` | `dev.example.com` |
| **release** | `example.com`     | `wss://example.com:443/`   | `example.com`     |

> **Let op:** Er is nooit een reden om een debug APK te bouwen voor deployment. De debug variant is alleen bedoeld voor gebruik binnen Android Studio tijdens ontwikkeling. Het deployen van een debug build veroorzaakt problemen door een mismatch in het signing certificaat.

Release builds schakelen ook in:
- Code minificatie (ProGuard/R8)
- Resource shrinking
- Release signing

## Onderhoud

> **⚠️ Belangrijk:** Voordat je wijzigingen naar live pusht, **moet** je `versionCode` met 1 verhogen en `versionName` bijwerken in [`app/build.gradle.kts`](app/build.gradle.kts). Dit zorgt voor correcte app-updates op apparaten.

### Versie Beperkingen

Sommige dependencies zijn **vastgezet** en mogen niet worden bijgewerkt zonder te testen op de doelapparaten:

In [`gradle/libs.versions.toml`](gradle/libs.versions.toml):
```toml
coreKtx = "1.12.0"        # NIET UPDATEN — vereist SDK 36
activityCompose = "1.8.2" # NIET UPDATEN — vereist SDK 36
```

Deze zijn vergrendeld omdat nieuwere versies Android SDK 36 vereisen, maar de doeltablets draaien op SDK 35.

### Dependencies Bijwerken

1. **Compose BOM** — Update de `composeBom` versie voor gecoördineerde Compose updates
2. **Gradle wrapper** — Voer uit: `./gradlew wrapper --gradle-version=X.X`
3. **Android Gradle Plugin** — Update `agp` in `libs.versions.toml`
4. **Kotlin** — Update de `kotlin` versie (controleer Compose compatibiliteit)

### Dependency Audit

Controleer periodiek op beveiligingsproblemen:
```powershell
./gradlew dependencyUpdates
```


## De APK Bouwen

### Vereisten

1. **Installeer Android Studio**
   - Download van [developer.android.com/studio](https://developer.android.com/studio)
   - Voer het installatieprogramma uit en volg de setup wizard
   - Installeer de aanbevolen SDK componenten wanneer gevraagd

2. **Installeer Android SDK 35**
   - Open Android Studio → Settings → Languages & Frameworks → Android SDK
   - Vink "Android 15.0 (VanillaIceCream)" (API 35) aan
   - Klik op Apply en wacht tot de download voltooid is

### Setup

1. **Clone of open het project**
   ```
   git clone https://github.com/Jan-Braaksma/ReaCheckInPublicPortfolio.git
   ```
   Of: File → Open → selecteer de projectmap

2. **Configureer signing (vereist voor release builds)**
   
   Haal het keystore bestand (`.keystore`) en het `keystore.properties` bestand op van Microsoft Teams (vraag een teamlid om toegang).
   
   Plaats beide bestanden in de project root.

3. **Sync Gradle**
   - Android Studio zou automatisch moeten vragen om te synchroniseren
   - Of: File → Sync Project with Gradle Files


### Release APK Bouwen

**Via Android Studio:**
1. Selecteer "release" build variant (linksonder in de hoek of Build → Select Build Variant)
2. Open main menu (alt + \\)
3. Build → Generate Signed Bundle / APK
4. Selecteer APK → Next
5. Kies je keystore en voer de credentials in → Next
6. Selecteer "release" als build variant → Create
7. Wacht tot de build voltooid is
8. Een succesbericht verschijnt met een "locate" knop — klik erop om de APK locatie te openen

**Via command line:**
```powershell
./gradlew assembleRelease
```

Output: `app/build/outputs/apk/release/app-release.apk`