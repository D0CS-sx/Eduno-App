# Eduno-App
**Eduno** is a collaborative, AI-powered mobile application designed to enhance education for both students and teachers. Built with **Kotlin** in **Android Studio**, it uses **Firebase** for backend services and **OpenAI's GPT API** for AI capabilities.

---

## Team Size
- 6 Developers working collaboratively on this project.

---

## Core Features

### AI-Powered Summarization
- Students can input long text and receive summarized notes.
- Export notes to **PDF** or **Word**.

### AI Test Generator
- Teachers can input content and generate multiple-choice or short-answer questions automatically.
- Export tests to **PDF** or **Word**.

### Real-Time Messaging System
- Students can share notes with peers.
- Teachers can share test questions or lesson plans.
- Messaging is powered by **Firebase Realtime Database** or **Firestore**.

### Challenges (Solo & Team Mode)
- Users can create knowledge-based challenges.
- Attempt them solo or invite a team.
- View performance scores and compare results.

### Authentication & Multi-user Support
- Firebase Authentication (email/password based).
- Secure API key management (OpenAI keys not hardcoded).

### Dashboard & UI
- Modern Flat UI with **Dark Mode** support.
- Use **Material 3**, **LiveCharts**, and **Firebase Firestore**.
- Optional gamification elements (XP/Badges/Leaderboards).

---

## Tech Stack

| Layer | Technology |
|-------|------------|
| Frontend | Kotlin (Jetpack Compose or XML), Android Studio |
| Backend | Firebase Firestore, Firebase Auth, OpenAI GPT API |
| Design | Material Design 3, Dark Mode, Flat UI |
| Exporting | PDF/Word export support (Apache POI, iText, or Android's PDFDocument) |
| Charts | LiveCharts (or MPAndroidChart for mobile) |

---

## Project Modules

| Module | Description |
|--------|-------------|
| `auth/` | Login/Register/Password Reset |
| `home/` | Landing dashboard, navigation |
| `notes/` | Summarizer + Note Sharing |
| `tests/` | Test creation using AI |
| `challenges/` | Challenge creation & participation |
| `chat/` | Peer and teacher messaging |
| `repository/` | Handles Firestore & OpenAI interactions |
| `model/` | Data classes (User, Challenge, Note, etc.) |

---

## API Key Management

Do **not** hardcode OpenAI keys. Store securely using:
- Encrypted SharedPreferences
- Remote Config (Firebase)
- `.env` or local config file (excluded from Git)

---

## Work Plan (Suggested)

| Week | Goal |
|------|------|
| 1 | Project Skeleton + Auth + Firebase Setup |
| 2 | AI Summarizer + Test Generator |
| 3 | Messaging + Note Sharing |
| 4 | Challenge Module |
| 5 | Export & UI Enhancements |
| 6 | Testing, Bug Fixes, Polish |

---

## Project Goals

- Demonstrate the **positive impact of AI** on education.
- Encourage **team collaboration** through shared notes and challenges.
- Ensure **modular, clean, and scalable codebase** for a full-feature release.

---

## Future Ideas

- Leaderboards for top learners
- Voice input for summarization
- Daily challenges
- Flashcard generator
- Analytics for teachers (student participation/engagement)

---

## License

As chosen by our team

---

##  Contribution Guide

Each team member should:
- Work on one major feature module.
- Push to individual branches (feature/auth, feature/challenge, etc.).
- Merge via Pull Requests with code reviews.
