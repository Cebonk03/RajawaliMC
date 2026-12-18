// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Slime;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class SlimeSwimEvent extends SlimeWanderEvent
{
    @ApiStatus.Internal
    public SlimeSwimEvent(final Slime slime) {
        super(slime);
    }
}
