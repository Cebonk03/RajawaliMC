/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.entity;

import net.kyori.adventure.sound.Sound;
import org.bukkit.entity.Entity;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface Shearable
extends Entity {
    default public void shear() {
        this.shear(Sound.Source.PLAYER);
    }

    public void shear(Sound.Source var1);

    public boolean readyToBeSheared();
}

