package com.hitindicator;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.effect.StatusEffects;

/** Чистый анализ состояния игрока. Ничего не меняет и никого не атакует. */
public final class HitState {
    private HitState() {}

    public static final float READY = 0.9f;

    public static float cooldown(ClientPlayerEntity p) {
        return Math.min(1f, p.getAttackCooldownProgress(0.0f));
    }

    /** Спринт-хит: одновременно зажаты Ctrl и W. */
    public static boolean sprintKeys() {
        MinecraftClient mc = MinecraftClient.getInstance();
        return mc.options.sprintKey.isPressed() && mc.options.forwardKey.isPressed();
    }

    /** Условия ванильного крита (кроме кулдауна). Спринт крит отменяет. */
    public static boolean critConditions(ClientPlayerEntity p) {
        return !p.isOnGround()
                && p.fallDistance > 0
                && !p.isClimbing()
                && !p.isTouchingWater()
                && !p.hasStatusEffect(StatusEffects.BLINDNESS)
                && !p.hasVehicle()
                && !p.isGliding()
                && !p.getAbilities().flying
                && !p.isSprinting()
                && !sprintKeys();
    }

    /** Какой удар будет, если ударить прямо сейчас (кулдаун не учитывается). */
    public static HitType current(ClientPlayerEntity p) {
        if (critConditions(p)) return HitType.CRITICAL;
        if (sprintKeys()) return HitType.SPRINT;
        return HitType.NORMAL;
    }
}
