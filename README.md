# Akshara-Deepa Tutor 🪔

> *"Akshara-Deepa"* — The Lamp of Letters. A self-study companion that lights the path to academic mastery.

An **offline-first Android self-study application** built for 10th-grade students, featuring a hierarchical syllabus tracker, timed quiz engine with gap-area detection, and a visual analytics dashboard powered by a custom radar chart.

---

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-2.0-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin"/>
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white" alt="Compose"/>
  <img src="https://img.shields.io/badge/Room-2.7-green?logo=android&logoColor=white" alt="Room"/>
  <img src="https://img.shields.io/badge/Architecture-MVVM%20+%20Clean-orange" alt="Architecture"/>
  <img src="https://img.shields.io/badge/Offline-100%25-brightgreen" alt="Offline"/>
  <img src="https://img.shields.io/badge/Min%20SDK-26-blue" alt="Min SDK"/>
  <img src="https://img.shields.io/badge/Target%20SDK-35-blue" alt="Target SDK"/>
</p>

---

## ✨ Features

### 📚 Hierarchical Syllabus Tracker
- Tree-view UI showing **Subject → Unit → Chapter** hierarchy
- Real-time animated progress bars per subject
- **Instant updates** — toggling a chapter as "Completed" immediately reflects in the parent subject's progress
- Covers **3 subjects**, **9 units**, **18 chapters** aligned to the CBSE 10th-grade curriculum

### ✍️ Quiz Engine with Timer
- **5 randomized questions** pulled from a per-chapter question bank (90 questions total)
- **90-second countdown timer** with color-coded urgency (green → amber → red)
- Auto-submit on timer expiry
- **Review mode** post-submission showing correct/incorrect answers with explanations
- **Gap Area Detection** — identifies weak chapters when mastery falls below 60%

### 📊 Visual Analytics (Strength Map)
- **Custom Compose Canvas radar chart** (spider web) — zero third-party chart dependencies
- Maps mastery levels across Science, Mathematics, and Social Studies
- Animated polygon entry with subject-colored data points
- Per-subject mastery cards with gradient progress bars

### 🛡️ Stability & Edge Cases
| Scenario | Solution |
|---|---|
| **Process Death** | `SavedStateHandle` preserves quiz state (question index, answers, timer, question IDs) |
| **Zero Connectivity** | 100% offline — all data in Room DB + bundled JSON assets |
| **Empty States** | Dedicated UI for no subjects, no questions, and no quiz data |
| **First Launch** | Auto-seeds database from `syllabus.json` and `questions.json` via `RoomDatabase.Callback` |
| **Config Changes** | ViewModels survive rotation; Compose handles recomposition |

---

## 🏗️ Architecture

```
MVVM + Clean Architecture
```

```mermaid
graph LR
    subgraph Presentation
        Screens[Compose Screens] --> ViewModels
    end
    subgraph Domain
        ViewModels --> Repositories
    end
    subgraph Data
        Repositories --> DAOs
        DAOs --> RoomDB[(Room DB)]
        Seeder[DatabaseSeeder] --> RoomDB
        Assets[JSON Assets] --> Seeder
    end
```

### Tech Stack

| Layer | Technology |
|---|---|
| **Language** | Kotlin 2.0 |
| **UI** | Jetpack Compose + Material 3 |
| **Database** | Room Persistence Library |
| **State** | StateFlow + SavedStateHandle |
| **Navigation** | Navigation Compose |
| **DI** | Manual (AppContainer) |
| **Serialization** | Gson |
| **Charts** | Custom Compose Canvas (no external library) |
| **Build** | Gradle 8.11 + KSP |

---

## 📁 Project Structure

```
app/src/main/
├── assets/
│   ├── syllabus.json              # Subject → Unit → Chapter hierarchy
│   └── questions.json             # 90 questions with explanations
├── java/com/mindmatrix/aksharadeeptutor/
│   ├── AksharaDeepApp.kt          # Application class
│   ├── MainActivity.kt            # Entry point
│   ├── data/
│   │   ├── local/
│   │   │   ├── AppDatabase.kt     # Room DB with seed callback
│   │   │   ├── dao/               # SubjectDao, ChapterDao, QuestionDao, QuizResultDao
│   │   │   └── entity/            # 5 Room entities with foreign keys
│   │   ├── repository/            # SyllabusRepo, QuizRepo, AnalyticsRepo
│   │   └── seeder/                # JSON → Room on first launch
│   ├── domain/model/              # Domain models (Subject, Question, GapArea, etc.)
│   ├── di/                        # Manual DI container
│   └── ui/
│       ├── theme/                 # Color, Typography, Theme (dark-first)
│       ├── components/            # ProgressBar, TimerIndicator, EmptyState
│       ├── navigation/            # Bottom nav + NavHost
│       └── screens/
│           ├── syllabus/          # Tree-view tracker
│           ├── quiz/              # Quiz engine + review
│           └── analytics/         # Radar chart + mastery cards
└── res/
    ├── drawable/                   # Launcher foreground vector
    ├── mipmap-anydpi-v26/         # Adaptive icons
    └── values/                    # strings, colors, themes
```

---

