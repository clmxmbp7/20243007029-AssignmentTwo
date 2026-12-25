package com.example.whackamole;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

/** Main menu; remains underneath the game and leaderboard in the back stack. */
public class MainActivity extends Activity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        ScreenInsets.apply(this);
    }

    public void onClickPlay(View view) { onClickPlay(); }
    public void onClickPlay() {
        startActivity(new Intent(this, GameActivity.class));
    }

    public void onClickLeaderboard(View view) { onClickLeaderboard(); }
    public void onClickLeaderboard() {
        startActivity(new Intent(this, LeaderboardActivity.class));
    }
}
