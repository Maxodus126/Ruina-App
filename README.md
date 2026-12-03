<div align="center">

  <img src="assets/logo.png" alt="Ruina Music logo" width="120" height="120" style="border-radius:24px">
  <h1>🎵 Ruina Music</h1>
  <sub>A sleek, modern, open-source music player for Android. Packed with features, gorgeous to use, and completely free — no ads, no tracking, no paywalls.</sub>
  <br/>
  <sub><em>Forked from <a href="https://github.com/realidkroo/mochy-music">Mochy Music</a> · Licensed under GPL-3.0</em></sub>

  <br/><br/>

  <p align="center">
    <a href="https://github.com/Maxodus126/Ruina-App/releases/latest">
      <img src="https://img.shields.io/github/v/release/Maxodus126/Ruina-App?color=b18cff&label=Release&style=for-the-badge" alt="Release">
    </a>
    <a href="https://github.com/Maxodus126/Ruina-App/stargazers">
      <img src="https://img.shields.io/github/stars/Maxodus126/Ruina-App?color=7dd3fc&style=for-the-badge" alt="Stars">
    </a>
    <a href="https://github.com/Maxodus126/Ruina-App/network/members">
      <img src="https://img.shields.io/github/forks/Maxodus126/Ruina-App?color=ff8ad8&style=for-the-badge" alt="Forks">
    </a>
    <a href="https://github.com/Maxodus126/Ruina-App/blob/main/LICENSE">
      <img src="https://img.shields.io/badge/license-GPL--3.0-9be8a0?style=for-the-badge" alt="License">
    </a>
    <a href="https://img.shields.io/badge/Android-8.0%2B-ffd86b?style=for-the-badge">
      <img src="https://img.shields.io/badge/Android-8.0%2B-ffd86b?style=for-the-badge" alt="Android 8.0+">
    </a>
  </p>

  <br/>

  <p align="center">
    <a href="#features">Features</a> ·
    <a href="#screenshots">Screenshots</a> ·
    <a href="#installation">Installation</a> ·
    <a href="#build">Build it yourself</a> ·
    <a href="#faq">FAQ</a> ·
    <a href="#credits">Credits</a>
  </p>

</div>

---

> [!WARNING]
> **Ruina Music is still in beta** — expect some bugs! Reporting them helps a lot.

---

## ✨ Features

- 🎨 **Material 3 design** — fluid animations, dynamic theming, and a now-playing screen that feels alive.
- 🔊 **Pro Audio Lab** — equalizer, reverb &amp; effects, hi-fi resampler, and USB DAC support for audiophiles.
- 📜 **Synced lyrics** — word-by-word karaoke-style lyrics from 14+ providers.
- 🎥 **Animated canvas** — live album art and music videos right in the player.
- 🛡️ **Private by default** — no account required, no data collection, no ads, no paywalls.
- 🧩 **Modular sources** — stream from services or your own servers via an extensible module system.
- 🔄 **In-app updater** — updates delivered right inside the app.
- 🏝️ **Backups &amp; sync** — cloud backups, YouTube Music library sync, playlist import (Spotify / Apple Music / Tidal).

---

## 📱 Preview

<div align="center">
  <img src="assets/logo.png" alt="Ruina Music" width="320" height="320" style="border-radius:32px;box-shadow:0 20px 60px rgba(177,140,255,.35)">
</div>

> Branded app screenshots will be added here in a future update.

---

## ⬇️ Installation

