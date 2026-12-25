package com.example.whackamole;

import android.app.Activity;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import java.util.ArrayList;

/** Binds the game screen to its controller. */
public class GameActivity extends Activity {
    private GameLogic gameLogic;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);
        ScreenInsets.apply(this);
        int[] ids = {R.id.iv_without_mole_01, R.id.iv_without_mole_02, R.id.iv_without_mole_03,
                R.id.iv_without_mole_04, R.id.iv_without_mole_05, R.id.iv_without_mole_06,
                R.id.iv_without_mole_07, R.id.iv_without_mole_08, R.id.iv_without_mole_09};
        ArrayList<ImageView> moleViews = new ArrayList<>();
        for (int i = 0; i < ids.length; i++) {
            ImageView image = findViewById(ids[i]);
            image.setContentDescription(getString(R.string.mole_hole, i + 1));
            moleViews.add(image);
        }
        TextView score = findViewById(R.id.tv_score_text);
        TextView timer = findViewById(R.id.tv_timer_text);
        gameLogic = new GameLogic(this, moleViews, score, timer);
        gameLogic.startGame();
    }

    @Override
    protected void onStop() {
        super.onStop();
        // Abandon an interrupted round so its timer cannot open a screen in the background.
        if (gameLogic != null) { gameLogic.stopGame(); }
        if (!isFinishing()) { finish(); }
    }

    @Override
    protected void onDestroy() {
        if (gameLogic != null) { gameLogic.stopGame(); }
        super.onDestroy();
    }
}
