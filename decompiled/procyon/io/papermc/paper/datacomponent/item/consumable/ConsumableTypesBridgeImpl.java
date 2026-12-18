// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item.consumable;

import net.minecraft.world.item.consume_effects.TeleportRandomlyConsumeEffect;
import net.minecraft.world.item.consume_effects.PlaySoundConsumeEffect;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.key.Key;
import net.minecraft.world.item.consume_effects.RemoveStatusEffectsConsumeEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import io.papermc.paper.registry.set.PaperRegistrySets;
import io.papermc.paper.registry.data.util.Conversions;
import net.minecraft.core.registries.Registries;
import org.bukkit.potion.PotionEffectType;
import io.papermc.paper.registry.set.RegistryKeySet;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import java.util.Collection;
import net.minecraft.world.effect.MobEffectInstance;
import java.util.ArrayList;
import com.google.common.base.Function;
import com.google.common.collect.Lists;
import org.bukkit.craftbukkit.potion.CraftPotionUtil;
import com.google.common.base.Preconditions;
import org.bukkit.potion.PotionEffect;
import java.util.List;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class ConsumableTypesBridgeImpl implements ConsumableTypesBridge
{
    @Override
    public ConsumeEffect.ApplyStatusEffects applyStatusEffects(final List<PotionEffect> effectList, final float probability) {
        Preconditions.checkArgument(0.0f <= probability && probability <= 1.0f, "probability must be between 0-1, was %s", (Object)probability);
        return new PaperApplyStatusEffects(new ApplyStatusEffectsConsumeEffect(new ArrayList<MobEffectInstance>((Collection<? extends MobEffectInstance>)Lists.transform(effectList, (Function<? super PotionEffect, ?>)CraftPotionUtil::fromBukkit)), probability));
    }
    
    @Override
    public ConsumeEffect.RemoveStatusEffects removeStatusEffects(final RegistryKeySet<PotionEffectType> effectTypes) {
        return new PaperRemoveStatusEffects(new RemoveStatusEffectsConsumeEffect(PaperRegistrySets.convertToNms((ResourceKey<? extends Registry<MobEffect>>)Registries.MOB_EFFECT, Conversions.global().lookup(), effectTypes)));
    }
    
    @Override
    public ConsumeEffect.ClearAllStatusEffects clearAllStatusEffects() {
        return PaperClearAllStatusEffects.INSTANCE;
    }
    
    @Override
    public ConsumeEffect.PlaySound playSoundEffect(final Key sound) {
        return new PaperPlaySound(new PlaySoundConsumeEffect(PaperAdventure.resolveSound(sound)));
    }
    
    @Override
    public ConsumeEffect.TeleportRandomly teleportRandomlyEffect(final float diameter) {
        Preconditions.checkArgument(diameter > 0.0f, "diameter must be positive, was %s", (Object)diameter);
        return new PaperTeleportRandomly(new TeleportRandomlyConsumeEffect(diameter));
    }
}
