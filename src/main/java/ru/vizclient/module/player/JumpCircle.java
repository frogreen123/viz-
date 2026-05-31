package ru.vizclient.module.player;

import ru.vizclient.module.Category;
import ru.vizclient.module.Module;
import java.util.ArrayList;
import java.util.List;

public class JumpCircle extends Module {
    public static final List<Circle> circles = new ArrayList<>();

    public JumpCircle() {
        super("JumpCircle", "Красивые расширяющиеся круги под ногами при прыжке", Category.PLAYER);
    }

    public static void onLocalPlayerJump(double x, double y, double z) {
        circles.add(new Circle(x, y, z));
    }

    public static class Circle {
        public double x, y, z;
        public float progress = 0;

        public Circle(double x, double y, double z) {
            this.x = x; this.y = y; this.z = z;
        }
    }
}