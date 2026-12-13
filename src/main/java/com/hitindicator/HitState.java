package com.hitindicator;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.effect.StatusEffects;

/** Чистый анализ состояния игрока. Ничего не меняет и никого не атакует. */
public final class HitState {
    private HitState() {}

    /** Порог готовности, как в ваниле: крит и спринт-нокбэк требуют cooldown > 0.9. */
    public static final float READY = 0.9f;

    public static float cooldown(ClientPlayerEntity p) {
        return Math.min(1f, p.getAttackCooldownProgress(0.0f));
    }

    public static boolean cooldownReady(ClientPlayerEntity p) {
        return cooldown(p) > READY;
    }

    /** Условия ванильного крита (кроме кулдауна). Спринт крит запрещает. */
    public static boolean critConditions(ClientPlayerEntity p) {
        return !p.isOnGround()
                && p.fallDistance > 0
                && !p.isClimbing()
                && !p.isTouchingWater()
                && !p.hasStatusEffect(StatusEffects.BLINDNESS)
                && !p.hasVehicle()
                && !p.isGliding()
                && !p.getAbilities().flying
                && !p.isSprinting();
    }

    /** Какой удар доступен прямо сейчас; null — кулдаун ещё не восстановился. */
    public static HitType current(ClientPlayerEntity p) {
        if (!cooldownReady(p)) return null;
        if (critConditions(p)) return HitType.CRITICAL;
        if (p.isSprinting()) return HitType.SPRINT; // sprint включается зажатым Ctrl
        return HitType.NORMAL;
    }
}
