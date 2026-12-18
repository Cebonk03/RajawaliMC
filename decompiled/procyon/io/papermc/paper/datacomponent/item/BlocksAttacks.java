// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import net.kyori.adventure.key.Key;
import org.bukkit.damage.DamageType;
import io.papermc.paper.registry.tag.TagKey;
import io.papermc.paper.datacomponent.item.blocksattacks.ItemDamageFunction;
import io.papermc.paper.datacomponent.item.blocksattacks.DamageReduction;
import java.util.List;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface BlocksAttacks
{
    @Contract(value = "-> new", pure = true)
    default Builder blocksAttacks() {
        return ItemComponentTypesBridge.bridge().blocksAttacks();
    }
    
    @Contract(pure = true)
    float blockDelaySeconds();
    
    @Contract(pure = true)
    float disableCooldownScale();
    
    @Contract(pure = true)
    List<DamageReduction> damageReductions();
    
    @Contract(pure = true)
    ItemDamageFunction itemDamage();
    
    @Contract(pure = true)
    TagKey<DamageType> bypassedBy();
    
    @Contract(pure = true)
    Key blockSound();
    
    @Contract(pure = true)
    Key disableSound();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends DataComponentBuilder<BlocksAttacks>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder blockDelaySeconds(final float p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder disableCooldownScale(final float p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder addDamageReduction(final DamageReduction p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder damageReductions(final List<DamageReduction> p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder itemDamage(final ItemDamageFunction p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder bypassedBy(final TagKey<DamageType> p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder blockSound(final Key p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder disableSound(final Key p0);
    }
}
