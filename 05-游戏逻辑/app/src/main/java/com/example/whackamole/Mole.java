package com.example.whackamole;

import android.widget.ImageView;

/**
 * One of the nine mole holes on the game board.
 *
 * <p>A mole owns the {@link ImageView} that draws its hole, so the game logic can
 * swap between the empty-hole and mole artwork without knowing about layout IDs.
 * See Appendix D of the assignment specification.</p>
 */
public class Mole {

    private int index;
    private ImageView imageView;
    private boolean isVisible;

    /**
     * @param index     position of the hole on the board, 0 to 8
     * @param imageView the view that draws this hole
     */
    public Mole(int index, ImageView imageView) {
        this.index = index;
        this.imageView = imageView;
        this.isVisible = false;
    }

    public int getIndex() {
        return index;
    }

    public ImageView getImageView() {
        return imageView;
    }

    public boolean isVisible() {
        return isVisible;
    }

    public void setVisible(boolean visible) {
        this.isVisible = visible;
    }
}
