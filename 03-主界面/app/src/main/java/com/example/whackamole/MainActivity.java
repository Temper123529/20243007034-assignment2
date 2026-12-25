package com.example.whackamole;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Entry screen: the Whack-a-Mole banner above the "Play Game" and
 * "Leaderboard" buttons.
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
    }

    /**
     * Starts a new round.
     *
     * @param view the "Play Game" button declared with android:onClick
     */
    public void onCLickPlay(View view) {
        startActivity(new Intent(this, GameActivity.class));
    }

    /**
     * Opens the leaderboard without playing a round.
     *
     * @param view the "Leaderboard" button declared with android:onClick
     */
    public void onCLickLeaderboard(View view) {
        startActivity(new Intent(this, LeaderboardActivity.class));
    }
}
