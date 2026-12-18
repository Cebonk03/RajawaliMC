// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item.blocksattacks;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import org.bukkit.damage.DamageType;
import io.papermc.paper.registry.set.RegistryKeySet;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface DamageReduction
{
    @Contract(value = "-> new", pure = true)
    default Builder damageReduction() {
        return BlocksAttacksBridge.bridge().blocksAttacksDamageReduction();
    }
    
    RegistryKeySet<DamageType> type();
    
    float horizontalBlockingAngle();
    
    float base();
    
    float factor();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends DataComponentBuilder<DamageReduction>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder type(final RegistryKeySet<DamageType> p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder horizontalBlockingAngle(final float p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder base(final float p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder factor(final float p0);
    }
}
