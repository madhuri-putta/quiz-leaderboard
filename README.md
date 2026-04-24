# Quiz Leaderboard System — SRM Internship Assignment

## Problem Statement
Poll a quiz API 10 times, deduplicate events using `roundId + participant` as a unique key, aggregate scores per participant, sort by total score, and submit the leaderboard once.

## Approach

### Deduplication Strategy
The same API response data can appear multiple times across polls. A `HashSet<String>` tracks every `roundId|participant` combination seen so far. If an event's key already exists in the set, it is skipped — preventing double-counting.

**Example:**
```
Poll 0 → R1|Alice score=10  → NEW    → Add to scores
Poll 3 → R1|Alice score=10  → DUPLICATE → Skip
Final Alice total = 10 ✓ (not 20)
```

### Flow
1. Poll `/quiz/messages` 10 times (poll=0 to poll=9) with a mandatory 5-second delay between each call
2. For each event received, check if `roundId|participant` was already seen
3. If new → add to `seen` set and accumulate score in `scores` map
4. If duplicate → skip
5. Sort participants by `totalScore` descending
6. POST leaderboard to `/quiz/submit` exactly once

## Tech Stack
- Java 17
- OkHttp 4.12.0 (HTTP client)
- org.json 20240303 (JSON parsing)
- Maven (build tool)

## How to Run

### Prerequisites
- Java 17+
- Maven

### Steps
```bash
git clone https://github.com/YOUR_USERNAME/quiz-leaderboard.git
cd quiz-leaderboard
mvn compile
mvn exec:java -Dexec.mainClass="com.quiz.Main"
```

Or open in IntelliJ IDEA and run `Main.java` directly.

> Note: The program takes approximately 45–50 seconds to complete (10 polls × 5-second delay).

## Registration Number
`AP23110010504`
