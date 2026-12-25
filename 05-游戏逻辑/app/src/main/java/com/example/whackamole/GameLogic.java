package com.example.whackamole;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Random;

/**
 * Drives one 30 second round of Whack-a-Mole.
 *
 * <p>The class owns both timers used by the game:</p>
 * <ul>
 *     <li>a {@link Handler} loop that pops a mole out of a random hole every
 *     {@link #MOLE_DISPLAY_TIME} milliseconds (Appendix E, snippet 1);</li>
 *     <li>a {@link CountDownTimer} that runs the round for
 *     {@link #GAME_DURATION} milliseconds and then ends it (Appendix E,
 *     snippet 2).</li>
 * </ul>
 *
 * <p>All game state lives here so that GameActivity stays a thin view layer.
 * See Appendix D of the assignment specification.</p>
 */
public class GameLogic {

    /** How long one mole stays out of its hole, in milliseconds. */
    private long MOLE_DISPLAY_TIME = 800;
    /** How long a round lasts, in milliseconds. */
    private long GAME_DURATION = 30000;

    private int currentScore;
    private int timeRemaining;
    private int currentMoleIndex;

    private Handler moleHandler;
    private Runnable moleRunnable;
    private CountDownTimer gameTimer;
    private Random random;

    private ArrayList<Mole> moles;
    private TextView scoreText;
    private TextView timerText;
    private boolean isGameRunning;
    private Context context;

    /**
     * @param context   the Activity that owns the board, used to update the UI
     *                  and to start PlayerActivity when the round ends
     * @param moleViews the nine hole ImageViews, in board order
     * @param scoreText the TextView that shows the score
     * @param timerText the TextView that shows the time left
     */
    public GameLogic(Context context, ArrayList<ImageView> moleViews,
                     TextView scoreText, TextView timerText) {
        this.context = context;
        this.scoreText = scoreText;
        this.timerText = timerText;
        this.random = new Random();
        this.moleHandler = new Handler(Looper.getMainLooper());
        this.moles = new ArrayList<>();
        this.currentMoleIndex = -1;

        for (int i = 0; i < moleViews.size(); i++) {
            final Mole mole = new Mole(i, moleViews.get(i));
            moles.add(mole);
            mole.getImageView().setOnClickListener(view -> onMoleTapped(mole));
        }
        updateScoreText();
    }

    /**
     * Resets the score and the clock, then starts both the countdown and the
     * mole loop. Called once from GameActivity.onCreate().
     */
    public void startGame() {
        currentScore = 0;
        timeRemaining = (int) (GAME_DURATION / 1000);
        currentMoleIndex = -1;
        isGameRunning = true;
        updateScoreText();
        timerText.setText(context.getString(R.string.time_format, timeRemaining));
        startTimer();
        startMoleLoop();
    }

    /**
     * Starts the 30 second countdown. The text updates once per second and the
     * round ends in onFinish().
     */
    public void startTimer() {
        gameTimer = new CountDownTimer(GAME_DURATION, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeRemaining = (int) (millisUntilFinished / 1000);
                timerText.setText(context.getString(R.string.time_format, timeRemaining));
            }

            @Override
            public void onFinish() {
                timeRemaining = 0;
                timerText.setText(context.getString(R.string.time_format, 0));
                endGame();
            }
        };
        gameTimer.start();
    }

    /**
     * Starts the repeating mole loop. Each pass hides the previous mole, shows
     * a new one and re-posts itself, which keeps the UI thread free because the
     * work is scheduled on a Handler instead of a sleeping thread.
     */
    public void startMoleLoop() {
        moleRunnable = new Runnable() {
            @Override
            public void run() {
                if (!isGameRunning) {
                    return;
                }
                hideMole();
                showMole(nextMoleIndex());
                moleHandler.postDelayed(this, MOLE_DISPLAY_TIME);
            }
        };
        moleHandler.post(moleRunnable);
    }

    /** Removes every pending pass of the mole loop. */
    public void stopMoleLoop() {
        if (moleHandler != null && moleRunnable != null) {
            moleHandler.removeCallbacks(moleRunnable);
        }
    }

    /**
     * Pops the mole out of one hole.
     *
     * @param index the hole to use, 0 to 8; out of range values are ignored
     */
    public void showMole(int index) {
        if (index < 0 || index >= moles.size()) {
            return;
        }
        Mole mole = moles.get(index);
        mole.getImageView().setImageResource(R.drawable.img_with_mole);
        mole.setVisible(true);
        currentMoleIndex = index;
    }

    /** Puts the mole that is currently up back into its hole, if any. */
    public void hideMole() {
        if (currentMoleIndex < 0) {
            return;
        }
        Mole mole = moles.get(currentMoleIndex);
        mole.getImageView().setImageResource(R.drawable.img_without_mole);
        mole.setVisible(false);
        currentMoleIndex = -1;
    }

    /** Refreshes the score TextView from the current score. */
    public void updateScoreText() {
        scoreText.setText(context.getString(R.string.score_format, currentScore));
    }

    /**
     * Cancels both timers. Called from GameActivity.onDestroy() so that a round
     * cannot keep ticking (or start a new Activity) after the screen is gone.
     */
    public void stopTimer() {
        isGameRunning = false;
        stopMoleLoop();
        if (gameTimer != null) {
            gameTimer.cancel();
            gameTimer = null;
        }
    }

    /**
     * Picks a random hole, never the one the mole is already in, so the game
     * cannot look like it has frozen.
     */
    private int nextMoleIndex() {
        int index = random.nextInt(moles.size());
        while (moles.size() > 1 && index == currentMoleIndex) {
            index = random.nextInt(moles.size());
        }
        return index;
    }

    /**
     * Scores a tap on a hole. Taps on an empty hole (or taps after the mole has
     * already been hit) are ignored, which stops the score from being farmed by
     * tapping one hole repeatedly.
     */
    private void onMoleTapped(Mole mole) {
        if (!isGameRunning || !mole.isVisible()) {
            return;
        }
        currentScore++;
        updateScoreText();
        mole.getImageView().setImageResource(R.drawable.img_without_mole);
        mole.setVisible(false);
        if (mole.getIndex() == currentMoleIndex) {
            currentMoleIndex = -1;
        }
    }

    /**
     * Ends the round: stops the loop, passes the score to PlayerActivity and
     * closes GameActivity so the back button never returns to a dead board.
     */
    private void endGame() {
        isGameRunning = false;
        hideMole();
        stopMoleLoop();

        Intent intent = new Intent(context, PlayerActivity.class);
        intent.putExtra(PlayerActivity.EXTRA_SCORE, currentScore);
        context.startActivity(intent);

        if (context instanceof Activity) {
            ((Activity) context).finish();
        }
    }
}
