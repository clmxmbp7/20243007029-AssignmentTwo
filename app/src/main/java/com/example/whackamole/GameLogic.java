package com.example.whackamole;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.ImageView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Random;

/** Runs the round on the main thread so spawning, scoring and expiry cannot overlap. */
public class GameLogic {
    public static final String EXTRA_FINAL_SCORE = "com.example.whackamole.FINAL_SCORE";
    private static final long GAME_DURATION = 30000L;
    private static final long MOLE_DISPLAY_TIME = 1000L;
    private int currentScore;
    private int timeRemaining;
    private int currentMoleIndex = -1;
    private final Handler moleHandler = new Handler(Looper.getMainLooper());
    private Runnable moleRunnable;
    private CountDownTimer gameTimer;
    private final Random random = new Random();
    private final ArrayList<Mole> moles = new ArrayList<>();
    private final TextView scoreTextView;
    private final TextView timerTextView;
    private boolean isGameRunning;
    private final Context context;
    private long roundEndsAt;

    public GameLogic(Context context, ArrayList<ImageView> moleViews,
                     TextView scoreText, TextView timerText) {
        if (moleViews.size() != 9) {
            throw new IllegalArgumentException("A game requires exactly nine mole holes");
        }
        this.context = context;
        scoreTextView = scoreText;
        timerTextView = timerText;
        for (int i = 0; i < moleViews.size(); i++) {
            Mole mole = new Mole(i, moleViews.get(i));
            moles.add(mole);
            mole.getImageView().setOnClickListener(view -> {
                if (!isGameRunning || SystemClock.elapsedRealtime() >= roundEndsAt
                        || !mole.isVisible() || mole.getIndex() != currentMoleIndex) {
                    return;
                }
                // Consume the mole immediately: another tap cannot score the same appearance.
                hideMole();
                currentScore++;
                updateScoreText();
            });
        }
    }

    public void startGame() {
        stopGame();
        currentScore = 0;
        timeRemaining = (int) (GAME_DURATION / 1000);
        isGameRunning = true;
        roundEndsAt = SystemClock.elapsedRealtime() + GAME_DURATION;
        updateScoreText();
        timerTextView.setText(context.getString(R.string.time_format, timeRemaining));
        startTimer();
        startMoleLoop();
    }

    public void startTimer() {
        if (gameTimer != null) { gameTimer.cancel(); }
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
                timeRemaining = 0;
                timerTextView.setText(context.getString(R.string.time_format, timeRemaining));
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
        stopMoleLoop();
        hideMole();
    }

    private void startMoleLoop() {
        stopMoleLoop();
        moleRunnable = new Runnable() {
            @Override
            public void run() {
                if (!isGameRunning || SystemClock.elapsedRealtime() >= roundEndsAt) { return; }
                hideMole();
                showMole(random.nextInt(moles.size()));
                moleHandler.postDelayed(this, MOLE_DISPLAY_TIME);
            }
        };
        moleHandler.post(moleRunnable);
    }

    private void stopMoleLoop() {
        if (moleRunnable != null) {
            moleHandler.removeCallbacks(moleRunnable);
            moleRunnable = null;
        }
    }

    private void showMole(int index) {
        currentMoleIndex = index;
        moles.get(index).setVisible(true);
    }

    private void hideMole() {
        if (currentMoleIndex != -1) {
            moles.get(currentMoleIndex).setVisible(false);
            currentMoleIndex = -1;
        }
    }

    private void updateScoreText() {
        scoreTextView.setText(context.getString(R.string.score_format, currentScore));
    }
}
