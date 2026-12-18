// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface KineticWeapon
{
    @Contract(value = "-> new", pure = true)
    default Builder kineticWeapon() {
        return ItemComponentTypesBridge.bridge().kineticWeapon();
    }
    
    @Contract(value = "_, _, _ -> new", pure = true)
    default Condition condition(final int maxDurationTicks, final float minSpeed, final float minRelativeSpeed) {
        return ItemComponentTypesBridge.bridge().kineticWeaponCondition(maxDurationTicks, minSpeed, minRelativeSpeed);
    }
    
    @Contract(pure = true)
    int contactCooldownTicks();
    
    @Contract(pure = true)
    int delayTicks();
    
    @Contract(pure = true)
    Condition dismountConditions();
    
    @Contract(pure = true)
    Condition knockbackConditions();
    
    @Contract(pure = true)
    Condition damageConditions();
    
    float forwardMovement();
    
    float damageMultiplier();
    
    @Contract(pure = true)
    Key sound();
    
    @Contract(pure = true)
    Key hitSound();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends DataComponentBuilder<KineticWeapon>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder contactCooldownTicks(final int p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder delayTicks(final int p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder dismountConditions(final Condition p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder knockbackConditions(final Condition p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder damageConditions(final Condition p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder forwardMovement(final float p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder damageMultiplier(final float p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder sound(final Key p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder hitSound(final Key p0);
    }
    
    public interface Condition
    {
        @Contract(pure = true)
        int maxDurationTicks();
        
        @Contract(pure = true)
        float minSpeed();
        
        @Contract(pure = true)
        float minRelativeSpeed();
    }
}
