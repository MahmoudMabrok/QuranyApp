# QuranyApp third-party integrations

QuranyApp exposes the Madinah mushaf reader, Quran search, listening, bookmarks, and reading progress to **on-device AI agents** (Android AppFunctions, API 36+) and to **ordinary apps** via documented deep links and intent actions.

## Deep links (`qurany://`)

| URI | Opens |
| --- | --- |
| `qurany://ayah/{surah}/{ayah}` | Mushaf reader on that ayah (1-based surah and ayah). |
| `qurany://surah/{n}` | Mushaf at the start of surah `n`. |
| `qurany://search?q={query}` | In-app Quran text search (URL-encode the query). |
| `qurany://continue-reading` | Last saved mushaf page, or an error if none. |
| `qurany://listen/{surah}?reciter={id}` | Listen screen for full surah; optional reciter id. |

Examples:

```text
qurany://ayah/2/255
qurany://surah/18
qurany://search?q=%D8%A7%D9%84%D8%B1%D8%AD%D9%85%D9%86
qurany://continue-reading
qurany://listen/1?reciter=ar.alafasy
```

Invalid surah (not 1–114) or ayah numbers are rejected with a short message; the app is not opened.

## Exported intent actions

Package: `education.mahmoud.quranyapp`. No signature permission is required.

| Action | Extras |
| --- | --- |
| `education.mahmoud.quranyapp.action.OPEN_AYAH` | `surah` (int), `ayah` (int) |
| `education.mahmoud.quranyapp.action.OPEN_SURAH` | `surah` (int) |
| `education.mahmoud.quranyapp.action.SEARCH_QURAN` | `query` (string) |
| `education.mahmoud.quranyapp.action.CONTINUE_READING` | — |
| `education.mahmoud.quranyapp.action.PLAY_RECITATION` | `surah` (int), optional `reciter` (string) |

Example (Kotlin):

```kotlin
val intent = Intent("education.mahmoud.quranyapp.action.OPEN_AYAH").apply {
    setPackage("education.mahmoud.quranyapp")
    putExtra("surah", 2)
    putExtra("ayah", 255)
}
startActivity(intent)
```

Or use `Intent.ACTION_VIEW` with a `qurany://` URI.

## Android AppFunctions (Gemini / system agents)

- **Library:** `androidx.appfunctions:appfunctions:1.0.0` (+ KSP compiler `1.0.0`).
- **Requires:** `compileSdk 37`, device **API 36+** for execution. The service is disabled below API 36; the rest of the app still targets `minSdk 21`.
- **Service:** `QuranyAppFunctionService` (KSP-generated subclass of `BaseQuranyAppFunctionService`).

| Function | Description |
| --- | --- |
| `openAyah` | Open mushaf on surah/ayah. |
| `searchQuran` | Search ayah text; returns surah, ayah, page, text (up to 25 hits). |
| `getAyahText` | Uthmani text for one ayah. |
| `getTafsir` | Downloaded tafsir when available (`available` flag otherwise). |
| `getReadingProgress` | Last page, today's logged pages, unique pages in read log, khatma %. |
| `continueReading` | Open last saved page. |
| `playRecitation` | Open Listen for a surah; optional reciter id (`ar.alafasy`, `ar.husary`, …). |
| `addBookmark` | Persist a page bookmark for surah/ayah. |

**Not implemented:** `setDailyWirdGoal` — the app has no daily wird / page-goal feature.

On a supported device, list functions:

```bash
adb shell cmd app_function list-app-functions --package education.mahmoud.quranyapp
```

## Build note

The AppFunctions artifact declares a minimum **Android Gradle Plugin 9.1** in its AAR metadata. This project stays on **AGP 8.13.2** and disables the `check*AarMetadata` tasks so CI can compile; upgrading to AGP 9.1+ and Gradle 9.3+ is recommended before shipping AppFunctions to production.