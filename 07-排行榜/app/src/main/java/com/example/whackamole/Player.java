package com.example.whackamole;

import android.graphics.drawable.Drawable;

/**
 * A single leaderboard entry: the name the player typed in, the mole avatar
 * they picked and the score they just achieved.
 *
 * <p>Instances are immutable, which keeps the shared leaderboard safe to read
 * from any Activity. See Appendix D of the assignment specification.</p>
 */
public class Player {

    private String playerName;
    private Drawable playerAvatar;
    private int playerScore;

    /**
     * @param name   the player's name, already trimmed and non-empty
     * @param avatar the drawable of the chosen avatar colour
     * @param score  the score achieved in the finished game
     */
    public Player(String name, Drawable avatar, int score) {
        this.playerName = name;
        this.playerAvatar = avatar;
        this.playerScore = score;
    }

    public String getPlayerName() {
        return playerName;
    }

    public Drawable getPlayerAvatar() {
        return playerAvatar;
    }

    public int getPlayerScore() {
        return playerScore;
    }
}
