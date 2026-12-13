package com.hitindicator;

public enum HitType {
    CRITICAL("CRITICAL", 0xB34DFF),   // фиолетовый
    SPRINT("SPRINT", 0x33D1FF),       // голубой
    NORMAL("NORMAL", 0x4DFF6A);       // зелёный

    public final String label;
    public final int rgb;

    HitType(String label, int rgb) {
        this.label = label;
        this.rgb = rgb;
    }
}
