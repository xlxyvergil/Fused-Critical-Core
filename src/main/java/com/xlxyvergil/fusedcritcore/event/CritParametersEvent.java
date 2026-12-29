package com.xlxyvergil.fusedcritcore.event;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.eventbus.api.Event;

/**
 * Non-cancelable, synchronous pre-settlement event posted after parameters are
 * resolved and before the critical tier is calculated. Listeners can accumulate
 * changes using the current values; the original and base values never change.
 * The attacker may be null. The source is the same instance used for the hit.
 *
 * Setters ignore NaN and infinities, preserving the previous value. Original
 * values are retained verbatim. After all listeners, non-finite chance and
 * damage fall back to 0.05 and 1.5 respectively. Chance is at least 0 (1.0
 * means 100%, higher values allow multiple tiers); damage is at least 1.
 * Tier and damage overflow saturate at the largest representable int and float.
 */
public class CritParametersEvent extends Event {
    private final LivingEntity attacker;
    private final LivingEntity target;
    private final DamageSource source;
    private final double originalCritChance;
    private final double originalCritDamage;
    private final double baseCritChance;
    private double critChance;
    private double critDamage;

    /** Base chance is the attribute base value, or the default when there is no attacker. */
    public CritParametersEvent(LivingEntity attacker, LivingEntity target, DamageSource source,
                               double critChance, double critDamage, double baseCritChance) {
        this.attacker = attacker;
        this.target = target;
        this.source = source;
        this.originalCritChance = critChance;
        this.originalCritDamage = critDamage;
        this.baseCritChance = baseCritChance;
        this.critChance = critChance;
        this.critDamage = critDamage;
    }

    /** Returns null when the hit has no living attacker. */
    public LivingEntity getAttacker() { return attacker; }
    public LivingEntity getTarget() { return target; }
    public DamageSource getSource() { return source; }
    public double getOriginalCritChance() { return originalCritChance; }
    public double getOriginalCritDamage() { return originalCritDamage; }
    public double getBaseCritChance() { return baseCritChance; }
    public double getCritChance() { return critChance; }
    public double getCritDamage() { return critDamage; }

    /** Ignores non-finite values, leaving the current value unchanged. */
    public void setCritChance(double value) {
        if (Double.isFinite(value)) {
            critChance = value;
        }
    }

    /** Ignores non-finite values, leaving the current value unchanged. */
    public void setCritDamage(double value) {
        if (Double.isFinite(value)) {
            critDamage = value;
        }
    }
}
