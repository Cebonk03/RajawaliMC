// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.stats;

import org.bukkit.event.Cancellable;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.entity.player.Player;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;

public class StatsCounter
{
    protected final Object2IntMap<Stat<?>> stats;
    
    public StatsCounter() {
        (this.stats = Object2IntMaps.synchronize(new Object2IntOpenHashMap<Stat<?>>())).defaultReturnValue(0);
    }
    
    public void increment(final Player player, final Stat<?> stat, final int amount) {
        final int i = (int)Math.min(this.getValue(stat) + (long)amount, 2147483647L);
        final Cancellable cancellable = CraftEventFactory.handleStatisticsIncrease(player, stat, this.getValue(stat), i);
        if (cancellable != null && cancellable.isCancelled()) {
            return;
        }
        this.setValue(player, stat, i);
    }
    
    public void setValue(final Player player, final Stat<?> stat, final int value) {
        this.stats.put(stat, value);
    }
    
    public <T> int getValue(final StatType<T> type, final T value) {
        return type.contains(value) ? this.getValue(type.get(value)) : 0;
    }
    
    public int getValue(final Stat<?> stat) {
        return this.stats.getInt(stat);
    }
}
