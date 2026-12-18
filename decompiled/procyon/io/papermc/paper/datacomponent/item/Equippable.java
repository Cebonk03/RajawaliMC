// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import org.bukkit.entity.EntityType;
import io.papermc.paper.registry.set.RegistryKeySet;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.Contract;
import org.bukkit.inventory.EquipmentSlot;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import io.papermc.paper.datacomponent.BuildableDataComponent;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface Equippable extends BuildableDataComponent<Equippable, Builder>
{
    @Contract(value = "_ -> new", pure = true)
    default Builder equippable(final EquipmentSlot slot) {
        return ItemComponentTypesBridge.bridge().equippable(slot);
    }
    
    @Contract(pure = true)
    EquipmentSlot slot();
    
    @Contract(pure = true)
    Key equipSound();
    
    @Contract(pure = true)
    Key assetId();
    
    @Contract(pure = true)
    Key cameraOverlay();
    
    @Contract(pure = true)
    RegistryKeySet<EntityType> allowedEntities();
    
    @Contract(pure = true)
    boolean dispensable();
    
    @Contract(pure = true)
    boolean swappable();
    
    @Contract(pure = true)
    boolean damageOnHurt();
    
    @Contract(pure = true)
    boolean equipOnInteract();
    
    @Contract(pure = true)
    boolean canBeSheared();
    
    @Contract(pure = true)
    Key shearSound();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends DataComponentBuilder<Equippable>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder equipSound(final Key p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder assetId(final Key p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder cameraOverlay(final Key p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder allowedEntities(final RegistryKeySet<EntityType> p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder dispensable(final boolean p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder swappable(final boolean p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder damageOnHurt(final boolean p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder equipOnInteract(final boolean p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder canBeSheared(final boolean p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder shearSound(final Key p0);
    }
}
