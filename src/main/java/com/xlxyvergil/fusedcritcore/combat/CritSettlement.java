package com.xlxyvergil.fusedcritcore.combat;

import com.xlxyvergil.fusedcritcore.FusedCritCore;
import com.xlxyvergil.fusedcritcore.attribute.CoreAttributes;
import com.xlxyvergil.fusedcritcore.event.CritParametersEvent;
import com.xlxyvergil.fusedcritcore.event.CritSettledEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

// 暴击结算（1.21.1 用 LivingIncomingDamageEvent，等价 1.20.1 的 LivingHurtEvent）：
// Warframe 分级 —— tier = floor(crit_chance)，小数部分以概率升一级，
// 倍率 = 1 + tier x (crit_damage - 1)。暴击参数固定读核心自有属性，与归一化目标解耦。
@EventBusSubscriber(modid = FusedCritCore.MODID)
public final class CritSettlement {

    // 无来源实体（环境伤害）时使用的默认暴击判定参数
    public static final double DEFAULT_CRIT_CHANCE = 0.05D;
    public static final double DEFAULT_CRIT_DAMAGE = 1.5D;

    // 没有经过核心结算时 consumeTier 的返回值
    public static final int TIER_UNKNOWN = -1;

    // 核心刚结算过的每一击的档位，宿主在伤害事件里按 (DamageSource 实例, 目标) 取走。
    // 核心在 HIGH 结算、宿主在 LOWEST 取用，同线程同一调用栈，不需要加锁。
    private static final List<Pending> PENDING = new ArrayList<>();

    // 上一次登记所在的刻，用于清掉「结算后伤害被取消、等不到伤害事件」的残留
    private static long pendingTick = Long.MIN_VALUE;

    private CritSettlement() {}

    // 取走某一次命中的暴击档位；source 必须是同一次命中的那个 DamageSource 实例。
    // 返回 TIER_UNKNOWN 表示这一击不是核心结算的（例如伤害在核心之后被改过、或事件被取消）。
    public static int consumeTier(DamageSource source, int targetId) {
        for (Iterator<Pending> it = PENDING.iterator(); it.hasNext(); ) {
            Pending pending = it.next();
            if (pending.source() == source && pending.targetId() == targetId) {
                it.remove();
                return pending.tier();
            }
        }
        return TIER_UNKNOWN;
    }

    // 登记一次结算结果，留给宿主在伤害事件里取用
    private static void remember(LivingEntity target, DamageSource source, int tier) {
        long tick = target.level().getGameTime();
        if (tick != pendingTick) {
            PENDING.clear();
            pendingTick = tick;
        }
        PENDING.add(new Pending(source, target.getId(), tier));
    }

    // 一次登记的档位：DamageSource 实例即「这一次命中」的身份，targetId 用于同源多目标（横扫、AoE）
    private record Pending(DamageSource source, int targetId, int tier) {}

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        double[] params = resolveParams(event);
        if (params == null) {
            return;
        }

        LivingEntity target = event.getEntity();
        LivingEntity attacker = event.getSource().getEntity() instanceof LivingEntity a ? a : null;

        CritParametersEvent parameters = new CritParametersEvent(attacker, target, event.getSource(),
                params[0], params[1], params[2]);
        NeoForge.EVENT_BUS.post(parameters);
        // Non-finite current inputs fall back to defaults after listeners have had a chance to repair them.
        double chance = Double.isFinite(parameters.getCritChance()) ? parameters.getCritChance() : DEFAULT_CRIT_CHANCE;
        double damage = Double.isFinite(parameters.getCritDamage()) ? parameters.getCritDamage() : DEFAULT_CRIT_DAMAGE;
        chance = Math.max(0.0D, chance);
        damage = Math.max(1.0D, damage);
        int tier = tier(target, chance);
        double multiplier = 1.0D + tier * (damage - 1.0D);
        if (Double.isInfinite(multiplier)) {
            multiplier = Math.copySign(Double.MAX_VALUE, multiplier);
        }
        float original = event.getAmount();

        if (multiplier > 1.0D + 1.0E-6D) {
            float result = original * (float) multiplier;
            if (Float.isFinite(original) && !Float.isFinite(result)) {
                double exact = original * multiplier;
                result = (float) Math.max(-Float.MAX_VALUE, Math.min(Float.MAX_VALUE, exact));
            }
            event.setAmount(result);
        }

        // 登记本次结算结果，宿主在同一调用栈的伤害事件里按 DamageSource 取用
        remember(target, event.getSource(), tier);

        // amount 是护甲前的原始值，只在此结算；事件供其它监听方（伤害数字、统计）使用
        NeoForge.EVENT_BUS.post(
                new CritSettledEvent(attacker, target, event.getSource(), original, event.getAmount(), tier,
                        multiplier));
    }

    // 读取攻击者的暴击参数；无攻击者用默认值，属性未绑定返回 null
    private static double[] resolveParams(LivingIncomingDamageEvent event) {
        if (event.getSource().getEntity() instanceof LivingEntity attacker) {
            AttributeInstance chance = instanceOf(attacker, CoreAttributes.CRIT_CHANCE.get());
            AttributeInstance damage = instanceOf(attacker, CoreAttributes.CRIT_DAMAGE.get());
            if (chance == null || damage == null) {
                return null;
            }
            return new double[]{chance.getValue(), damage.getValue(), chance.getBaseValue()};
        }
        return new double[]{DEFAULT_CRIT_CHANCE, DEFAULT_CRIT_DAMAGE, DEFAULT_CRIT_CHANCE};
    }

    // 取实体上已绑定的属性实例；1.21.1 的 getAttribute 内部是 computeIfAbsent，查不存在的属性会凭空建实例而不返回 null，
    // 所以先用 hasAttribute 判断（等价于 1.20.1 里 getAttribute 返回 null 的情况）
    private static AttributeInstance instanceOf(final LivingEntity entity, final Attribute attr) {
        if (attr == null) {
            return null;
        }
        final Holder<Attribute> holder = BuiltInRegistries.ATTRIBUTE.wrapAsHolder(attr);
        return entity.getAttributes().hasAttribute(holder) ? entity.getAttribute(holder) : null;
    }

    // 计算暴击等级：tier = floor(crit_chance)，小数部分以概率升一级
    private static int tier(LivingEntity target, double critChance) {
        int tier = (int) Math.floor(critChance);
        double frac = critChance - tier;
        if (target.getRandom().nextDouble() < frac && tier < Integer.MAX_VALUE) {
            tier++;
        }
        return tier;
    }
}
