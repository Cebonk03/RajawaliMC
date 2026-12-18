/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item.consumable;

import io.papermc.paper.datacomponent.item.consumable.ConsumableTypesBridge;
import io.papermc.paper.registry.set.RegistryKeySet;
import java.util.List;
import net.kyori.adventure.key.Key;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface ConsumeEffect {
    @Contract(value="_ -> new", pure=true)
    public static TeleportRandomly teleportRandomlyEffect(float diameter) {
        return ConsumableTypesBridge.bridge().teleportRandomlyEffect(diameter);
    }

    @Contract(value="_ -> new", pure=true)
    public static RemoveStatusEffects removeEffects(RegistryKeySet<PotionEffectType> effects) {
        return ConsumableTypesBridge.bridge().removeStatusEffects(effects);
    }

    @Contract(value="_ -> new", pure=true)
    public static PlaySound playSoundConsumeEffect(Key key) {
        return ConsumableTypesBridge.bridge().playSoundEffect(key);
    }

    @Contract(value="-> new", pure=true)
    public static ClearAllStatusEffects clearAllStatusEffects() {
        return ConsumableTypesBridge.bridge().clearAllStatusEffects();
    }

    @Contract(value="_, _ -> new", pure=true)
    public static ApplyStatusEffects applyStatusEffects(List<PotionEffect> effects, float probability) {
        return ConsumableTypesBridge.bridge().applyStatusEffects(effects, probability);
    }

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface TeleportRandomly
    extends ConsumeEffect {
        public float diameter();
    }

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface RemoveStatusEffects
    extends ConsumeEffect {
        public RegistryKeySet<PotionEffectType> removeEffects();
    }

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface PlaySound
    extends ConsumeEffect {
        public Key sound();
    }

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface ClearAllStatusEffects
    extends ConsumeEffect {
    }

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface ApplyStatusEffects
    extends ConsumeEffect {
        public List<PotionEffect> effects();

        public float probability();
    }
}

