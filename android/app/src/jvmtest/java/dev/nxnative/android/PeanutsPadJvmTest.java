package dev.nxnative.android;

public final class PeanutsPadJvmTest {
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
    private static void near(float got, float expected) {
        check(Math.abs(got - expected) < 0.0001f, got + " != " + expected);
    }
    public static void main(String[] args) {
        int[] kinds = {1, 1, 0, 2}, sticks = {0, 1, 0, 0}, owned = {-1, -1};
        int[] modes = {StickFloat.FLOATING, StickFloat.FLOATING};
        float[] x = {120, 850, 230, 65}, y = {260, 270, 260, 410}, r = {50, 50, 25, 40};
        check(StickFloat.pick(4, kinds, sticks, x, y, r, owned, 150, 215, modes, 500) == 0, "left floats");
        check(StickFloat.pick(4, kinds, sticks, x, y, r, owned, 770, 320, modes, 500) == 1, "right floats");
        check(StickFloat.pick(4, kinds, sticks, x, y, r, owned, 230, 260, modes, 500) == -1, "button priority");
        check(StickFloat.pick(4, kinds, sticks, x, y, r, owned, 65, 390, modes, 500) == -1, "D-pad priority");
        check(StickFloat.pick(4, kinds, sticks, x, y, r, owned, 500, 20, modes, 500) == -1, "outside zones");
        owned[0] = 7;
        check(StickFloat.pick(4, kinds, sticks, x, y, r, owned, 150, 215, modes, 500) == -1, "one pointer per stick");
        check(StickFloat.pick(4, kinds, sticks, x, y, r, owned, 770, 320, modes, 500) == 1, "simultaneous second stick");
        owned[0] = -1;
        modes[0] = StickFloat.FIXED;
        check(StickFloat.pick(4, kinds, sticks, x, y, r, owned, 120, 260, modes, 500) == -1, "fixed goes to host untouched");
        modes[0] = StickFloat.HIDDEN;
        check(StickFloat.pick(4, kinds, sticks, x, y, r, owned, 400, 20, modes, 500) == 0, "hidden side");
        check(StickFloat.mode(-1) == StickFloat.FIXED && StickFloat.mode(99) == StickFloat.FIXED, "invalid settings");
        near(StickFloat.mappedX(0, 200, 200, 1000), -2f);
        near(StickFloat.mappedX(1, 800, 850, 1000), -3.95f);
        near(StickFloat.mappedY(250, 300, 280, 500), 0.46f);
        for (int[] dims: new int[][] {{1920,1080}, {1280,720}, {1080,1920}, {2400,1080}}) {
            float[] dx = new float[15], dy = new float[15], dr = new float[15];
            float unit = dims[1] / 380f;
            float[] radii={25,25,25,25,17,17,60,50,17,25,25,25,25,54,17};
            for(int i=0;i<15;i++) dr[i]=radii[i]*unit;
            PadDefaults.place(dims[0],dims[1],dims[1],15,dx,dy,dr);
            for(int i=0;i<15;i++) check(Float.isFinite(dx[i]) && Float.isFinite(dy[i]) && dx[i]-dr[i]>=-0.001f && dy[i]-dr[i]>=-0.001f &&
                    dx[i]+dr[i]<=dims[0]+0.001f && dy[i]+dr[i]<=dims[1]+0.001f,"control in bounds "+i);
        }
        System.out.println("ok");
    }
}