1. On your phone, open the **[latest release](https://github.com/Maxodus126/Ruina-App/releases/latest)**.
2. Download the `.apk` that matches your phone. Not sure? Pick **arm64** — that covers almost every phone from the last 8 years. The **universal** one works everywhere but is bigger.
3. Open the downloaded file. Android will ask you to allow installs from your browser or file manager — say yes (you can turn it off again after).
4. Open **Ruina Music**. It walks you through a username, importing (you can skip it), and a blur check. No account needed to start listening.

> [!TIP]
> Only download Ruina Music from the releases page of this repo. A random mediafire or telegram link could be a modified app, and then your logins would not be safe. Please avoid those.

> [!NOTE]
> Ruina Music officially supports **Android 8.0 and newer**. Android 7 works unofficially.

| Build | Use it when |
|---|---|
| **arm64** | Almost every phone. Pick this one. |
| **Universal** | You are not sure, or you use an emulator. Bigger. |
| **F-Droid flavor** | You want no self-update permission and no Play Services. |

**Updating** works the same way: install the new APK over the old one and your library stays. Alsoina also tells you inside the app when there is a new one.

---

## 📖 FAQ

**Q: Is it safe to log in? (read this before signing in)**

A: You never have to log in to use this. Search, play, lyrics, and downloads work without an account. Signing in is only for syncing your YouTube Music library, importing playlists from Spotify / Apple Music / Tidal, and Discord status.

**How the sign-in works**

- Ruina Music opens the real login page of the service (for example `accounts.google.com` or `open.spotify.com`) inside the app. You type your password into **their** page, not into a Ruina form.
- After you log in, the app keeps the session token or cookie that the service gives out, so you stay signed in. Your password is not what gets saved.
- That session stays on your phone, in the app's private storage. Ruina has no account system of its own and does not run a server that collects logins.
- The app is open source under GPL-3.0, so you never have to take our word for it — you can always read exactly what it does with them.

**Q: Can I contribute?**

A: Of course! See [Contributing](#contributing).

**Q: Official desktop app?**

A: Later.

**Q: I hate this app, I don't want to use it**

A: Nobody is forcing you to use this. 😄

---

## 🛠️ Build it yourself

You only need this if you want to change the code. If you just want to use the app, use the install steps above.

### What you need

- A Mac, Linux, or Windows computer
- [Android Studio](https://developer.android.com/studio) (latest stable) — it brings JDK 21 and the Android SDK with it
- Android SDK 36 and NDK `27.0.12077973` (Android Studio offers to download both the first time you open the project)
- About 10 GB of free disk space — the first build downloads a lot
- A phone with USB debugging on, or an emulator

### Steps

```bash
git clone https://github.com/Maxodus126/Ruina-App.git
cd Ruina-App
```

1. Open the folder in Android Studio once and let it finish syncing. This also creates `local.properties` with your SDK path.
2. Build and install on your connected phone:
   ```bash
   ./build.sh --debug -i
   ```
   The first build takes a while; the next ones are much faster.
3. Or build the APK only and install it by hand:
   ```bash
   ./build.sh --debug
   adb install -r apk-generated/*-debug.apk
   ```

Handy options (see `./build.sh --help` for all of them):

| Command | What it does |
|---|---|
| `./build.sh --debug -i` | Debug build, installs and opens it on your phone |
| `./build.sh --release -cc` | Release build for arm64 and universal |
| `./build.sh -fd --release` | F-Droid flavor, without the self-update permission |
| `./build.sh -n 4 --release -cc` | A nightly build (`<version>.4`) |
| `./build.sh -k` | Stops stuck Gradle builds |

Use **debug** while you are playing around — it builds much faster. A debug build installs next to the real app, so it won't touch your normal install, but it's also a bit slower to run. Judge smoothness on a release build.

### Optional keys

Ruina Music builds fine without these; only the matching feature is switched off. Put them in `local.properties` (never committed):

```properties
LASTFM_API_KEY=...
LASTFM_SECRET=...
DISCORD_CLIENT_ID=...
```

Never commit your keys. Libre.fm works without any key.

### Verify your change

```bash
./gradlew :app:compileArm64FossDebugKotlin   # does it compile?
./gradlew testDebugUnitTest                  # unit tests
```

### If the build fails

- `Unresolved reference` or Hilt errors that make no sense: delete the `build/` and `.gradle/` folders and rebuild.
- Stuck or weird Gradle: `./build.sh -k`, then try again.
- Wrong Java: make sure Gradle uses JDK 21 (Android Studio → Settings → Build Tools → Gradle → Gradle JDK).
- Still stuck? Open an [issue](https://github.com/Maxodus126/Ruina-App/issues) with the error text.

---

## 🤝 Contributing

Want to send a fix? Read [CONTRIBUTING](.github/CONTRIBUTING.md) first. The short version:

1. Fork, make a short branch, keep one fix or feature per pull request.
2. Match the code around you, and guard newer Android APIs with `SDK_INT` (Ruina supports Android 8+).
3. Don't trade a feature or animation for speed. Show before/after screenshots for UI changes.
4. Test it on a device, then open the pull request.

> [!NOTE]
> AI-written code is fine; blind AI slop is not. Read it, run it, and understand it before you send it.

Found a bug? Report it on [issues](https://github.com/Maxodus126/Ruina-App/issues) with your Ruina version, Android version, device, and what happened. Logs (`adb logcat`) and a screenshot help a lot.

---

## ⚠️ Disclaimer

Ruina Music is an independent, unofficial project made for personal and educational use. It is provided as-is, without warranty of any kind.

- Ruina Music is a fully open-source project created purely for educational and personal use. That's why we don't sell this software or monetize it. We have no intent to add commercial value in the future.
- We deeply respect the hard work of artists, musicians, and content creators. Without them there would be no Ruina Music: we strongly suggest that you, as a user, subscribe to Apple Music or YouTube Premium to support the creators you listen to. We do not intend to hurt creators with this app.
- It is **not affiliated with, endorsed by, or sponsored by** YouTube, YouTube Music, Google, Spotify, Apple, Last.fm, Shazam, Discord, or any other service it can connect to. All names, logos, and brands belong to their respective owners.
- Ruina Music does not host, store, or distribute any music. Everything is fetched from third-party services when you ask for it, and those services can change or stop working at any time.
- You are responsible for how you use the app, including the terms of service of the accounts and services you connect and the copyright laws where you live.
- Importing from other services uses your own account. Don't share your login data or tokens with anyone.

---

<!-- mochy-credit:start · f208ad37 -->
## 🍴 Forking Mochy

Forks are welcome — that's what open source is for! Just two asks:

- **Keep the credit.** If you rename it, please keep credit for this app and the other projects that made Mochy possible.
- **Keep it free.** Mochy is not monetized and never will be. Please don't put features behind a paywall. A donation page is fine.

<!-- mochy-credit:end -->

---

## 🙏 Credits

**Ruina Music** is a fork of **[Mochy Music](https://github.com/realidkroo/mochy-music)** by realidkroo, which is itself a fork of **ViviMusic** and is built on the **Metrolist** framework. We're grateful to all the upstream authors whose work made this project possible.

These incredible projects helped make Mochy (and therefore Ruina) a lot. Check them out too :3

- **Mochy Music** by [realidkroo](https://github.com/realidkroo) ([Repository](https://github.com/realidkroo/mochy-music)) — The direct upstream this app is forked from.
- **ViviMusic** by [vivizzz007Z](https://github.com/vivizzz007Z) ([Repository](https://github.com/vivizzz007/vivi-music)) — For the base app. This app is a fork from this project.
- **Metrolist** by [Mostafa Alagamy](https://github.com/mostafaalagamy) ([Repository](https://github.com/mostafaalagamy/Metrolist)) — For the base framework.
- **SimpMusic** by [maxrave-dev](https://github.com/maxrave-dev) ([Repository](https://github.com/maxrave-dev/SimpMusic)) — For the lyrics API provider.
- **ArchiveTune** by [Rukamori](https://github.com/rukamori) ([Repository](https://github.com/rukamori/ArchiveTune)) — For design and architectural inspiration.
- **RiMusic / InnerTune** by [fast4x](https://github.com/fast4x) ([Repository](https://github.com/fast4x/RiMusic)) — For the YouTube Music InnerTube API service wrapper.
- **LRCLib** by [tranxuanthang](https://github.com/tranxuanthang) ([Repository](https://github.com/tranxuanthang/lrclib) / [Website](https://lrclib.net/)) — For synchronized LRC lyrics provider integration.
- **Monochrome Music** by [monochrome-music](https://github.com/monochrome-music) ([Repository](https://github.com/monochrome-music/monochrome) / [Website](https://monochrome.st)) — FLAC streams.
- **Auto EQ** ([Web](https://autoeq.app)) — The equalizer database.
- **lrc.red** ([Web](https://lrc.red)) — Word-timed lyrics, free for everyone.
- **InnerTuneX** by [nyxiereal](https://github.com/nyxiereal) ([Repository](https://github.com/metrolistGroup/innertubex)) — For the YouTube stream extraction library.

### Open-source APIs Ruina talks to

These are the open-source APIs and servers we use to get lyrics, streams, and data. They're free for everyone because of these good people — go give them a star!

- **LyricsPlus** by [Ibra Al Tabian](https://github.com/ibratabian17) ([Repository](https://github.com/ibratabian17/LyricsPlus))
- **Better Lyrics API** by [Boidushya](https://github.com/boidushya) ([Repository](https://github.com/better-lyrics/api))
- **LRCLIB** by [tranxuanthang](https://github.com/tranxuanthang) ([Repository](https://github.com/tranxuanthang/lrclib) / [Website](https://lrclib.net/))
- **SimpMusic Lyrics** by [maxrave-dev](https://github.com/maxrave-dev) ([Repository](https://github.com/maxrave-dev/SimpMusic))
- **Unison Lyrics** ([Repository](https://github.com/better-lyrics/unison))

---

## 📜 License

[GPL-3.0](LICENSE). Everything here is free and open source — use it, learn from it, and improve it.

> Note: See [NOTICE](NOTICE) for full attribution and upstream credits.
