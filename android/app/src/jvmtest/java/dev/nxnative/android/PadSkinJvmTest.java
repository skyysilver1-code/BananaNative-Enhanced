package dev.nxnative.android;

/** PadSkin's mapping; prints every picture it names, then "ok" (test_android_peanuts_pad.py checks each is in the assets) */
public final class PadSkinJvmTest {
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
    public static void main(String[] args) {
        check(PadSkin.style(-1) == PadSkin.DEFAULT && PadSkin.style(9) == PadSkin.DEFAULT, "unknown styles fall back");
        check(PadSkin.button(PadSkin.DEFAULT, "a", false) == null, "default draws vectors");
        // by position: right (A) is Xbox B / Circle, bottom (B) Xbox A / Cross
        check(PadSkin.button(PadSkin.XBOX, "a", false).equals("padskin/xbox/b.png"), "xbox east");
        check(PadSkin.button(PadSkin.XBOX, "b", true).equals("padskin/xbox/a_pressed.png"), "xbox south pressed");
        check(PadSkin.button(PadSkin.PLAYSTATION, "x", false).equals("padskin/playstation/triangle.png"), "ps north");
        check(PadSkin.button(PadSkin.PLAYSTATION, "y", false).equals("padskin/playstation/square.png"), "ps west");
        check(PadSkin.button(PadSkin.PLAYSTATION, "zr", false).equals("padskin/playstation/r2.png"), "ps r2");
        check(PadSkin.button(PadSkin.XBOX, "minus", false).equals("padskin/xbox/back.png"), "xbox back");
        check(PadSkin.button(PadSkin.XBOX_CLASSIC, "plus", true).equals("padskin/xbox_classic/start_pressed.png"), "classic start");
        check(PadSkin.button(PadSkin.XBOX_CLASSIC, "a", false).equals("padskin/xbox/b.png"), "classic face buttons are xbox's");
        check(PadSkin.aspect(PadSkin.XBOX, "zl") == 2f && PadSkin.aspect(PadSkin.PLAYSTATION, "plus") == 2.5f && PadSkin.aspect(PadSkin.XBOX, "plus") == 1f, "aspects");
        check(PadSkin.dpadFull(false, false, false, false).endsWith("/neutral.png"), "neutral");
        check(PadSkin.dpadFull(true, true, false, false).endsWith("/up_right.png"), "diagonal");
        check(PadSkin.dpadFull(true, false, true, true).endsWith("/left.png"), "opposites cancel");
        check(PadSkin.dpadArm(3, true).equals("padskin/dpad/left_pressed.png"), "arm");
        check(PadSkin.button(PadSkin.SWITCH2, "a", false).equals("padskin/switch2/a.png"), "switch 2 shows its own letters");
        check(PadSkin.button(PadSkin.SWITCH2, "zr", true).equals("padskin/switch2/zr_pressed.png"), "switch 2 zr pressed");
        check(PadSkin.aspect(PadSkin.SWITCH2, "l") == 2f && PadSkin.aspect(PadSkin.SWITCH2, "minus") == 1f, "switch 2 aspects");
        check(PadSkin.style(5) == PadSkin.DEFAULT, "past the last style");
        for (String p : PadSkin.all()) System.out.println(p);
        System.out.println("ok");
    }
}
