package com.example.whackamole;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.CountDownTimer;
import android.widget.ImageView;
import android.widget.TextView;
import java.util.ArrayList;

/** Controls the timed round. Mole spawning and scoring are the next milestone. */
public class GameLogic {
    public static final String EXTRA_FINAL_SCORE = "com.example.whackamole.FINAL_SCORE";
    private static final long GAME_DURATION = 30000L;
    private int currentScore;
    private int timeRemaining;
    private CountDownTimer gameTimer;
    private final TextView scoreTextView;
    private final TextView timerTextView;
    private boolean isGameRunning;
    private final Context context;

    public GameLogic(Context context, ArrayList<ImageView> moleViews,
                     TextView scoreText, TextView timerText) {
        this.context = context;
        scoreTextView = scoreText;
        timerTextView = timerText;
    }

    public void startGame() {
        stopGame();
        currentScore = 0;
        timeRemaining = (int) (GAME_DURATION / 1000);
        isGameRunning = true;
        scoreTextView.setText(context.getString(R.string.score_format, currentScore));
        timerTextView.setText(context.getString(R.string.time_format, timeRemaining));
        startTimer();
    }

    public void startTimer() {
        gameTimer = new CountDownTimer(GAME_DURATION, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeRemaining = (int) ((millisUntilFinished + 999) / 1000);
                timerTextView.setText(context.getString(R.string.time_format, timeRemaining));
            }

            @Override
            public void onFinish() {
                if (!isGameRunning) { return; }
                stopGame();
                timerTextView.setText(context.getString(R.string.time_format, 0));
                Intent intent = new Intent(context, PlayerActivity.class);
                intent.putExtra(EXTRA_FINAL_SCORE, currentScore);
                context.startActivity(intent);
                // Return from the player screen must reach the menu, not an expired round.
                ((Activity) context).finish();
            }
        }.start();
    }

    public void stopGame() {
        isGameRunning = false;
        if (gameTimer != null) { gameTimer.cancel(); gameTimer = null; }
    }
}
