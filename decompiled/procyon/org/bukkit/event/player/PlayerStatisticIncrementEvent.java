// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.Nullable;
import org.bukkit.material.MaterialData;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.Statistic;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class PlayerStatisticIncrementEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    protected final Statistic statistic;
    private final int initialValue;
    private final int newValue;
    private final EntityType entityType;
    private final Material material;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerStatisticIncrementEvent(@NotNull final Player player, @NotNull final Statistic statistic, final int initialValue, final int newValue) {
        super(player);
        this.statistic = statistic;
        this.initialValue = initialValue;
        this.newValue = newValue;
        this.entityType = null;
        this.material = null;
    }
    
    @ApiStatus.Internal
    public PlayerStatisticIncrementEvent(@NotNull final Player player, @NotNull final Statistic statistic, final int initialValue, final int newValue, @NotNull final EntityType entityType) {
        super(player);
        this.statistic = statistic;
        this.initialValue = initialValue;
        this.newValue = newValue;
        this.entityType = entityType;
        this.material = null;
    }
    
    @ApiStatus.Internal
    public PlayerStatisticIncrementEvent(@NotNull final Player player, @NotNull final Statistic statistic, final int initialValue, final int newValue, @NotNull Material material) {
        super(player);
        this.statistic = statistic;
        this.initialValue = initialValue;
        this.newValue = newValue;
        this.entityType = null;
        if (material != null && material.isLegacy()) {
            if (statistic.getType() == Statistic.Type.BLOCK) {
                material = Bukkit.getUnsafe().fromLegacy(new MaterialData(material), false);
            }
            else if (statistic.getType() == Statistic.Type.ITEM) {
                material = Bukkit.getUnsafe().fromLegacy(new MaterialData(material), true);
            }
            else {
                material = Bukkit.getUnsafe().fromLegacy(new MaterialData(material), false);
            }
        }
        this.material = material;
    }
    
    @NotNull
    public Statistic getStatistic() {
        return this.statistic;
    }
    
    public int getPreviousValue() {
        return this.initialValue;
    }
    
    public int getNewValue() {
        return this.newValue;
    }
    
    @Nullable
    public EntityType getEntityType() {
        return this.entityType;
    }
    
    @Nullable
    public Material getMaterial() {
        return this.material;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerStatisticIncrementEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerStatisticIncrementEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
