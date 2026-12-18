// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import org.jetbrains.annotations.Contract;
import io.papermc.paper.datacomponent.DataComponentBuilder;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface PiercingWeapon
{
    default Builder piercingWeapon() {
        return ItemComponentTypesBridge.bridge().piercingWeapon();
    }
    
    boolean dealsKnockback();
    
    boolean dismounts();
    
    Key sound();
    
    Key hitSound();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends DataComponentBuilder<PiercingWeapon>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder dealsKnockback(final boolean p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder dismounts(final boolean p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder sound(final Key p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder hitSound(final Key p0);
    }
}
