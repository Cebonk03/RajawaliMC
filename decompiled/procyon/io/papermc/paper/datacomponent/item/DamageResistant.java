// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import org.jetbrains.annotations.Contract;
import org.bukkit.damage.DamageType;
import io.papermc.paper.registry.tag.TagKey;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface DamageResistant
{
    @Contract(value = "_ -> new", pure = true)
    default DamageResistant damageResistant(final TagKey<DamageType> types) {
        return ItemComponentTypesBridge.bridge().damageResistant(types);
    }
    
    @Contract(value = "-> new", pure = true)
    TagKey<DamageType> types();
}
