# PaperReel

**TikTok for research papers.**

Keeping up with new papers felt like a chore, so I made reading them feel like scrolling a feed. One paper per swipe, figure first, PDF in the app. Stuck on a line? Tap Explain.

No LLM writes the summaries: the app picks sentences from the abstract, so nothing is made up.



https://github.com/user-attachments/assets/ac3bd8d9-cc11-4f62-914b-cfb0b30b31cc



Free to use, with no account, ads or paid API.

👉 **[Website](https://alvi-uiu.github.io/PaperReel/)**

## Download

[PaperReel.apk](https://github.com/alvi-uiu/PaperReel/releases/latest/download/PaperReel.apk) (Android 8.0 or newer, about 2 MB). All versions are on the [Releases](https://github.com/alvi-uiu/PaperReel/releases) page.

## Features

- **Swipe feed:** one paper per screen, ranked on the device, with the reason for each pick.
- **Key figure:** the first figure of an arXiv paper, when an HTML version is available.
- **Short summary:** problem, method and result sentences, quoted from the abstract.
- **Built-in reader:** PDF download, offline reading, in-document search, and a reflowed view for arXiv papers.
- **Explain:** select a passage to have Google AI Mode explain it in a small floating window over the page.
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

[Aftergleam](https://github.com/jakobkreft/Aftergleam) by Jakob Kreft, PaperScroll by Kunyu Yang.

## License

[GPL-3.0-or-later](LICENSE).

See [third-party notices](THIRD_PARTY_NOTICES.md).
