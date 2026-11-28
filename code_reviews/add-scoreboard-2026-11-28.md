# Local branch review: add-scoreboard

---

## 🚦 Verdict

| | |
|---|---|
| **Status** | 🟢 Green |
| **Summary** | The scoreboard feature is cohesive and broadly readable, with clear beginner-style classes and straightforward console flows. |
| **Large-diff mode** | No |
| **Coverage confidence** | Complete |
| **Coverage note** | Reviewed the complete 429-line diff across 21 changed files. |
| **Branch** | `add-scoreboard` → `origin/main` |
| **Date** | 2026-11-28 |

---

## 📋 Change summary

This branch adds a saved-results scoreboard to the card guessing game. It introduces an application menu, CSV persistence, leaderboard filtering and replay, and carries the dealt deck through `GameResult` so saved rounds can be reproduced.

The implementation remains understandable overall: each class has a simple responsibility, menu handling is direct, and persistence errors are reported rather than silently ignored.

---

## 🔍 Findings

### 🔴 High

No high severity findings.

### 🟡 Medium

No medium severity findings.

### 🔵 Nitpick

- The branch is leaving generated IntelliJ and Java class output visible in the working tree. The review context shows `.class` files and IDE metadata under `out/production/`. Add `/out/` to the `.gitignore` so these student project build artifacts are not accidentally committed. This is not a correctness issue, but it keeps the repository cleaner.
- The `ResultStore` CSV parser is much more custom and complex than the rest of the codebase. It is defensible for supporting legacy seven-field rows and quoted player names, but shorter helper methods such as `parseCards` would make the file easier for a university student to follow. This is primarily a readability concern.
- A few formatting inconsistencies remain, such as `if(numberOfMatchesToSearchFor == 0){` and the comment `//tries to load the store` in [Application.java](/Users/erinwilkinson/Desktop/programming-in-practice/Application.java). Consistent spacing and capitalization would better match the otherwise simple style.

---

## 🗂 Files reviewed

<details>
<summary><strong>21 files changed</strong></summary>

| File | Stat |
|---|---|
| `.gitignore` | +3 |
| `.idea/vcs.xml` | 1 deletion |
| `Application.java` | +44 |
| `ConsoleInput.java` | +75 |
| `Deck.java` | +5 |
| `GameResult.java` | +46/-3 |
| `Leaderboard.java` | +14 |
| `Main.java` | +13/-12 |
| `README.md` | +23 |
| `ResultStore.java` | +146 |
| `Round.java` | +36/-34 |
| `ScoreCalculator.java` | +4/-4 |
| `out/production/programming-in-practice/.idea/vcs.xml` | 1 deletion |
| `out/production/programming-in-practice/ConsoleInput.class` | binary |
| `out/production/programming-in-practice/Deck.class` | binary |
| `out/production/programming-in-practice/GameResult.class` | binary |
| `out/production/programming-in-practice/Main.class` | binary |
| `out/production/programming-in-practice/PlayGame.class` | binary |
| `out/production/programming-in-practice/Round.class` | binary |
| `out/production/programming-in-practice/ScoreCalculator.class` | binary |

</details>

---

## 🔬 Review scope

| | |
|---|---|
| **Feature branch** | `add-scoreboard` |
| **Base branch** | `origin/main` |
| **Merge base** | `c2164420d3c9d850bb8604339547c5973624257a` |
| **Head commit** | `3144d1bffca887a203c44693a33fac4c650e2b75` |
| **Compared refs** | `origin/main...3144d1bffca887a203c44693a33fac4c650e2b75` |
