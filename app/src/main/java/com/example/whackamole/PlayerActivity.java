package com.example.whackamole;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

/** Collects the player information for a completed round. */
public class PlayerActivity extends Activity {
    private TextView tv_playerscore;
    private EditText et_playername;
    private RadioGroup rg_avatar;
    private int finalScore;
    private Leaderboard leaderboardInstance;
    private boolean submitted;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);
        ScreenInsets.apply(this);
        tv_playerscore = findViewById(R.id.tv_playerscore);
        et_playername = findViewById(R.id.et_playername);
        rg_avatar = findViewById(R.id.rg_avatar);
        finalScore = getIntent().getIntExtra(GameLogic.EXTRA_FINAL_SCORE, 0);
        leaderboardInstance = Leaderboard.getInstance();
        tv_playerscore.setText(getString(R.string.score_format, finalScore));
    }

    public void onclickSubmit(View view) {
        if (submitted) { return; }
        String name = et_playername.getText().toString().trim();
        if (name.isEmpty()) {
            et_playername.setError(getString(R.string.name_required));
            et_playername.requestFocus();
            return;
        }
        int selected = rg_avatar.getCheckedRadioButtonId();
        if (selected == -1) {
            Toast.makeText(this, R.string.avatar_required, Toast.LENGTH_SHORT).show();
            return;
        }
        int avatar;
        if (selected == R.id.rb_blue) { avatar = R.drawable.img_blue_mole; }
        else if (selected == R.id.rb_orange) { avatar = R.drawable.img_orange_mole; }
        else if (selected == R.id.rb_green) { avatar = R.drawable.img_green_mole; }
        else if (selected == R.id.rb_purple) { avatar = R.drawable.img_purple_mole; }
        else if (selected == R.id.rb_pink) { avatar = R.drawable.img_pink_mole; }
        else { avatar = R.drawable.img_grey_mole; }
        submitted = true;
        view.setEnabled(false);
        // Load via application context so the singleton does not retain this Activity.
        leaderboardInstance.updateLeaderboard(new Player(name,
                getApplicationContext().getDrawable(avatar), finalScore));
        startActivity(new Intent(this, LeaderboardActivity.class));
        finish();
    }
}
