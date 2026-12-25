package com.example.whackamole;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

/**
 * Shown when the countdown reaches zero: displays the score just achieved and
 * lets the player save it under a name and an avatar colour.
 */
public class PlayerActivity extends AppCompatActivity {

    /** Intent extra carrying the score from GameActivity. */
    public static final String EXTRA_SCORE = "com.example.whackamole.extra.SCORE";

    private TextView tv_playerscore;
    private EditText et_playername;
    private RadioGroup rg_avatar;
    private int finalScore;
    private Leaderboard leaderboardInstance;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);

        tv_playerscore = findViewById(R.id.tv_playerscore);
        et_playername = findViewById(R.id.et_playername);
        rg_avatar = findViewById(R.id.rg_avatar);

        finalScore = getIntent().getIntExtra(EXTRA_SCORE, 0);
        tv_playerscore.setText(getString(R.string.score_format, finalScore));

        leaderboardInstance = Leaderboard.getInstance();

        // Grey is preselected in the layout; this is a safety net in case the
        // checked state is lost when the Activity is recreated.
        if (rg_avatar.getCheckedRadioButtonId() == -1) {
            rg_avatar.check(R.id.rb_avatar_grey);
        }
    }

    /**
     * Saves the finished game to the leaderboard and shows it.
     *
     * @param view the "Submit" button declared with android:onClick
     */
    public void onCLickSubmit(View view) {
        String playerName = et_playername.getText().toString().trim();
        if (playerName.isEmpty()) {
            et_playername.setError(getString(R.string.error_name_required));
            et_playername.requestFocus();
            return;
        }

        Player newPlayer = new Player(playerName, getSelectedAvatar(), finalScore);
        leaderboardInstance.updateLeaderboard(newPlayer);

        startActivity(new Intent(this, LeaderboardActivity.class));
        finish();
    }

    /**
     * @return the drawable that matches the selected avatar colour
     */
    private Drawable getSelectedAvatar() {
        int selectedId = rg_avatar.getCheckedRadioButtonId();
        int drawableId;

        if (selectedId == R.id.rb_avatar_blue) {
            drawableId = R.drawable.img_blue_mole;
        } else if (selectedId == R.id.rb_avatar_orange) {
            drawableId = R.drawable.img_orange_mole;
        } else if (selectedId == R.id.rb_avatar_green) {
            drawableId = R.drawable.img_green_mole;
        } else if (selectedId == R.id.rb_avatar_purple) {
            drawableId = R.drawable.img_purple_mole;
        } else if (selectedId == R.id.rb_avatar_pink) {
            drawableId = R.drawable.img_pink_mole;
        } else {
            drawableId = R.drawable.img_grey_mole;
        }

        return ContextCompat.getDrawable(this, drawableId);
    }
}
