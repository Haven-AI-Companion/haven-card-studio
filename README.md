# 🎨 Haven Card Studio

[![Android CI](https://img.shields.io/badge/Platform-Android-green.svg)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.3.20-purple.svg)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-blue.svg)](https://developer.android.com/jetpack/compose)
[![SillyTavern Spec](https://img.shields.io/badge/Spec-SillyTavern%20V2%2FV3-ff69b4.svg)](https://github.com/SillyTavern/SillyTavern)

**Haven Card Studio** is a standalone Android application designed for creators and roleplay enthusiasts to design, edit, parse, and package **SillyTavern V2/V3 Character Cards** directly on Android tablets, phones, and foldable devices. 

It seamlessly integrates with [Haven AI Companion Server](https://github.com/Haven-AI-Companion/haven-server) for AI-assisted card drafting, custom 2D artwork generation, and 1-tap card deployment.

---

## ✨ Features

- 📜 **Full SillyTavern V2/V3 Spec Engine**
  - **PNG Metadata Parser & Encoder**: Reads and embeds Base64-encoded UTF-8 character JSON into PNG `chara` and `ccv3` `tEXt`/`zTXt` image chunks.
  - **Universal Compatibility**: Exported `.png` card images and `.json` card files work across SillyTavern, Chub.ai, Jan, Botify, and Haven.
- 📱 **Adaptive Tablet & Phone UI**
  - **Tablet Split-Pane View (`width >= 720dp`)**: Features a 340dp sticky sidebar with live card preview, circular hero avatar framing, quick actions, and an expanded right-pane editor.
  - **Phone View**: Clean single-column layout with tab navigation.
- 🎨 **Haven App Design System**
  - Deep obsidian background (`#0B0E14`), translucent glass surface cards (`#151B26`), and neon purple accents (`#A855F7`).
  - Solid, filled glass text containers (`HavenTextField`) instead of thin wireframe outlines.
- 🤖 **AI Assist Studio (Powered by Haven Server)**
  - **AI Content Drafter**: Enter a 1-sentence character concept and let AI draft the Personality, Scenario, Opening Greeting, or System Prompt.
  - **AI Portrait Studio**: Generate custom 2D portrait artwork directly via Stable Diffusion (`generate_portrait`) on `haven-server`.
- 🎙️ **Kokoro TTS Voice & Tone Sampler (v2.0)**
  - Query Kokoro AI voice models (`af_sarah`, `bf_emma`, `am_adam`) from Haven Server and listen to live audio sample greetings.
  - Save selected voice model directly into the character card metadata.
- 👗 **Multi-Outfit & Scene Gallery Studio (v2.0)**
  - Manage multiple outfit states (`Casual`, `Formal`, `Sleepwear`, `Swimwear`) and locations.
  - 1-tap SD artwork generation for every outfit state via `sd-server`.
- 📖 **SillyTavern Worldbook & Lorebook Editor (v2.0)**
  - Create and attach keyword-triggered lore entries embedded inside the `character_book` JSON chunk.
- 🩺 **Smart Card Health & Token Optimizer (v2.0)**
  - Real-time token budget auditor tuned specifically for **Haven Chat v3.0.3**.
- 🏷️ **Tags & Category Manager**: Interactive input chips for managing character tags and genres.
- 🚀 **1-Tap Haven Deploy**: Push created cards directly to your local or NetBird-connected `haven-server` instance without manual file transfers.

---

## 🛠️ Building & Installation

### Prerequisites
- Android Studio Ladybug (2024.2+) or JDK 21+
- Android SDK 36

### Build APK from Command Line
```bash
git clone https://github.com/Haven-AI-Companion/haven-card-studio.git
cd haven-card-studio
./gradlew assembleRelease
```

The compiled APK will be located at:
`app/build/outputs/apk/release/app-release.apk`

---

## 🔐 Security & Signing
All official release builds are signed using the official **`haven.keystore`** certificate, ensuring Google Play Protect recognizes the application signature across all Haven ecosystem apps.

---

## 📜 License
Licensed under the [MIT License](LICENSE). Built for the Haven AI Companion ecosystem.
