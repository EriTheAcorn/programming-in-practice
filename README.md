# Card guessing game

Compile and start the game from this directory:

```sh
javac -d build *.java
java -cp build Main
```

Start the application and choose **Play a game** from the menu. Each player chooses a rank, the number of matches (2–4), and a guess for how many cards will be dealt. A lower score is better.

Choose **How to play** from the main menu for the rules. Enter `B` to go back, or to exit from the main menu. During player-count and name setup, `B` cancels the game; cancellation is not available once turns begin. `B` is reserved and cannot be used as a player name.

Enter `Computer` as a player name (case-insensitive) to play that round automatically. The computer randomly selects a rank and 2–4 matches, then randomly guesses within a range near the expected number of cards: 11–31 for 2 matches, 22–42 for 3, or 32–52 for 4. Its choices and score are displayed and saved like those of other players.

Completed games are saved to `game-results.csv` in the application's working directory, after every player has finished. An interrupted game is not saved. Keep this file to retain scores between launches. The CSV format has changed; start with a new results file rather than one from an earlier version. The application reports file errors rather than silently ignoring them.

Choose **View achievements** and enter a player name to see badges and progress. Names are matched case-insensitively, and human players in the same game must use different names. People using the same name share progress, even across games; changing a name starts separate progress. Computer players cannot earn badges but can prevent a human player from winning.

Badges recognize an exact prediction, playing 1, 5, 10 and 20 games, and being the sole winner of multiplayer games with each match count (2, 3 and 4). Ties and single-player games do not count as wins. New badges are announced after the game. Replays do not count.

Games count toward achievements only after they have been saved successfully. If saving fails, the application reports it and does not award achievements for that game.

Choose **View a leaderboard** to see the leaderboard for 2, 3 or 4 matches. Each shows at most five results, ordered by score; earlier saved results come first when scores tie. A player can appear more than once. Enter `B` on a leaderboard to choose another, or on the selection screen to return to the menu.

Select a displayed entry to replay its original round. Replay shows the saved choices, dealt cards and result; it does not play a new round or save another score.

After each game, the application asks whether to replay the game. Selecting yes replays every player's original choices and round, including the dealt cards and final score.

Run the unit tests with:

```sh
mvn test
```
