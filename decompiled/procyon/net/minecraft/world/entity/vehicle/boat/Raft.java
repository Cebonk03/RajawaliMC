// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.vehicle.boat;

import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.item.Item;
import java.util.function.Supplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;

public class Raft extends AbstractBoat
{
    public Raft(final EntityType<? extends Raft> type, final Level level, final Supplier<Item> dropItem) {
        super(type, level, dropItem);
    }
    
    @Override
    protected double rideHeight(final EntityDimensions dimensions) {
        return dimensions.height() * 0.8888889f;
    }
}
