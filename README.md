# Offline Interview Assistant

An offline-first Android app for studying interview notes, practising questions, and tracking what needs another review. Built by Sharan S with Kotlin and Jetpack Compose.


## Screenshots

<p align="center">
  <img src="docs/screenshots/Offline%20Interview%20Assistant%20Showcase.png" alt="Offline Interview Assistant showcase" width="720">
</p>

| Home | Learn |
| --- | --- |
| <img src="docs/screenshots/01_home_screen.png" alt="Home screen" width="240"> | <img src="docs/screenshots/02_learn_screen.png" alt="Learn screen" width="240"> |

| Topic Details | Mock Interview |
| --- | --- |
| <img src="docs/screenshots/03_topic_detail_screen.png" alt="Topic details screen" width="240"> | <img src="docs/screenshots/05_mock_interview_session.png" alt="Mock interview screen" width="240"> |

## What you can do

- Import Markdown notes and browse them by topic.
- Search the active versions of your notes on the device.
- Review previous document versions. Duplicate imports are detected by content hash.
- Practise questions by topic or take a mock interview. Reveal the reference answer and mark your response as **Correct** or **Needs review**.
- View your practice and mock interview history in the Progress tab.

The core study and practice flows run on-device. Mock interviews use manual self-review.

## Implementation

| Area | Implementation |
| --- | --- |
| UI | Jetpack Compose and Material 3 |
| State | ViewModels and Kotlin Coroutines/Flow |
| Local data | Room for study content and practice history, plus DataStore for app preferences |
| Content import | CommonMark parsing, SHA-256 duplicate detection, and document version history |
| Android | Android 8.0+ (API 26). The project compiles against Android SDK 35. |

## Run locally

1. Open the project in Android Studio and install Android SDK 35.
2. Add a sample Markdown file at `app/src/main/assets/study_memory.md` before building. First-launch onboarding reads this file.
3. Sync Gradle and run the `app` configuration on an emulator or device with API 26 or later.
4. Complete the initial import, then open **Study** or **Practice**.

### Sample study notes

```markdown
# Kotlin

## Equality

Q: What is the difference between == and === in Kotlin?

A: == checks structural equality. === checks whether two references point to the same object.
```

## Author

Sharan S · Native Android Developer

- [GitHub](https://github.com/SharanMsc)
- [LinkedIn](https://www.linkedin.com/in/sharan-android-developer/)
