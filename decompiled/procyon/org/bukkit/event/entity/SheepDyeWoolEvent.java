// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.bukkit.entity.Entity;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Player;
import org.bukkit.DyeColor;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Sheep;
import io.papermc.paper.event.entity.EntityDyeEvent;

public class SheepDyeWoolEvent extends EntityDyeEvent
{
    @Deprecated(since = "1.17.1", forRemoval = true)
    @ApiStatus.Internal
    public SheepDyeWoolEvent(@NotNull final Sheep sheep, @NotNull final DyeColor color) {
        this(sheep, color, null);
    }
    
    @ApiStatus.Internal
    public SheepDyeWoolEvent(@NotNull final Sheep sheep, @NotNull final DyeColor color, @Nullable final Player player) {
        super(sheep, color, player);
    }
    
    @NotNull
    @Override
    public Sheep getEntity() {
        return (Sheep)this.entity;
    }
}
