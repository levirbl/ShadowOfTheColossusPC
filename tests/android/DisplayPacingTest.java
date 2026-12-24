package com.genisson.sotc;

/** Display mode choice with and without frame generation, on common phone panels. */
public final class DisplayPacingTest {
    public static void main(String[] args) {
        int[] w = {2712, 2712, 2712, 2712, 1220};
        int[] h = {1220, 1220, 1220, 1220, 2712};
        float[] hz = {120f, 90f, 60f, 144f, 60f};
        check(DisplayPacing.preferredMode(w, h, hz, 2712, 1220) == 2, "60 Hz at the same size wins");
        check(DisplayPacing.preferredMode(new int[] {1080, 1080}, new int[] {2400, 2400},
                new float[] {120f, 90f}, 1080, 2400) == 0, "120 Hz shows 60 fps evenly, 90 Hz does not");
        check(DisplayPacing.preferredMode(new int[] {1080}, new int[] {2400},
                new float[] {59.94f}, 1080, 2400) == 0, "59.94 Hz counts as 60 Hz");
        check(DisplayPacing.preferredMode(new int[] {1080}, new int[] {2400},
                new float[] {90f}, 1080, 2400) == -1, "keep the mode when none fits");
        check(DisplayPacing.preferredMode(new int[] {720}, new int[] {1600},
                new float[] {60f}, 1080, 2400) == -1, "never change the resolution");
        check(DisplayPacing.preferredMode(w, h, hz, 2712, 1220, true) == 0, "frame generation takes 120 Hz");
        check(DisplayPacing.preferredMode(w, h, hz, 2712, 1220, false) == 2, "without it 60 Hz stays");
        check(DisplayPacing.preferredMode(new int[] {1080, 1080}, new int[] {2400, 2400},
                new float[] {60f, 90f}, 1080, 2400, true) == 0, "no 120 Hz mode falls back to 60 Hz");
        System.out.println("Display pacing tests passed.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
