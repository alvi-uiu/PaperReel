# PaperReel

**Research, one swipe at a time.** An Android app that presents new research papers as a full-screen feed, with the key figure, a short summary and the PDF one tap away.

https://github.com/user-attachments/assets/47a4673e-45bf-4f23-b1f0-1f366aebf4c5

Free to use, with no account, ads or paid API.

## Download

[PaperReel.apk](https://github.com/alvi-uiu/PaperReel/raw/main/PaperReel.apk) (Android 8.0 or newer, about 2 MB)

## Features

- **Swipe feed:** one paper per screen, ranked on the device, with the reason for each pick.
- **Key figure:** the first figure of an arXiv paper, when an HTML version is available.
- **Short summary:** problem, method and result sentences, quoted from the abstract.
- **Built-in reader:** PDF download, offline reading, in-document search, and a reflowed view for arXiv papers.
- **Explain:** select a passage to have Google AI Mode explain it in a panel over the page.
- **Highlights:** marked passages stay on the page.
- **Likes and bookmarks:** double-tap or tap to like, and save papers for later.
- **Discovery:** Explore, Popular, search and keyword alerts.
- **Library:** BibTeX and RIS import, and export of reading history.

## Sources

| Field | Server |
| --- | --- |
| Physics, mathematics, computer science, statistics, economics | arXiv |
| Biology and medicine | bioRxiv, medRxiv |
| Psychology, social science, education | PsyArXiv, SocArXiv, EdArXiv |
| Law | Law Archive |
| Chemistry | ChemRxiv |
| Earth sciences, ecology | EarthArXiv, EcoEvoRxiv |
| Cryptography | IACR ePrint |

## Requirements

- Android 8.0 or newer.
- Text selection, Explain and highlights require Android 15, or Android 12 to 14 with an updated system PDF module.

## Build from source

Requires JDK 17 or newer and the Android SDK.

```sh
git clone https://github.com/alvi-uiu/PaperReel.git
cd PaperReel/android
./gradlew assembleDebug
```

The APK is written to `android/app/build/outputs/apk/debug/`.

## Privacy

Likes, saves, highlights and reading history stay on the device. Explain sends the selected text and the paper title to Google. See [PRIVACY.md](PRIVACY.md).

## Credits

The app is built on [Aftergleam](https://github.com/jakobkreft/Aftergleam) by Jakob Kreft and contributors, and the summary rules come from PaperScroll by Kunyu Yang.

## License

The app is [GPL-3.0-or-later](LICENSE), modified from Aftergleam in January 2027. The new PaperReel files are also available under [MIT](LICENSE-MIT).

See [third-party notices](THIRD_PARTY_NOTICES.md).