## 🗄️ Database Schema

```mermaid
erDiagram
    SUBJECTS ||--o{ UNITS : has
    UNITS ||--o{ CHAPTERS : has
    CHAPTERS ||--o{ QUESTIONS : has
    CHAPTERS ||--o{ QUIZ_RESULTS : produces
    SUBJECTS ||--o{ QUIZ_RESULTS : "aggregated via"

    SUBJECTS {
        int id PK
        string name
        string icon_emoji
    }
    UNITS {
        int id PK
        int subject_id FK
        string name
        int order_index
    }
    CHAPTERS {
        int id PK
        int unit_id FK
        int subject_id FK
        string name
        boolean is_completed
        int order_index
    }
    QUESTIONS {
        int id PK
        int chapter_id FK
        string question_text
        string option_a
        string option_b
        string option_c
        string option_d
        int correct_option_index
        string explanation
    }
    QUIZ_RESULTS {
        int id PK
        int chapter_id FK
        int subject_id FK
        int score
        int total_questions
        long time_taken_ms
        long timestamp
    }
```

### Key Queries

| Query | Purpose |
|---|---|
| `getProgressVelocity(subjectId)` | Real-time `(completed / total) × 100` per subject |
| `getRandomQuestions(chapterId, 5)` | `ORDER BY RANDOM() LIMIT 5` for quiz randomization |
| `getAverageMastery(subjectId)` | `AVG(score / total × 100)` for radar chart |

---

## 🚀 Getting Started

### Prerequisites

- **Android Studio** Ladybug (2024.2.1) or later
- **JDK 17**
- **Android SDK 35**
- Min device: **Android 8.0 (API 26)**

### Build & Run

```bash
# Clone the repository
git clone https://github.com/shashank1810/Akshara-Deepa.git
cd Akshara-Deepa

# Open in Android Studio and sync Gradle
# Or build from command line:
./gradlew assembleDebug

# Install on connected device
./gradlew installDebug
```

> **First launch**: The app automatically seeds the database from bundled JSON assets. No internet connection required — ever.

---

## 🎨 Design System

| Token | Value | Usage |
|---|---|---|
| **Primary** | `#6C63FF` Electric Indigo | Buttons, selection, accents |
| **Secondary** | `#FFD700` Gold | Highlights, achievements |
| **Background** | `#0D1117` Deep Dark | Main background (dark mode) |
| **Surface** | `#161B22` Card Dark | Cards and elevated surfaces |
| **Science** | `#00D2FF` Cyan | Science subject accent |
| **Math** | `#FF6B6B` Coral | Mathematics subject accent |
| **Social** | `#51CF66` Green | Social Studies subject accent |
| **Success** | `#2ECC71` | Correct answers |
| **Error** | `#E74C3C` | Incorrect answers |

---

## 🧠 Key Algorithms

### Progress Velocity
```sql
SELECT (CAST(SUM(CASE WHEN is_completed = 1 THEN 1 ELSE 0 END) AS FLOAT) 
        / COUNT(id)) * 100.0
FROM chapters WHERE subject_id = :subjectId
```
Returned as a reactive `Flow<Float>` that drives animated progress bars.

### Gap Area Detection
```kotlin
if (scorePercentage < 60f) {
    // Flag chapter as a gap area
    // Generate targeted review recommendation
}
```
Threshold-based identification after each quiz submission.

### Radar Chart Geometry
```kotlin
// Vertex positions using trigonometry
val x = centerX + radius * value * cos(angle)
val y = centerY + radius * value * sin(angle)
// Concentric grid polygons at 20%, 40%, 60%, 80%, 100%
```
Pure Compose Canvas — no external charting library.

---

## 📋 Subjects & Content

| Subject | Units | Chapters | Questions |
|---|---|---|---|
| 🔬 Science | Chemical Reactions, Life Processes, Light | 6 | 30 |
| 📐 Mathematics | Number Systems, Algebra, Geometry | 6 | 30 |
| 🌍 Social Studies | History, Geography, Civics | 6 | 30 |
| **Total** | **9** | **18** | **90** |

All content is aligned with the **CBSE 10th-grade** curriculum and bundled offline in the app assets.

---

## 🤝 Contributing

Contributions are welcome! Here are some areas that would benefit from help:

- [ ] Add more subjects (English, Hindi)
- [ ] Expand question bank (20+ questions per chapter)
- [ ] Add difficulty levels (Easy/Medium/Hard)
- [ ] Implement spaced repetition for review scheduling
- [ ] Add unit tests and instrumented tests
- [ ] Dark/Light theme toggle in settings
- [ ] Export progress reports as PDF

### Development Workflow

```bash
# Create a feature branch
git checkout -b feature/your-feature-name

# Make changes and test
./gradlew assembleDebug

# Commit and push
git commit -m "feat: description of changes"
git push origin feature/your-feature-name
```

---

## 📄 License

This project is open-source and available under the [MIT License](LICENSE).

---

## 👨‍💻 Author

**Shashank Pandey** — [@shashank1810](https://github.com/shashank1810)

---

<p align="center">
  <i>Built with 🪔 to empower every student's journey to mastery.</i>
</p>
