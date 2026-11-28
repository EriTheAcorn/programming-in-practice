# Card guessing game

Compile and start the game from this directory:

```sh
javac -d build *.java
java -cp build Main
```

Start the application and choose **Play a game** from the menu. Each player chooses a rank, the number of matches (1–4), and a guess for how many cards will be dealt. A lower score is better.

Completed player results are appended to `game-results.csv` in the application's working directory. Keep this file to retain scores between launches. Results saved in the earlier seven-field format remain readable alongside new results. The application reports file errors rather than silently ignoring them.

Choose **View a leaderboard** to see the overall leaderboard or the leaderboard for a particular number of matches. Each shows at most five results, ordered by score; earlier saved results come first when scores tie. A player can appear more than once.

Select a displayed entry to replay its original round. Replay shows the saved choices, dealt cards and result; it does not play a new round or save another score.

Run the focused scoreboard checks with:

```sh
javac -d build *.java tests/ScoreboardTest.java
java -cp build ScoreboardTest
```
