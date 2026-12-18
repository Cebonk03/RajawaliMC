// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item.consumable;

import java.util.ServiceLoader;
import net.kyori.adventure.key.Key;
import org.bukkit.potion.PotionEffectType;
import io.papermc.paper.registry.set.RegistryKeySet;
import org.bukkit.potion.PotionEffect;
import java.util.List;
import java.util.Optional;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Internal
interface ConsumableTypesBridge
{
    public static final Optional<ConsumableTypesBridge> BRIDGE = ServiceLoader.load(ConsumableTypesBridge.class, ConsumableTypesBridge.class.getClassLoader()).findFirst();
    
    default ConsumableTypesBridge bridge() {
        return ConsumableTypesBridge.BRIDGE.orElseThrow();
    }
    
    ConsumeEffect.ApplyStatusEffects applyStatusEffects(final List<PotionEffect> p0, final float p1);
    
    ConsumeEffect.RemoveStatusEffects removeStatusEffects(final RegistryKeySet<PotionEffectType> p0);
    
    ConsumeEffect.ClearAllStatusEffects clearAllStatusEffects();
    
    ConsumeEffect.PlaySound playSoundEffect(final Key p0);
    
    ConsumeEffect.TeleportRandomly teleportRandomlyEffect(final float p0);
}
