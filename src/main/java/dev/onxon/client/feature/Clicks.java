package dev.onxon.client.feature;

import net.minecraft.client.MinecraftClient;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Left and right click counter for the CPS display. Tracks press edges on the
 * attack and use keys each client tick, so it needs no mixins. Must only be
 * called from the client thread.
 */
public final class Clicks {
    private static final long WINDOW_MS = 1000L;
    private static final Deque<Long> LEFT = new ArrayDeque<>();
    private static final Deque<Long> RIGHT = new ArrayDeque<>();
    private static boolean leftWasDown;
    private static boolean rightWasDown;

    private Clicks() {}

    public static void tick(MinecraftClient client) {
        if (client.options == null) return;
        boolean leftDown = client.options.attackKey.isPressed();
        boolean rightDown = client.options.useKey.isPressed();
        long now = System.currentTimeMillis();
        if (leftDown && !leftWasDown) LEFT.addLast(now);
        if (rightDown && !rightWasDown) RIGHT.addLast(now);
        leftWasDown = leftDown;
        rightWasDown = rightDown;
        prune(LEFT, now);
        prune(RIGHT, now);
    }

    public static int leftCps() {
        return LEFT.size();
    }

    public static int rightCps() {
        return RIGHT.size();
    }

    private static void prune(Deque<Long> deque, long now) {
        while (!deque.isEmpty() && now - deque.peekFirst() > WINDOW_MS) {
            deque.removeFirst();
        }
    }
}
