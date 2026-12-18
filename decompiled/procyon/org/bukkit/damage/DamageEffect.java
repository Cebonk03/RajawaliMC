// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.damage;

import org.bukkit.Sound;
import com.google.common.base.Preconditions;
import io.papermc.paper.InternalAPIBridge;
import org.jetbrains.annotations.NotNull;

public interface DamageEffect
{
    public static final DamageEffect HURT = getDamageEffect("hurt");
    public static final DamageEffect THORNS = getDamageEffect("thorns");
    public static final DamageEffect DROWNING = getDamageEffect("drowning");
    public static final DamageEffect BURNING = getDamageEffect("burning");
    public static final DamageEffect POKING = getDamageEffect("poking");
    public static final DamageEffect FREEZING = getDamageEffect("freezing");
    
    @NotNull
    default DamageEffect getDamageEffect(@NotNull final String key) {
        return Preconditions.checkNotNull(InternalAPIBridge.get().getDamageEffect(key), "No DamageEffect found for %s. This is a bug.", key);
    }
    
    @NotNull
    Sound getSound();
}
