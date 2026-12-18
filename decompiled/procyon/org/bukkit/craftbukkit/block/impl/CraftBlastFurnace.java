// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.state.properties.Property;
import java.util.Set;
import com.google.common.base.Preconditions;
import org.bukkit.block.BlockFace;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.Furnace;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftBlastFurnace extends CraftBlockData implements Furnace
{
    private static final EnumProperty<Direction> FACING;
    private static final BooleanProperty LIT;
    
    public CraftBlastFurnace(final BlockState state) {
        super(state);
    }
    
    @Override
    public BlockFace getFacing() {
        return this.get(CraftBlastFurnace.FACING, BlockFace.class);
    }
    
    @Override
    public void setFacing(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace.isCartesian() && blockFace.getModY() == 0, (Object)"Invalid face, only cartesian horizontal face are allowed for this property!");
        this.set(CraftBlastFurnace.FACING, (Enum<Enum>)blockFace);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        return this.getValues(CraftBlastFurnace.FACING, BlockFace.class);
    }
    
    @Override
    public boolean isLit() {
        return this.get((Property<Boolean>)CraftBlastFurnace.LIT);
    }
    
    @Override
    public void setLit(final boolean lit) {
        this.set((Property<Comparable>)CraftBlastFurnace.LIT, lit);
    }
    
    static {
        FACING = AbstractFurnaceBlock.FACING;
        LIT = AbstractFurnaceBlock.LIT;
    }
}
