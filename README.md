# PaperReel

**Research, one swipe at a time.** A free Android app that shows new research papers as a full-screen feed: the key figure, a short summary, and the PDF one tap away. Stuck on a line? Select it and tap **Explain**.

<!-- Demo video goes here -->

https://github.com/user-attachments/assets/47a4673e-45bf-4f23-b1f0-1f366aebf4c5



No account, no ads, no paid API.

## Features

### A feed you swipe
- One paper per screen, moved with a vertical swipe
- The paper's first figure, taken from arXiv's HTML version when there is one
- **Problem · Method · Result** lines, picked from the abstract by simple rules and shown word for word
- Double-tap or tap the heart to like, and bookmark to save
- Ranked on your phone from how you react, with the reason each paper was picked

### Read inside the app
- Download and read the PDF without leaving the app, and keep it offline
- Find words in a PDF and copy text from it
- A reader view for arXiv papers that fits text, figures, tables and equations to your screen

### Understand what you read
- Select a line to get **Explain · Highlight · Copy**
- **Explain** marks the line and opens Google AI Mode in a small panel over the page, asking about that sentence in that paper
- Highlights stay on the page when you open the paper again

### Find and keep papers
- **Explore** for papers just outside your usual reading
- **Popular** for what other people are reading
- Keyword alerts for names and topics you watch
- Search, save, and import a BibTeX or RIS library from Zotero
- Export and restore your reading history as a file

## Sources

| Field | Server |
|---|---|
| Physics, mathematics, computer science, statistics, economics | arXiv |
| Biology and medicine | bioRxiv, medRxiv |
| Psychology, social science, education | PsyArXiv, SocArXiv, EdArXiv |
| Law | Law Archive |
| Chemistry | ChemRxiv |
| Earth sciences, ecology | EarthArXiv, EcoEvoRxiv |
| Cryptography | IACR ePrint |

Figures on the feed cards come from arXiv papers only.

## Requirements

- Android 8.0 or newer
- Selecting text in a PDF (and so **Explain** and highlights) needs Android 15, or Android 12 to 14 with an up-to-date system PDF module

## Build

You need JDK 17 or newer and the Android SDK.

```sh
git clone https://github.com/alvi-uiu/PaperReel.git
cd PaperReel/android
./gradlew assembleDebug
```

The APK is written to `android/app/build/outputs/apk/debug/`.

## Privacy

Your likes, saves, highlights and reading history stay on your phone. The app asks the paper servers above for papers and figures. **Explain** sends the selected text and the paper's title to Google. Details are in [PRIVACY.md](PRIVACY.md).

## Credits

PaperReel is a modified version of [Aftergleam](https://github.com/jakobkreft/Aftergleam) by Jakob Kreft, changed in January 2027. Aftergleam provides the paper sources, the on-device ranking, search, the library and the PDF reader. PaperReel adds the swipe feed, the figures and summary lines, Explain, highlights and a new look.

The summary rules are ported from PaperScroll by Kunyu Yang. See [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).

Paper figures and text belong to their authors.

## License

[GNU General Public License v3.0 or later](LICENSE).
