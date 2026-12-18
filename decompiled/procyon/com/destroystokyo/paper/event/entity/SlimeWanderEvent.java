// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Slime;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class SlimeWanderEvent extends SlimePathfindEvent
{
    @ApiStatus.Internal
    public SlimeWanderEvent(final Slime slime) {
        super(slime);
    }
}
