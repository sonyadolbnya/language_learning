# Foreign Words Trainer

A desktop app for learning foreign vocabulary with spaced repetition (the Leitner system). It works offline, needs no account, and keeps all data in a local SQLite file.

![Java 21](https://img.shields.io/badge/Java-21-orange)
![Swing](https://img.shields.io/badge/UI-Swing%20%2B%20FlatLaf-blue)
![SQLite](https://img.shields.io/badge/Database-SQLite-003B57)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36)
![JUnit 5](https://img.shields.io/badge/Tests-JUnit%205-25A162)
![Tests](https://img.shields.io/badge/tests-128%20passing-brightgreen)

<p align="center">
  <img src="assets/screenshots/home.png" width="800" alt="Home screen">
</p>

**Contents:** [Features](#features) · [Screenshots](#screenshots) · [How it works](#how-it-works) · [Getting started](#getting-started) · [Project structure](#project-structure) · [Tech stack](#tech-stack) · [Testing](#testing)

## Features

**Vocabulary**
- 180 words in 6 directions (30 words each): Daily life & food, Travel, Entertainment, Science & tech, Work & business, Sports & health.
- 3 levels per direction (Beginner, Intermediate, Advanced), 10 words per level.
- Every word is translated into 5 languages: English, Ukrainian, French, Spanish, German. Pick any native and learned language from these five (they must differ).

**Training**
- 10 exercises per session, in 6 modes: Flashcards, Quiz, Typing, True or false, Build the word, and Mixed.
- Leitner boxes track each word. Progress is stored separately for every language you learn.
- The next level of a direction unlocks when you have learned 8 of the 10 words of the current one.

**Motivation**
- 11 trophies, a daily streak, and a "Level unlocked" notice.
- Statistics: new, in progress and learned words, accuracy, a 7-day chart, and progress per direction.

**Application**
- Interface in Ukrainian or English, switchable in the profile.
- First run wizard with input validation.
- macOS-style light theme (FlatLaf), sidebar navigation, rounded cards, icons drawn in code.
- Demo mode with a ready-made profile and study history.

## Screenshots

### First run wizard

<table>
  <tr>
    <td align="center"><img src="assets/screenshots/wizard-language.png" width="380" alt="Wizard: interface language step"><br><sub>Interface language</sub></td>
    <td align="center"><img src="assets/screenshots/wizard-directions.png" width="380" alt="Wizard: directions step"><br><sub>Directions</sub></td>
  </tr>
</table>

### Training modes

<table>
  <tr>
    <td align="center"><img src="assets/screenshots/mode-chooser.png" width="280" alt="Mode chooser"><br><sub>Choose a mode</sub></td>
    <td align="center"><img src="assets/screenshots/flashcards.png" width="280" alt="Flashcards"><br><sub>Flashcards</sub></td>
    <td align="center"><img src="assets/screenshots/quiz.png" width="280" alt="Quiz"><br><sub>Quiz</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="assets/screenshots/typing.png" width="280" alt="Typing"><br><sub>Typing</sub></td>
    <td align="center"><img src="assets/screenshots/true-or-false.png" width="280" alt="True or false"><br><sub>True or false</sub></td>
    <td align="center"><img src="assets/screenshots/build-the-word.png" width="280" alt="Build the word"><br><sub>Build the word</sub></td>
  </tr>
</table>

### Results and rewards

<table>
  <tr>
    <td align="center"><img src="assets/screenshots/session-result.png" width="280" alt="Session result"><br><sub>Session result</sub></td>
    <td align="center"><img src="assets/screenshots/new-trophy.png" width="280" alt="New trophy"><br><sub>New trophy</sub></td>
  </tr>
</table>

<p align="center">
  <img src="assets/screenshots/trophies.png" width="640" alt="Trophies"><br>
  <sub>Trophies</sub>
</p>

### Statistics and profile

<table>
  <tr>
    <td align="center"><img src="assets/screenshots/statistics.png" width="440" alt="Statistics"><br><sub>Statistics</sub></td>
    <td align="center"><img src="assets/screenshots/profile.png" width="440" alt="Profile"><br><sub>Profile</sub></td>
  </tr>
</table>

## How it works

### Leitner system

Each word has a box from 0 to 3, kept per learned language. A correct answer moves the word up one box (up to 3). A wrong answer sends it back to box 0. A word counts as learned when it reaches box 3, which takes 3 correct answers in a row.

| Box | Meaning |
|---|---|
| 0 | New, or answered wrong last time |
| 1 | One correct answer in a row |
| 2 | Two correct answers in a row |
| 3 | Learned |

### Word selection

A session has 10 words. They are picked in this order, and the final list is shuffled:

1. Up to 8 not yet learned words of the current level.
2. Not yet learned words of lower levels.
3. The remaining not yet learned words of the current level.
4. Learned words, for review.

Inside each step, words are sorted by box (lowest first), then by the time of the last review (never reviewed first).

### Levels

Each direction starts at Beginner. When 8 of the 10 words of the current level are learned, the next level opens and a "Level unlocked" dialog appears.

### Answer checking

- **Flashcards:** you see the word, flip the card, and rate yourself with "I know it" or "I don't know".
- **Quiz:** pick the right translation from 4 options.
- **Typing:** type the translation. Case and extra spaces are ignored. Leading articles are optional (`der/die/das`, `le/la/les/l'`, `el/la/los/las`, `the/to`). Diacritics are ignored too, except for Ukrainian, where letters such as `й` and `ї` must be exact.
- **True or false:** decide whether a shown translation is correct.
- **Build the word:** assemble the translation from shuffled letters.
- **Mixed:** a random mode for each exercise.

### Trophies

| Trophy | Condition |
|---|---|
| First step | Finish your first training |
| 10 words | Learn 10 words |
| 50 words | Learn 50 words |
| 100 words | Learn 100 words |
| Flawless | Finish a training with 10 out of 10 |
| 3-day streak | Study 3 days in a row |
| 7-day streak | Study 7 days in a row |
| Level up | Unlock level 2 or higher in any direction |
| Topic master | Learn all 30 words of one direction |
| Erudite | Practice words from all 6 directions |
| Polyglot | Finish trainings in two different languages you study |

### First run wizard

Five steps: interface language, name and age, languages, directions, and a final check. Each step is validated: the name must not be empty (40 characters at most), the age must be from 6 to 99, the native and learned languages must differ, and at least one direction must be selected.

### Profile

You can change the name, age, interface language, and the native and learned languages at any time. Switches choose your main directions (shown on the home screen). The other directions stay available as optional ones.

## Getting started

### Requirements

- JDK 21
- Maven 3.9 or newer (only needed to build)

### Build and run

```
mvn package
java -jar target/word-learning.jar
```

The build produces a single executable jar with all dependencies inside.

### Demo mode

```
java -jar target/word-learning.jar --demo
```

If there is no profile yet, the database is filled with a demo profile (Ukrainian speaker learning English, with Travel and Entertainment as main directions), partial progress in three levels, and several days of training history with a few trophies.

### Where the data is stored

The database is the file `data/words.db`. The `data` folder is created in the current working directory of the application. To start from scratch (and see the wizard again), close the app and delete the `data/` folder.

## Project structure

Base package: `com.wordlearning` (91 Java files).

```
src/main/java/com/wordlearning
├── Main.java, AppContext.java
├── model
│   ├── exercise
│   └── trophy
├── dao
├── service
└── ui
src/main/resources
├── data/words.csv
├── i18n/messages_en.properties, messages_uk.properties
└── schema.sql
```

| Package | Purpose |
|---|---|
| `com.wordlearning` | `Main` (entry point) and `AppContext` (wires DAOs and services) |
| `model` | Entities: word, profile, progress, training session, languages, directions, levels |
| `model.exercise` | The abstract `Exercise` with 5 subclasses, `ExerciseFactory`, `TextNormalizer` |
| `model.trophy` | The abstract `Trophy` with 8 subclasses and `TrophyCatalog` |
| `dao` | SQLite access (all SQL lives here) and the CSV word import |
| `service` | Profile, levels, Leitner learning, trophies, statistics, demo data, app events |
| `ui` | Swing windows, sidebar, panels, the FlatLaf theme (`Theme`), and interface texts (`I18n`) |

Dependencies point only downward, and `ui` never imports `dao`:

```mermaid
flowchart TD
    ui["ui (Swing)"] --> service
    service --> dao
    dao --> model
    service --> model
    ui --> model
    dao --> sqlite[("SQLite")]
```

Design notes:

- **Observer:** `AppEvents` and `AppListener` let the UI refresh when data changes.
- **Factory:** `ExerciseFactory` builds exercises, `ExerciseViewFactory` builds their views.
- **DAO:** one class per table group, with parameterized queries and `PRAGMA foreign_keys = ON`.
- **Polymorphism:** `Exercise.check()` and `Trophy.isEarned()` are implemented by each subclass.
- **Database:** 9 tables (see `schema.sql`). The bundled word list in `words.csv` is imported on first start.

## Tech stack

| Component | Version |
|---|---|
| Java | 21 |
| Swing + FlatLaf (`FlatMacLightLaf`) | 3.8 |
| sqlite-jdbc | 3.55.0.0 |
| JUnit Jupiter | 5.14.5 |
| Maven (with the shade plugin) | 3.9+ |

## Testing

```
mvn test
```

There are 128 tests in 30 test classes. Database tests use in-memory SQLite, and time-dependent logic uses a fixed `Clock`.

| Group | Tests |
|---|---|
| `dao` | 20 |
| `model` | 38 |
| `service` | 42 |
| `ui` | 27 |
| `AppContext` | 1 |

## About

Educational project (OOP course work in Java).
