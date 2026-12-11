package com.example.pvpclient;

/** Every toggle shown in the menu, grouped by tab. */
public enum Module {
    FPS("FPS counter", Category.HUD, true),
    CPS("CPS counter", Category.HUD, true),
    PING("Ping", Category.HUD, true),
    COORDS("Coordinates", Category.HUD, true),
    DIRECTION("Facing direction", Category.HUD, true),
    KEYSTROKES("Keystrokes", Category.HUD, true),

    ARMOR("Armor HUD", Category.COMBAT, true),
    DURABILITY("Durability %", Category.COMBAT, true),
    ARMOR_HORIZONTAL("Armor horizontal", Category.COMBAT, false),
    POTIONS("Potion effects", Category.COMBAT, true),
    ITEMS("Item counter", Category.COMBAT, true),

    BACKGROUND("Panel background", Category.SETTINGS, true);

    public enum Category {
        HUD("HUD"), COMBAT("Combat"), SETTINGS("Settings");
        public final String label;
        Category(String label) { this.label = label; }
    }

    public final String label;
    public final Category category;
    public boolean enabled;

    Module(String label, Category category, boolean defaultEnabled) {
        this.label = label;
        this.category = category;
        this.enabled = defaultEnabled;
    }
}
