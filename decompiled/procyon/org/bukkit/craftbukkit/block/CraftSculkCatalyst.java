// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.block.BlockState;
import io.papermc.paper.util.MCUtil;
import io.papermc.paper.math.Position;
import net.minecraft.core.BlockPos;
import com.google.common.base.Preconditions;
import org.bukkit.block.Block;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.SculkCatalyst;
import net.minecraft.world.level.block.entity.SculkCatalystBlockEntity;

public class CraftSculkCatalyst extends CraftBlockEntityState<SculkCatalystBlockEntity> implements SculkCatalyst
{
    public CraftSculkCatalyst(final World world, final SculkCatalystBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftSculkCatalyst(final CraftSculkCatalyst state, final Location location) {
        super(state, location);
    }
    
    @Override
    public void bloom(final Block block, final int charge) {
        Preconditions.checkArgument(block != null, (Object)"block cannot be null");
        Preconditions.checkArgument(charge > 0, (Object)"charge must be positive");
        this.requirePlaced();
        this.getBlockEntity().getListener().bloom(super.world.getHandle(), this.getPosition(), this.getBlockEntity().getBlockState(), super.world.getHandle().getRandom());
        this.getBlockEntity().getListener().getSculkSpreader().addCursors(new BlockPos(block.getX(), block.getY(), block.getZ()), charge);
    }
    
    @Override
    public CraftSculkCatalyst copy() {
        return new CraftSculkCatalyst(this, null);
    }
    
    @Override
    public CraftSculkCatalyst copy(final Location location) {
        return new CraftSculkCatalyst(this, location);
    }
    
    @Override
    public void bloom(final Position position, final int charge) {
        Preconditions.checkArgument(position != null, (Object)"position cannot be null");
        this.requirePlaced();
        this.getBlockEntity().getListener().bloom(super.world.getHandle(), this.getPosition(), this.getBlockEntity().getBlockState(), super.world.getHandle().getRandom());
        this.getBlockEntity().getListener().getSculkSpreader().addCursors(MCUtil.toBlockPos(position), charge);
    }
}
