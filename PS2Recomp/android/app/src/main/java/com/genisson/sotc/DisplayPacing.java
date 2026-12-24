package com.genisson.sotc;

/** Chooses the display refresh rate for the game window. */
final class DisplayPacing {
    /** The game presents at most 60 pictures a second. */
    static final float GAME_HZ = 60f;
    /** Frame generation shows one more picture between two game pictures. */
    static final float GENERATED_HZ = 120f;

    private DisplayPacing() { }

    static float targetHz(boolean frameGeneration) {
        return frameGeneration ? GENERATED_HZ : GAME_HZ;
    }

    /**
     * The mode for frame generation, or the usual 60 Hz choice when it is off
     * or the display has no mode that fits the generated pictures.
     */
    static int preferredMode(int[] widths, int[] heights, float[] rates, int currentWidth, int currentHeight,
                             boolean frameGeneration) {
        int mode = frameGeneration
                ? modeFor(GENERATED_HZ, widths, heights, rates, currentWidth, currentHeight) : -1;
        return mode >= 0 ? mode : preferredMode(widths, heights, rates, currentWidth, currentHeight);
    }

    /**
     * Returns the index of the mode to request: the current resolution at the
     * lowest refresh rate that still shows every game picture (60 Hz or an
     * exact multiple of it), or -1 to keep the current mode.
     */
    static int preferredMode(int[] widths, int[] heights, float[] rates, int currentWidth, int currentHeight) {
        return modeFor(GAME_HZ, widths, heights, rates, currentWidth, currentHeight);
    }

    private static int modeFor(float hz, int[] widths, int[] heights, float[] rates,
                               int currentWidth, int currentHeight) {
        int best = -1;
        for (int i = 0; i < rates.length; ++i) {
            if (widths[i] != currentWidth || heights[i] != currentHeight) continue;
            float rate = rates[i];
            if (rate < hz - 1f) continue;
            float multiple = rate / hz;
            if (Math.abs(multiple - Math.round(multiple)) > .05f) continue;
            if (best < 0 || rate < rates[best]) best = i;
        }
        return best;
    }
}
