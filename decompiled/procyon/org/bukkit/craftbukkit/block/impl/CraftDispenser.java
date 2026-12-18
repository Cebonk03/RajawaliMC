// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.DispenserBlock;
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
import org.bukkit.block.data.type.Dispenser;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftDispenser extends CraftBlockData implements Dispenser
{
    private static final EnumProperty<Direction> FACING;
    private static final BooleanProperty TRIGGERED;
    
    public CraftDispenser(final BlockState state) {
        super(state);
    }
    
    @Override
    public BlockFace getFacing() {
        return this.get(CraftDispenser.FACING, BlockFace.class);
    }
    
    @Override
    public void setFacing(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace.isCartesian(), (Object)"Invalid face, only cartesian face are allowed for this property!");
        this.set(CraftDispenser.FACING, (Enum<Enum>)blockFace);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        return this.getValues(CraftDispenser.FACING, BlockFace.class);
    }
    
    @Override
    public boolean isTriggered() {
        return this.get((Property<Boolean>)CraftDispenser.TRIGGERED);
    }
    
    @Override
    public void setTriggered(final boolean triggered) {
        this.set((Property<Comparable>)CraftDispenser.TRIGGERED, triggered);
    }
    
    static {
        FACING = DispenserBlock.FACING;
        TRIGGERED = DispenserBlock.TRIGGERED;
    }
}
