package com.example.whackamole;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import java.util.ArrayList;

/** Displays up to five results using the assignment's fixed XML rows. */
public class LeaderboardActivity extends Activity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);
        ScreenInsets.apply(this);
        int[] rows = {R.id.leaderboard_row1, R.id.leaderboard_row2, R.id.leaderboard_row3,
                R.id.leaderboard_row4, R.id.leaderboard_row5};
        int[] avatars = {R.id.iv_leaderboard_avatar1, R.id.iv_leaderboard_avatar2,
                R.id.iv_leaderboard_avatar3, R.id.iv_leaderboard_avatar4, R.id.iv_leaderboard_avatar5};
        int[] names = {R.id.tv_leaderboard_name1, R.id.tv_leaderboard_name2,
                R.id.tv_leaderboard_name3, R.id.tv_leaderboard_name4, R.id.tv_leaderboard_name5};
        int[] scores = {R.id.tv_leaderboard_score1, R.id.tv_leaderboard_score2,
                R.id.tv_leaderboard_score3, R.id.tv_leaderboard_score4, R.id.tv_leaderboard_score5};
        ArrayList<Player> players = Leaderboard.getInstance().getLeaderboard();
        for (int i = 0; i < players.size(); i++) {
            Player player = players.get(i);
            findViewById(rows[i]).setVisibility(View.VISIBLE);
            ImageView avatar = findViewById(avatars[i]);
            avatar.setImageDrawable(player.getPlayerAvatar());
            avatar.setContentDescription(getString(R.string.avatar_description, player.getPlayerName()));
            ((TextView) findViewById(names[i])).setText(getString(R.string.player_scored, player.getPlayerName()));
            ((TextView) findViewById(scores[i])).setText(String.valueOf(player.getPlayerScore()));
        }
    }
}
