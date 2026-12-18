/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item.consumable;

import io.papermc.paper.datacomponent.item.consumable.ConsumeEffect;
import io.papermc.paper.registry.set.RegistryKeySet;
import java.util.List;
import java.util.Optional;
import java.util.ServiceLoader;
import net.kyori.adventure.key.Key;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Internal
interface ConsumableTypesBridge {
    public static final Optional<ConsumableTypesBridge> BRIDGE = ServiceLoader.load(ConsumableTypesBridge.class, ConsumableTypesBridge.class.getClassLoader()).findFirst();

    public static ConsumableTypesBridge bridge() {
        return BRIDGE.orElseThrow();
    }

    public ConsumeEffect.ApplyStatusEffects applyStatusEffects(List<PotionEffect> var1, float var2);

    public ConsumeEffect.RemoveStatusEffects removeStatusEffects(RegistryKeySet<PotionEffectType> var1);

    public ConsumeEffect.ClearAllStatusEffects clearAllStatusEffects();

    public ConsumeEffect.PlaySound playSoundEffect(Key var1);

    public ConsumeEffect.TeleportRandomly teleportRandomlyEffect(float var1);
}

