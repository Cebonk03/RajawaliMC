// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data;

import org.jetbrains.annotations.Contract;
import org.bukkit.damage.DamageType;
import io.papermc.paper.registry.RegistryBuilder;
import org.bukkit.damage.DeathMessageType;
import org.bukkit.damage.DamageEffect;
import org.bukkit.damage.DamageScaling;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface DamageTypeRegistryEntry
{
    String messageId();
    
    DamageScaling damageScaling();
    
    float exhaustion();
    
    DamageEffect damageEffect();
    
    DeathMessageType deathMessageType();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends DamageTypeRegistryEntry, RegistryBuilder<DamageType>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder messageId(final String p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder exhaustion(final float p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder damageScaling(final DamageScaling p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder damageEffect(final DamageEffect p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder deathMessageType(final DeathMessageType p0);
    }
}
