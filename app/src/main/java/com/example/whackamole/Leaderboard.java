package com.example.whackamole;

import java.util.ArrayList;
import java.util.Collections;

/** Session-scoped singleton that retains the five highest game results. */
public class Leaderboard {
    private static Leaderboard leaderboardInstance;
    private final ArrayList<Player> leaderboard = new ArrayList<>();
    private static final int MAX_LEADERBOARD_SIZE = 5;

    private Leaderboard() { }

    public static Leaderboard getInstance() {
        if (leaderboardInstance == null) { leaderboardInstance = new Leaderboard(); }
        return leaderboardInstance;
    }

    public void updateLeaderboard(Player newPlayer) {
        leaderboard.add(newPlayer);
        // Stable sorting preserves submission order for equal scores.
        Collections.sort(leaderboard, (first, second) ->
                Integer.compare(second.getPlayerScore(), first.getPlayerScore()));
        if (leaderboard.size() > MAX_LEADERBOARD_SIZE) {
            leaderboard.remove(leaderboard.size() - 1);
        }
    }

    public ArrayList<Player> getLeaderboard() {
        return new ArrayList<>(leaderboard);
    }
}
