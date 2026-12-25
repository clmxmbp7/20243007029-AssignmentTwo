package com.example.whackamole;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Intent;
import android.os.Bundle;
import android.os.SystemClock;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.concurrent.atomic.AtomicReference;

/** Device integration checks with real Views, main-thread callbacks and a real 30-second round. */
public class GameplayChecks extends Instrumentation {
    private final StringBuilder results = new StringBuilder();
    private final int[] holes = {R.id.iv_without_mole_01, R.id.iv_without_mole_02,
            R.id.iv_without_mole_03, R.id.iv_without_mole_04, R.id.iv_without_mole_05,
            R.id.iv_without_mole_06, R.id.iv_without_mole_07, R.id.iv_without_mole_08,
            R.id.iv_without_mole_09};

    @Override
    public void onCreate(Bundle arguments) {
        super.onCreate(arguments);
        start();
    }

    @Override
    public void onStart() {
        Bundle report = new Bundle();
        try {
            checkGameplay();
            report.putString("stream", results + "\nALL GAMEPLAY CHECKS PASSED\n");
            finish(Activity.RESULT_OK, report);
        } catch (Throwable failure) {
            report.putString("stream", results + "\nFAILED: " + failure + "\n");
            finish(Activity.RESULT_CANCELED, report);
        }
    }

