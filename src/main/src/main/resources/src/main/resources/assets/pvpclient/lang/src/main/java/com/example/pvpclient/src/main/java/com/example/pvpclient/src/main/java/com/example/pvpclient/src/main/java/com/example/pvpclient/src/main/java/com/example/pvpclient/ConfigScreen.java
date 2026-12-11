package com.example.pvpclient;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/**
 * Purple module menu (default key: Right Shift).
 * Buttons are vanilla ButtonWidgets (so clicks work on any 1.21.x input API);
 * we simply paint our own purple look on top of them.
 */
public class ConfigScreen extends Screen {
    private static final int PW = 280, PH = 196;

    // purple palette
    private static final int BORDER = 0xFFB47CFF;
    private static final int BODY = 0xF0240B3F;
    private static final int HEADER = 0xFF6A1FB8;
    private static final int BTN_OFF = 0xFF3A1665;
    private static final int BTN_HOVER = 0xFF55298F;
    private static final int BTN_ON = 0xFF8A2BE2;
    private static final int BTN_ON_HOVER = 0xFFA24DF5;

    private record Entry(ButtonWidget button, Supplier<String> label, BooleanSupplier on) {}

    private final Screen parent;
    private final List<Entry> entries = new ArrayList<>();
    private Module.Category tab = Module.Category.HUD;
    private boolean rebuild = true;

    public ConfigScreen(Screen parent) {
        super(Text.literal("PvP Client"));
        this.parent = parent;
    }

    private int px() { return (width - PW) / 2; }
    private int py() { return (height - PH) / 2; }

    @Override
    protected void init() {
        rebuild = true;
    }

    private void build() {
        clearChildren();
        entries.clear();
        int px = px(), py = py();

        // tabs
        Module.Category[] cats = Module.Category.values();
        int tabW = (PW - 20 - 4 * (cats.length - 1)) / cats.length;
        for (int i = 0; i < cats.length; i++) {
            Module.Category c = cats[i];
            add(px + 10 + i * (tabW + 4), py + 30, tabW, 18,
                    () -> c.label, () -> tab == c,
                    () -> { tab = c; rebuild = true; });
        }

        // module buttons, two columns
        int colW = (PW - 24) / 2;
        int i = 0;
        for (Module m : Module.values()) {
            if (m.category != tab) continue;
            add(px + 10 + (i % 2) * (colW + 4), py + 56 + (i / 2) * 24, colW, 20,
                    () -> m.label, () -> m.enabled,
                    () -> { m.enabled = !m.enabled; Config.save(); });
            i++;
        }

        // extra controls on the settings tab
        if (tab == Module.Category.SETTINGS) {
            add(px + 10 + (i % 2) * (colW + 4), py + 56 + (i / 2) * 24, colW, 20,
                    () -> "Color: " + Config.ACCENT_NAMES[Config.accentIndex], () -> true,
                    () -> {
                        Config.accentIndex = (Config.accentIndex + 1) % Config.ACCENTS.length;
                        Config.save();
                    });
            i++;
            add(px + 10 + (i % 2) * (colW + 4), py + 56 + (i / 2) * 24, colW, 20,
                    () -> "Master HUD", () -> PvpClient.hudEnabled,
                    () -> { PvpClient.hudEnabled = !PvpClient.hudEnabled; Config.save(); });
        }
    }

    private void add(int x, int y, int w, int h, Supplier<String> label, BooleanSupplier on, Runnable action) {
        ButtonWidget b = ButtonWidget.builder(Text.empty(), btn -> action.run())
                .dimensions(x, y, w, h).build();
        addDrawableChild(b);
        entries.add(new Entry(b, label, on));
    }

    /** Panel background, drawn behind the buttons. */
    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.renderBackground(ctx, mouseX, mouseY, delta);
        int px = px(), py = py();
        // border + body
        ctx.fill(px - 2, py - 2, px + PW + 2, py + PH + 2, BORDER);
        ctx.fill(px, py, px + PW, py + PH, BODY);
        // header
        ctx.fill(px, py, px + PW, py + 24, HEADER);
        ctx.drawTextWithShadow(textRenderer, "PvP Client", px + 10, py + 8, 0xFFFFFFFF);
        String ver = "v1.1.0";
        ctx.drawTextWithShadow(textRenderer, ver, px + PW - 10 - textRenderer.getWidth(ver), py + 8, 0xFFD9BFFF);
        // footer
        ctx.drawCenteredTextWithShadow(textRenderer, "Click a module to turn it on / off",
                px + PW / 2, py + PH - 14, 0xFFB79BDB);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        if (rebuild) {
            rebuild = false;
            build();
        }
        super.render(ctx, mouseX, mouseY, delta); // vanilla buttons (hidden under our paint below)

        for (Entry e : entries) {
            ButtonWidget b = e.button();
            int x = b.getX(), y = b.getY(), w = b.getWidth(), h = b.getHeight();
            boolean on = e.on().getAsBoolean();
            boolean hover = b.isHovered();
            int bg = on ? (hover ? BTN_ON_HOVER : BTN_ON) : (hover ? BTN_HOVER : BTN_OFF);
            ctx.fill(x, y, x + w, y + h, bg);
            // thin outline
            int ol = on ? 0xFFD9BFFF : 0xFF6B3FA8;
            ctx.fill(x, y, x + w, y + 1, ol);
            ctx.fill(x, y + h - 1, x + w, y + h, ol);
            ctx.fill(x, y, x + 1, y + h, ol);
            ctx.fill(x + w - 1, y, x + w, y + h, ol);

            String text = e.label().get();
            ctx.drawCenteredTextWithShadow(textRenderer, text, x + w / 2, y + (h - 8) / 2,
                    on ? 0xFFFFFFFF : 0xFFC9B3E6);
        }
    }

    @Override
    public void close() {
        Config.save();
        client.setScreen(parent);
    }
}
