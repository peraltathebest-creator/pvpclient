package com.example.pvpclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;

public final class Hud {
    private static final int PRESSED_BG = 0xB0FFFFFF;
    private static final int IDLE_BG = 0x80000000;
    private static final int PRESSED_FG = 0xFF000000;
    private static final int IDLE_FG = 0xFFFFFFFF;

    private Hud() {}

    public static void render(DrawContext ctx, RenderTickCounter tickCounter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        CpsCounter.poll(mc);
        if (!PvpClient.hudEnabled || mc.options.hudHidden) return;

        renderInfo(ctx, mc);
        renderKeystrokes(ctx, mc);
    }

    private static void renderInfo(DrawContext ctx, MinecraftClient mc) {
        TextRenderer font = mc.textRenderer;
        String[] lines = {
                "FPS: " + mc.getCurrentFps(),
                "CPS: " + CpsCounter.left() + " | " + CpsCounter.right(),
                "Ping: " + ping(mc) + " ms",
                String.format("XYZ: %.0f %.0f %.0f", mc.player.getX(), mc.player.getY(), mc.player.getZ())
        };

        int x = 6, y = 6, width = 0;
        for (String s : lines) width = Math.max(width, font.getWidth(s));

        ctx.fill(x - 3, y - 3, x + width + 3, y + lines.length * 11 + 1, 0x70000000);
        for (String s : lines) {
            ctx.drawTextWithShadow(font, s, x, y, 0xFFFFFFFF);
            y += 11;
        }
    }

    private static int ping(MinecraftClient mc) {
        if (mc.getNetworkHandler() == null) return 0;
        PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
        return entry == null ? 0 : entry.getLatency();
    }

    private static void renderKeystrokes(DrawContext ctx, MinecraftClient mc) {
        int size = 22, gap = 2;
        int x = 8;
        int y = mc.getWindow().getScaledHeight() - 100;
        var o = mc.options;

        key(ctx, mc, x + size + gap, y, size, size, "W", o.forwardKey.isPressed());
        int row2 = y + size + gap;
        key(ctx, mc, x, row2, size, size, "A", o.leftKey.isPressed());
        key(ctx, mc, x + size + gap, row2, size, size, "S", o.backKey.isPressed());
        key(ctx, mc, x + 2 * (size + gap), row2, size, size, "D", o.rightKey.isPressed());

        int row3 = row2 + size + gap;
        int half = (3 * size + 2 * gap - gap) / 2;
        key(ctx, mc, x, row3, half, size, "LMB " + CpsCounter.left(), o.attackKey.isPressed());
        key(ctx, mc, x + half + gap, row3, half, size, "RMB " + CpsCounter.right(), o.useKey.isPressed());

        int row4 = row3 + size + gap;
        key(ctx, mc, x, row4, 3 * size + 2 * gap, 14, "SPACE", o.jumpKey.isPressed());
    }

    private static void key(DrawContext ctx, MinecraftClient mc, int x, int y, int w, int h,
                            String label, boolean pressed) {
        ctx.fill(x, y, x + w, y + h, pressed ? PRESSED_BG : IDLE_BG);
        int textY = y + (h - 8) / 2;
        ctx.drawCenteredTextWithShadow(mc.textRenderer, label, x + w / 2, textY,
                pressed ? PRESSED_FG : IDLE_FG);
    }
            }
