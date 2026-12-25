package com.example.whackamole;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

/**
 * The top five scores for the session, ordered from highest to lowest.
 *
 * <p><b>Design pattern: Singleton.</b> PlayerActivity writes the finished game
 * into the leaderboard and LeaderboardActivity reads it back, so the two
 * Activities have to share exactly one collection. A single lazily created
 * instance (see {@link #getInstance()}) provides that shared state without
 * passing a Parcelable list through an Intent. See Appendix D of the
 * assignment specification.</p>
 */
public class Leaderboard {

    private static Leaderboard leaderboardInstance;

    private ArrayList<Player> leaderboard;
    private int MAX_LEADERBOARD_SIZE = 5;

    /** Comparator that orders players from the highest score to the lowest. */
    private static final Comparator<Player> BY_SCORE_DESCENDING = new Comparator<Player>() {
        @Override
        public int compare(Player first, Player second) {
            return Integer.compare(second.getPlayerScore(), first.getPlayerScore());
        }
    };

    private Leaderboard() {
        leaderboard = new ArrayList<>();
    }

    /**
     * @return the one and only leaderboard, created on first use
     */
    public static Leaderboard getInstance() {
        if (leaderboardInstance == null) {
            leaderboardInstance = new Leaderboard();
        }
        return leaderboardInstance;
    }

    /**
     * Adds a finished game to the leaderboard, then re-sorts it and drops any
     * entry that no longer fits in the top five.
     *
     * @param newPlayer the player who has just submitted a score
     */
    public void updateLeaderboard(Player newPlayer) {
        if (newPlayer == null) {
            return;
        }
        leaderboard.add(newPlayer);
        Collections.sort(leaderboard, BY_SCORE_DESCENDING);
        while (leaderboard.size() > MAX_LEADERBOARD_SIZE) {
            leaderboard.remove(leaderboard.size() - 1);
        }
    }

    /**
     * @return the live list of up to five players, highest score first
     */
    public ArrayList<Player> getLeaderboard() {
        return leaderboard;
    }
}
