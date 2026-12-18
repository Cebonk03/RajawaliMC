/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item.consumable;

import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.datacomponent.item.consumable.ConsumableTypesBridge;
import io.papermc.paper.datacomponent.item.consumable.ConsumeEffect;
import io.papermc.paper.datacomponent.item.consumable.PaperApplyStatusEffects;
import io.papermc.paper.datacomponent.item.consumable.PaperClearAllStatusEffects;
import io.papermc.paper.datacomponent.item.consumable.PaperPlaySound;
import io.papermc.paper.datacomponent.item.consumable.PaperRemoveStatusEffects;
import io.papermc.paper.datacomponent.item.consumable.PaperTeleportRandomly;
import io.papermc.paper.registry.data.util.Conversions;
import io.papermc.paper.registry.set.PaperRegistrySets;
import io.papermc.paper.registry.set.RegistryKeySet;
import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.key.Key;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.PlaySoundConsumeEffect;
import net.minecraft.world.item.consume_effects.RemoveStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.TeleportRandomlyConsumeEffect;
import org.bukkit.craftbukkit.potion.CraftPotionUtil;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class ConsumableTypesBridgeImpl
implements ConsumableTypesBridge {
    private static transient /* synthetic */ String qzwJsVlzCE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public ConsumeEffect.ApplyStatusEffects applyStatusEffects(List<PotionEffect> effectList, float probability) {
        Preconditions.checkArgument(0.0f <= probability && probability <= 1.0f, "probability must be between 0-1, was %s", (Object)Float.valueOf(probability));
        return new PaperApplyStatusEffects(new ApplyStatusEffectsConsumeEffect(new ArrayList<MobEffectInstance>(Lists.transform(effectList, CraftPotionUtil::fromBukkit)), probability));
    }

    @Override
    public ConsumeEffect.RemoveStatusEffects removeStatusEffects(RegistryKeySet<PotionEffectType> effectTypes) {
        return new PaperRemoveStatusEffects(new RemoveStatusEffectsConsumeEffect(PaperRegistrySets.convertToNms(Registries.MOB_EFFECT, Conversions.global().lookup(), effectTypes)));
    }

    @Override
    public ConsumeEffect.ClearAllStatusEffects clearAllStatusEffects() {
        return PaperClearAllStatusEffects.INSTANCE;
    }

    @Override
    public ConsumeEffect.PlaySound playSoundEffect(Key sound) {
        return new PaperPlaySound(new PlaySoundConsumeEffect(PaperAdventure.resolveSound(sound)));
    }

    @Override
    public ConsumeEffect.TeleportRandomly teleportRandomlyEffect(float diameter) {
        Preconditions.checkArgument(diameter > 0.0f, "diameter must be positive, was %s", (Object)Float.valueOf(diameter));
        return new PaperTeleportRandomly(new TeleportRandomlyConsumeEffect(diameter));
    }
}

