# Yaka Keyboard (යකා Keyboard) — v1.0.0

**Sinhala & English Keyboard** • Category: **Productivity**

Yaka Keyboard is a lightweight, bold, privacy-first native Android system keyboard (`InputMethodService`) designed for fast **Sinhala (Singlish)** and **English** typing across all Android apps.

## Key Features (v1.0.0)
- **Real Android System Keyboard**: Implemented via `KeyboardInputMethodService` with `android.permission.BIND_INPUT_METHOD`, guarded Compose lifecycle handling, selection tracking (`onUpdateSelection`), and `res/xml/method.xml` subtypes (`si_LK`, `en_US`).
- **Offline Sinhala Singlish Engine**: Local dictionary + greedy longest-match phonetic transliteration engine (`SinhalaDictionary` & `SinhalaTransliterator`) with zero internet calls.
  - Verified examples: `mama → මම`, `amma → අම්මා`, `kohomada → කොහොමද`, `ayubowan → ආයුබෝවන්`, `mage → මගේ`, `suba dawasak → සුබ දවසක්`, `yaka → යකා`.
- **Live Suggestion Strip**: Displays active Roman input, primary Sinhala conversion, alternate suggestions, and raw English fallback. Pressing Space or punctuation commits the converted word automatically.
- **Smart Input Handling**:
  - **Normal text**: Sinhala (default) & English with instant `සිං | EN` toggle.
  - **Password & PIN fields**: Disables transliteration and stays strictly private (numeric pad for PIN fields).
  - **Email & URL fields**: Contextual English layout with shortcut chips (`@`, `.com`, `.lk`, `/`, `https://`).
  - **Number & Phone fields**: Dedicated numeric keypad.
  - **Multi-line fields**: Preserves newline Return behavior.
- **Unicode-Safe & Hold-to-Repeat Backspace**: Safely removes highlighted selections, full Sinhala combining sequences (`පිල්ලම්`, `හල් කිරිම`, ZWJ conjuncts), and multi-codepoint emojis.
- **Dark & Light Mode Support**: Automatically adapts both the companion app and the system keyboard across **System**, **Light**, and **Dark** themes.
- **100% Offline & Private**: No `INTERNET` permission, no accounts, no cloud sync, no analytics, and zero keystroke logging.
- **Simple Settings**: Default language, Appearance (System / Light / Dark), and keypress vibration toggle stored locally via Android DataStore.

## How to Enable and Use Yaka Keyboard
1. Install and open **Yaka Keyboard**.
2. Tap **Enable Keyboard** to open Android's On-Screen Keyboard settings and toggle **Yaka Keyboard** on.
3. Return to the app and tap **Select Default Keyboard**, then pick **Yaka Keyboard** from the system picker.
4. Open the **Test** tab to try Sinhala Singlish, English, password, email, URL, and phone fields — or open WhatsApp, Messages, or any other app to type system-wide.

## Running Automated Tests
```bash
./gradlew :app:testDebugUnitTest
```
