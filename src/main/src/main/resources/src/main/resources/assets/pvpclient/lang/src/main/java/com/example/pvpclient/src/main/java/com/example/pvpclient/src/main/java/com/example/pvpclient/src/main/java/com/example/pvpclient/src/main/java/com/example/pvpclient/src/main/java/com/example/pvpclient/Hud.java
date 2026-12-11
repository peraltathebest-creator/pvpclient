package com.example.pvpclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.Direction;

import java.util.ArrayList;
import java.util.List;

public final class Hud {
    private static final int PRESSED_BG = 0xB0FFFFFF;
    private static final int IDLE_BG = 0x80000000;
    private static final int PRESSED_FG = 0xFF000000;
    private static final int IDLE_FG = 0xFFFFFFFF;
    private static final int PANEL_BG = 0x70000000;

    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND
    };

    private static final Item[] COUNTED = {
            Items.TOTEM_OF_UNDYING, Items.END_CRYSTAL, Items.GOLDEN_APPLE, Items.ENDER_PEARL
    };
    private static final ItemStack[] COUNTED_STACKS = new ItemStack[COUNTED.length];

    private Hud() {}

    public static void render(DrawContext ctx, RenderTickCounter tickCounter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        CpsCounter.poll(mc);
        if (!PvpClient.hudEnabled || mc.options.hudHidden) return;

        renderInfo(ctx, mc);
        if (Module.KEYSTROKES.enabled) renderKeystrokes(ctx, mc);
        if (Module.ARMOR.enabled) renderArmor(ctx, mc);
        if (Module.POTIONS.enabled) renderPotions(ctx, mc);
        if (Module.ITEMS.enabled) renderItemCounter(ctx, mc);
    }

    // ---------------------------------------------------------------- info panel

    private static void renderInfo(DrawContext ctx, MinecraftClient mc) {
        TextRenderer font = mc.textRenderer;
        List<String[]> lines = new ArrayList<>(); // {label, value}
        if (Module.FPS.enabled) lines.add(new String[]{"FPS: ", String.valueOf(mc.getCurrentFps())});
        if (Module.CPS.enabled) lines.add(new String[]{"CPS: ", CpsCounter.left() + " | " + CpsCounter.right()});
        if (Module.PING.enabled) lines.add(new String[]{"Ping: ", ping(mc) + " ms"});
        if (Module.COORDS.enabled) {
            lines.add(new String[]{"XYZ: ", String.format("%.0f %.0f %.0f",
                    mc.player.getX(), mc.player.getY(), mc.player.getZ())});
        }
        if (Module.DIRECTION.enabled) lines.add(new String[]{"Facing: ", facing(mc)});
        if (lines.isEmpty()) return;

        int x = 6, y = 6, width = 0;
        for (String[] l : lines) width = Math.max(width, font.getWidth(l[0] + l[1]));

        if (Module.BACKGROUND.enabled) {
            ctx.fill(x - 3, y - 3, x + width + 3, y + lines.size() * 11 + 1, PANEL_BG);
            ctx.fill(x - 3, y - 3, x - 1, y + lines.size() * 11 + 1, Config.accent());
        }
        for (String[] l : lines) {
            ctx.drawTextWithShadow(font, l[0], x, y, Config.accent());
            ctx.drawTextWithShadow(font, l[1], x + font.getWidth(l[0]), y, 0xFFFFFFFF);
            y += 11;
        }
    }

    private static String facing(MinecraftClient mc) {
        Direction d = mc.player.getHorizontalFacing();
        String n = d.asString();
        return Character.toUpperCase(n.charAt(0)) + n.substring(1);
    }

    private static int ping(MinecraftClient mc) {
        if (mc.getNetworkHandler() == null) return 0;
        PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
        return entry == null ? 0 : entry.getLatency();
    }

    // ---------------------------------------------------------------- armor HUD

    private static void renderArmor(DrawContext ctx, MinecraftClient mc) {
        TextRenderer font = mc.textRenderer;
        int sw = mc.getWindow().getScaledWidth();
        int sh = mc.getWindow().getScaledHeight();
        boolean horizontal = Module.ARMOR_HORIZONTAL.enabled;

        List<ItemStack> stacks = new ArrayList<>();
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack s = mc.player.getEquippedStack(slot);
            if (!s.isEmpty()) stacks.add(s);
        }
        if (stacks.isEmpty()) return;

        if (horizontal) {
            int cell = 24;
            int x = sw / 2 - (stacks.size() * cell) / 2;
            int y = 6;
            for (ItemStack s : stacks) {
                if (Module.BACKGROUND.enabled) ctx.fill(x - 1, y - 1, x + cell - 3, y + 17 + 10, PANEL_BG);
                ctx.drawItem(s, x, y);
                if (Module.DURABILITY.enabled && s.isDamageable()) {
                    String t = durabilityPercent(s) + "%";
                    ctx.drawTextWithShadow(font, t, x + 8 - font.getWidth(t) / 2, y + 18, s.getItemBarColor() | 0xFF000000);
                }
                x += cell;
            }
        } else {
            int x = sw - 22;
            int y = sh / 2 - (stacks.size() * 18) / 2;
            for (ItemStack s : stacks) {
                String t = Module.DURABILITY.enabled && s.isDamageable() ? durabilityPercent(s) + "%" : "";
                int tw = font.getWidth(t);
                if (Module.BACKGROUND.enabled) ctx.fill(x - tw - 5, y - 1, x + 18, y + 17, PANEL_BG);
                ctx.drawItem(s, x, y);
                if (!t.isEmpty()) {
                    ctx.drawTextWithShadow(font, t, x - tw - 2, y + 4, s.getItemBarColor() | 0xFF000000);
                }
                y += 18;
            }
        }
    }

    private static int durabilityPercent(ItemStack s) {
        int max = s.getMaxDamage();
        if (max <= 0) return 100;
        return Math.max(0, Math.round((max - s.getDamage()) * 100f / max));
    }

    // ---------------------------------------------------------------- potion effects

    private static void renderPotions(DrawContext ctx, MinecraftClient mc) {
        TextRenderer font = mc.textRenderer;
        var effects = mc.player.getStatusEffects();
        if (effects.isEmpty()) return;

        int sw = mc.getWindow().getScaledWidth();
        int y = 6;
        for (StatusEffectInstance e : effects) {
            var type = e.getEffectType().value();
            String name = type.getName().getString() + " " + (e.getAmplifier() + 1);
            String time = e.isInfinite() ? "**:**" : formatTicks(e.getDuration());
            int nameW = font.getWidth(name);
            int timeW = font.getWidth(time);
            int w = Math.max(nameW, timeW);
            int x = sw - 6 - w;

            boolean harmful = type.getCategory() == StatusEffectCategory.HARMFUL;
            int nameColor = harmful ? 0xFFFF5555 : 0xFF55FF55;
            int timeColor = (!e.isInfinite() && e.getDuration() < 200) ? 0xFFFFAA00 : 0xFFFFFFFF;

            if (Module.BACKGROUND.enabled) {
                ctx.fill(x - 3, y - 2, sw - 3, y + 20, PANEL_BG);
                ctx.fill(sw - 5, y - 2, sw - 3, y + 20, nameColor);
            }
            ctx.drawTextWithShadow(font, name, sw - 9 - nameW, y, nameColor);
            ctx.drawTextWithShadow(font, time, sw - 9 - timeW, y + 10, timeColor);
            y += 24;
        }
    }

    private static String formatTicks(int ticks) {
        int total = ticks / 20;
        return String.format("%d:%02d", total / 60, total % 60);
    }

    // ---------------------------------------------------------------- item counter

    private static void renderItemCounter(DrawContext ctx, MinecraftClient mc) {
        TextRenderer font = mc.textRenderer;
        int sh = mc.getWindow().getScaledHeight();
        int x = 8;
        int y = sh - 100 - 22; // sits just above the keystrokes block

        var inv = mc.player.getInventory();
        for (int i = 0; i < COUNTED.length; i++) {
            if (COUNTED_STACKS[i] == null) COUNTED_STACKS[i] = new ItemStack(COUNTED[i]);
            int count = 0;
            for (int s = 0; s < inv.size(); s++) {
                ItemStack st = inv.getStack(s);
                if (st.isOf(COUNTED[i])) count += st.getCount();
            }
            int cx = x + i * 36;
            if (Module.BACKGROUND.enabled) ctx.fill(cx - 1, y - 1, cx + 33, y + 17, PANEL_BG);
            ctx.drawItem(COUNTED_STACKS[i], cx, y);
            ctx.drawTextWithShadow(font, "x" + count, cx + 18, y + 4, count == 0 ? 0xFFFF5555 : 0xFFFFFFFF);
        }
    }

    // ---------------------------------------------------------------- keystrokes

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
