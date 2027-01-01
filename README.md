# Akurā Keyboard (අකුර) — v1.0

Akurā Keyboard is a lightweight, privacy-first native Android system keyboard (`InputMethodService`) built for fast, comfortable **Sinhala (Singlish)** and **English** typing.

## Key Features (v1.0)
- **Real Android System Keyboard**: Implemented via `KeyboardInputMethodService` with `android.permission.BIND_INPUT_METHOD` and `res/xml/method.xml` subtypes (`si_LK`, `en_US`).
- **Offline Sinhala Singlish Engine**: Local dictionary + greedy longest-match phonetic transliteration engine (`SinhalaDictionary` & `SinhalaTransliterator`) with zero network calls.
  - Examples: `mama → මම`, `amma → අම්මා`, `kohomada → කොහොමද`, `ayubowan → ආයුබෝවන්`, `mage → මගේ`, `suba dawasak → සුබ දවසක්`.
- **Live Suggestion Strip**: Displays your Roman input, primary Sinhala conversion, alternate suggestions, and a raw English fallback chip. Pressing Space or punctuation commits the converted word automatically.
- **Smart Input Handling**:
  - **Normal text**: Sinhala (default) & English with instant `සිං | EN` toggle.
  - **Password fields**: Disables transliteration and stays strictly in English.
  - **Email & URL fields**: Contextual English layout with shortcut chips (`@`, `.com`, `.lk`, `/`, `https://`).
  - **Number & Phone fields**: Dedicated numeric keypad.
- **Unicode-Safe Backspace**: Deletes Sinhala combining marks (`පිල්ලම්`, `හල් කිරිම`, ZWJ conjuncts) and multi-codepoint emojis cleanly.
- **100% Offline & Private**: No `INTERNET` permission, no accounts, no cloud sync, no analytics, and zero keystroke logging.
- **Minimal Settings**: Default language (`Sinhala` / `English`) and keypress vibration toggle stored locally via Android DataStore.

## How to Enable and Use Akurā Keyboard
1. Install and open **Akurā Keyboard**.
2. Tap **Enable Keyboard** to open Android's On-Screen Keyboard settings and toggle **Akurā Keyboard** on.
3. Return to the app and tap **Select as Default Keyboard**, then pick **Akurā Keyboard** from the system picker.
4. Tap the **Test** tab to try Sinhala Singlish, English, password, email, URL, and phone fields — or open any other app (Messages, WhatsApp, Browser, Notes) to type with Akurā system-wide.

## Running Automated Tests
Run all unit and Robolectric tests locally:

```bash
./gradlew :app:testDebugUnitTest
```
Tests cover:
- Core Singlish word examples & phonetic rule conversions (`SinhalaTransliteratorTest`)
- Unicode-aware Sinhala & emoji grapheme deletion (`SinhalaTransliteratorTest`)
- Composing, space/punctuation commits, suggestion selection, shift, language toggle, password lock, and field detection (`KeyboardControllerTest`)
- `InputMethodService` manifest declaration & offline permission check (`ExampleRobolectricTest`)
