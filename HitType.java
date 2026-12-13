package com.hitindicator;

public enum HitType {
    CRITICAL("CRITICAL", 0xB34DFF),   // фиолетовый по умолчанию
    SPRINT("SPRINT", 0x33D1FF),       // голубой по умолчанию
    NORMAL("NORMAL", 0x4DFF6A);       // зелёный по умолчанию

    public final String label;
    public final int defaultRgb;

    HitType(String label, int defaultRgb) {
        this.label = label;
        this.defaultRgb = defaultRgb;
    }
}