    private void checkGameplay() {
        Intent launch = new Intent(getTargetContext(), MainActivity.class);
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        MainActivity main = (MainActivity) startActivitySync(launch);
        ActivityMonitor gameMonitor = addMonitor(GameActivity.class.getName(), null, false);
        ActivityMonitor playerMonitor = addMonitor(PlayerActivity.class.getName(), null, false);
        ui(() -> main.findViewById(R.id.btn_play).performClick());
        GameActivity game = (GameActivity) gameMonitor.waitForActivityWithTimeout(5000);
        require(game != null, "Game screen opens");
        waitForIdleSync();
        SystemClock.sleep(150);

        ui(() -> {
            require(score(game) == 0, "New round starts at zero");
            int visible = visibleHole(game);
            require(visible >= 0, "Exactly one mole appears");
            game.findViewById(holes[(visible + 1) % holes.length]).performClick();
            require(score(game) == 0, "Empty hole does not score");
            game.findViewById(holes[visible]).performClick();
            require(score(game) == 1, "Visible mole scores one point");
            require(visibleHole(game) == -1, "Hit mole disappears immediately");
            for (int i = 0; i < 10; i++) { game.findViewById(holes[visible]).performClick(); }
            require(score(game) == 1, "Repeated taps cannot score the same appearance");
        });
        passed("Initial spawn, empty tap, hit and repeated-tap checks");

        HashSet<Integer> observedPositions = new HashSet<>();
        for (int n = 0; n < 6; n++) {
            SystemClock.sleep(1100);
            final int expectedBefore = n + 1;
            ui(() -> {
                int visible = visibleHole(game);
                require(visible >= 0, "Next timed mole appears");
                observedPositions.add(visible);
                require(score(game) == expectedBefore, "Time alone does not add points");
                game.findViewById(holes[visible]).performClick();
                require(score(game) == expectedBefore + 1, "Each new hit adds exactly one");
            });
        }
        passed("Six subsequent spawns and hits; observed positions: " + observedPositions);

        // Let an unhit mole expire. Its replacement must still be the only visible mole.
        SystemClock.sleep(2300);
        ui(() -> {
            require(visibleHole(game) >= 0, "An unhit appearance is replaced");
            require(score(game) == 7, "Missed moles do not alter score");
        });
        passed("Unhit mole replacement leaves the score unchanged");

        PlayerActivity player = (PlayerActivity) playerMonitor.waitForActivityWithTimeout(25000);
        require(player != null, "Timer opens player entry");
        waitForIdleSync();
        ActivityMonitor leaderboardMonitor = addMonitor(LeaderboardActivity.class.getName(), null, false);
        ui(() -> {
            require(((TextView) player.findViewById(R.id.tv_playerscore)).getText().toString()
                    .equals("Score: 7"), "Final score is transferred accurately");
            require(visibleHole(game) == -1, "Game end hides the final mole");
            for (int id : holes) { game.findViewById(id).performClick(); }
            require(score(game) == 7, "Ended round ignores all taps");
            ((EditText) player.findViewById(R.id.et_playername)).setText("GameplayCheck");
            ((RadioGroup) player.findViewById(R.id.rg_avatar)).check(R.id.rb_green);
            player.findViewById(R.id.btn_submit).performClick();
        });
        LeaderboardActivity board = (LeaderboardActivity) leaderboardMonitor.waitForActivityWithTimeout(5000);
        require(board != null, "Submitting opens leaderboard");
        waitForIdleSync();
        ui(() -> {
            require(((TextView) board.findViewById(R.id.tv_leaderboard_score1)).getText().toString()
                    .equals("7"), "Leaderboard displays actual game score");
            board.finish();
        });
        passed("Real timer expiry, final score transfer, submission and post-game tap checks");

        waitForIdleSync();
        // Monitors may retain the previous Activity; use fresh monitors for the next round.
        removeMonitor(gameMonitor);
        removeMonitor(playerMonitor);
        ActivityMonitor restartMonitor = addMonitor(GameActivity.class.getName(), null, false);
        ActivityMonitor cancelledPlayerMonitor = addMonitor(PlayerActivity.class.getName(), null, false);
        ui(() -> main.findViewById(R.id.btn_play).performClick());
        GameActivity restarted = (GameActivity) restartMonitor.waitForActivityWithTimeout(5000);
        require(restarted != null && restarted != game, "A fresh second round opens");
        waitForIdleSync();
        ui(() -> {
            require(score(restarted) == 0, "Second round resets score");
            require(((TextView) restarted.findViewById(R.id.tv_timer_text)).getText().toString()
                    .equals("Time: 30"), "Second round resets timer");
            restarted.finish();
        });
        waitForIdleSync();
        SystemClock.sleep(1200);
        ui(() -> {
            require(visibleHole(restarted) == -1, "Exit stops mole spawning");
            for (int id : holes) { restarted.findViewById(id).performClick(); }
            require(score(restarted) == 0, "Abandoned round ignores taps");
        });
        require(cancelledPlayerMonitor.waitForActivityWithTimeout(30000) == null,
                "Cancelled timer never opens player entry");
        passed("New-round reset and cancellation of both timer and mole callbacks");

        ui(() -> {
            Leaderboard leaderboard = Leaderboard.getInstance();
            int[] scores = {2, 20, 8, 15, 1, 25, 10};
            for (int value : scores) {
                leaderboard.updateLeaderboard(new Player("Score" + value,
                        getTargetContext().getDrawable(R.drawable.img_blue_mole), value));
            }
            ArrayList<Player> entries = leaderboard.getLeaderboard();
            int[] expected = {25, 20, 15, 10, 8};
            require(entries.size() == 5, "Leaderboard is capped at five");
            for (int i = 0; i < expected.length; i++) {
                require(entries.get(i).getPlayerScore() == expected[i], "Descending top-five order");
            }
        });
        passed("Top-five ranking with mixed scores and overflow");
        removeMonitor(restartMonitor);
        removeMonitor(cancelledPlayerMonitor);
        removeMonitor(leaderboardMonitor);
    }

    private int visibleHole(GameActivity game) {
        int found = -1;
        for (int i = 0; i < holes.length; i++) {
            ImageView image = game.findViewById(holes[i]);
            if (image.getContentDescription().toString().startsWith("Mole in hole ")) {
                require(found == -1, "At most one mole is visible");
                found = i;
            }
        }
        return found;
    }

    private int score(GameActivity game) {
        String text = ((TextView) game.findViewById(R.id.tv_score_text)).getText().toString();
        return Integer.parseInt(text.substring(text.lastIndexOf(' ') + 1));
    }

    private void ui(Runnable action) {
        AtomicReference<Throwable> error = new AtomicReference<>();
        runOnMainSync(() -> {
            try { action.run(); } catch (Throwable failure) { error.set(failure); }
        });
        if (error.get() != null) { throw new AssertionError(error.get()); }
    }

    private void require(boolean condition, String message) {
        if (!condition) { throw new AssertionError(message); }
    }

    private void passed(String message) {
        results.append("PASS: ").append(message).append('\n');
        Bundle status = new Bundle();
        status.putString("stream", "PASS: " + message + "\n");
        sendStatus(0, status);
    }
}
