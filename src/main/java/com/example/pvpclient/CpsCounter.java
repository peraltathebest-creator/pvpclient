package com.example.pvpclient;

import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.Deque;

/** Counts mouse clicks per second by polling GLFW every frame (no mixin needed). */
public final class CpsCounter {
    private static final Deque<Long> LEFT = new ArrayDeque<>();
    private static final Deque<Long> RIGHT = new ArrayDeque<>();
    private static boolean leftDown, rightDown;

    private CpsCounter() {}

    /** Call once per rendered frame. Only counts clicks made in-game (no screen open). */
    public static void poll(MinecraftClient mc) {
        long window = mc.getWindow().getHandle();
        boolean l = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean r = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        boolean inGame = mc.currentScreen == null && mc.isWindowFocused();
        long now = System.currentTimeMillis();

        if (inGame && l && !leftDown) LEFT.addLast(now);
        if (inGame && r && !rightDown) RIGHT.addLast(now);
        leftDown = l;
        rightDown = r;
    }

    public static int left() { return count(LEFT); }
    public static int right() { return count(RIGHT); }

    private static int count(Deque<Long> clicks) {
        long cutoff = System.currentTimeMillis() - 1000;
        while (!clicks.isEmpty() && clicks.peekFirst() < cutoff) {
            clicks.pollFirst();
        }
        return clicks.size();
    }
            }
