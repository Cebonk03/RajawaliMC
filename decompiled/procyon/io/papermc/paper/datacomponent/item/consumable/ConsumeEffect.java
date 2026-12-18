// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item.consumable;

import org.bukkit.potion.PotionEffect;
import java.util.List;
import net.kyori.adventure.key.Key;
import org.bukkit.potion.PotionEffectType;
import io.papermc.paper.registry.set.RegistryKeySet;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface ConsumeEffect
{
    @Contract(value = "_ -> new", pure = true)
    default TeleportRandomly teleportRandomlyEffect(final float diameter) {
        return ConsumableTypesBridge.bridge().teleportRandomlyEffect(diameter);
    }
    
    @Contract(value = "_ -> new", pure = true)
    default RemoveStatusEffects removeEffects(final RegistryKeySet<PotionEffectType> effects) {
        return ConsumableTypesBridge.bridge().removeStatusEffects(effects);
    }
    
    @Contract(value = "_ -> new", pure = true)
    default PlaySound playSoundConsumeEffect(final Key key) {
        return ConsumableTypesBridge.bridge().playSoundEffect(key);
    }
    
    @Contract(value = "-> new", pure = true)
    default ClearAllStatusEffects clearAllStatusEffects() {
        return ConsumableTypesBridge.bridge().clearAllStatusEffects();
    }
    
    @Contract(value = "_, _ -> new", pure = true)
    default ApplyStatusEffects applyStatusEffects(final List<PotionEffect> effects, final float probability) {
        return ConsumableTypesBridge.bridge().applyStatusEffects(effects, probability);
    }
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface TeleportRandomly extends ConsumeEffect
    {
        float diameter();
    }
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface RemoveStatusEffects extends ConsumeEffect
    {
        RegistryKeySet<PotionEffectType> removeEffects();
    }
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface PlaySound extends ConsumeEffect
    {
        Key sound();
    }
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface ClearAllStatusEffects extends ConsumeEffect
    {
    }
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface ApplyStatusEffects extends ConsumeEffect
    {
        List<PotionEffect> effects();
        
        float probability();
    }
}
