package com.example.whackamole;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

/**
 * Shows the top five scores, highest first. The five rows exist in the layout
 * (Appendix A); this Activity fills the ones the leaderboard has data for and
 * hides the rest.
 */
public class LeaderboardActivity extends AppCompatActivity {

    private static final int ROW_COUNT = 5;

    private final int[] rowIds = {
            R.id.ll_leaderboard_row1, R.id.ll_leaderboard_row2, R.id.ll_leaderboard_row3,
            R.id.ll_leaderboard_row4, R.id.ll_leaderboard_row5
    };
    private final int[] avatarIds = {
            R.id.iv_leaderboard_avatar1, R.id.iv_leaderboard_avatar2, R.id.iv_leaderboard_avatar3,
            R.id.iv_leaderboard_avatar4, R.id.iv_leaderboard_avatar5
    };
    private final int[] nameIds = {
            R.id.tv_leaderboard_name1, R.id.tv_leaderboard_name2, R.id.tv_leaderboard_name3,
            R.id.tv_leaderboard_name4, R.id.tv_leaderboard_name5
    };
    private final int[] scoreIds = {
            R.id.tv_leaderboard_score1, R.id.tv_leaderboard_score2, R.id.tv_leaderboard_score3,
            R.id.tv_leaderboard_score4, R.id.tv_leaderboard_score5
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);

        ArrayList<Player> players = Leaderboard.getInstance().getLeaderboard();

        for (int position = 0; position < ROW_COUNT; position++) {
            if (position < players.size()) {
                bindRow(position, players.get(position));
            } else {
                findViewById(rowIds[position]).setVisibility(View.GONE);
            }
        }
    }

    /**
     * Fills one row with a player's avatar, name and score.
     *
     * @param position row index, 0 based
     * @param player   the entry to show in that row
     */
    private void bindRow(int position, Player player) {
        ImageView avatarView = findViewById(avatarIds[position]);
        TextView nameView = findViewById(nameIds[position]);
        TextView scoreView = findViewById(scoreIds[position]);

        avatarView.setImageDrawable(player.getPlayerAvatar());
        nameView.setText(getString(R.string.leaderboard_name_format, player.getPlayerName()));
        scoreView.setText(String.valueOf(player.getPlayerScore()));
    }
}
