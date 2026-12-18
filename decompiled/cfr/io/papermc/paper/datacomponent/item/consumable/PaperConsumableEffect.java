/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item.consumable;

import io.papermc.paper.datacomponent.item.consumable.ConsumeEffect;
import io.papermc.paper.datacomponent.item.consumable.PaperApplyStatusEffects;
import io.papermc.paper.datacomponent.item.consumable.PaperClearAllStatusEffects;
import io.papermc.paper.datacomponent.item.consumable.PaperPlaySound;
import io.papermc.paper.datacomponent.item.consumable.PaperRemoveStatusEffects;
import io.papermc.paper.datacomponent.item.consumable.PaperTeleportRandomly;
import java.lang.runtime.SwitchBootstraps;
import java.util.Objects;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ClearAllStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.PlaySoundConsumeEffect;
import net.minecraft.world.item.consume_effects.RemoveStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.TeleportRandomlyConsumeEffect;

public interface PaperConsumableEffect {
    public net.minecraft.world.item.consume_effects.ConsumeEffect internal();

    public static ConsumeEffect fromVanilla(net.minecraft.world.item.consume_effects.ConsumeEffect consumable) {
        net.minecraft.world.item.consume_effects.ConsumeEffect consumeEffect = consumable;
        Objects.requireNonNull(consumeEffect);
        net.minecraft.world.item.consume_effects.ConsumeEffect consumeEffect2 = consumeEffect;
        int n = 0;
        return switch (SwitchBootstraps.typeSwitch("typeSwitch", new Object[]{ApplyStatusEffectsConsumeEffect.class, ClearAllStatusEffectsConsumeEffect.class, PlaySoundConsumeEffect.class, RemoveStatusEffectsConsumeEffect.class, TeleportRandomlyConsumeEffect.class}, (Object)consumeEffect2, n)) {
            case 0 -> {
                ApplyStatusEffectsConsumeEffect effect = (ApplyStatusEffectsConsumeEffect)consumeEffect2;
                yield new PaperApplyStatusEffects(effect);
            }
            case 1 -> {
                ClearAllStatusEffectsConsumeEffect $ = (ClearAllStatusEffectsConsumeEffect)consumeEffect2;
                yield PaperClearAllStatusEffects.INSTANCE;
            }
            case 2 -> {
                PlaySoundConsumeEffect effect = (PlaySoundConsumeEffect)consumeEffect2;
                yield new PaperPlaySound(effect);
            }
            case 3 -> {
                RemoveStatusEffectsConsumeEffect effect = (RemoveStatusEffectsConsumeEffect)consumeEffect2;
                yield new PaperRemoveStatusEffects(effect);
            }
            case 4 -> {
                TeleportRandomlyConsumeEffect effect = (TeleportRandomlyConsumeEffect)consumeEffect2;
                yield new PaperTeleportRandomly(effect);
            }
            default -> throw new UnsupportedOperationException("Don't know how to convert " + String.valueOf(consumable.getClass()));
        };
    }

    public static net.minecraft.world.item.consume_effects.ConsumeEffect toVanilla(ConsumeEffect effect) {
        if (effect instanceof PaperConsumableEffect) {
            PaperConsumableEffect paperEffect = (PaperConsumableEffect)((Object)effect);
            return paperEffect.internal();
        }
        throw new UnsupportedOperationException("Must implement handleable!");
    }
}

