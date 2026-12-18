// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.entity;

import net.kyori.adventure.sound.Sound;
import org.jspecify.annotations.NullMarked;
import org.bukkit.entity.Entity;

@NullMarked
public interface Shearable extends Entity
{
    default void shear() {
        this.shear(Sound.Source.PLAYER);
    }
    
    void shear(final Sound.Source p0);
    
    boolean readyToBeSheared();
}
