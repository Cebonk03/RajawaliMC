/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.item.ItemComponentTypesBridge;
import io.papermc.paper.registry.tag.TagKey;
import org.bukkit.damage.DamageType;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface DamageResistant {
    @Contract(value="_ -> new", pure=true)
    public static DamageResistant damageResistant(TagKey<DamageType> types) {
        return ItemComponentTypesBridge.bridge().damageResistant(types);
    }

    @Contract(value="-> new", pure=true)
    public TagKey<DamageType> types();
}

