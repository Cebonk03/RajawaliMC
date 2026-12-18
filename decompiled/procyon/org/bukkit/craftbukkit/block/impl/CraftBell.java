// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.state.properties.Property;
import java.util.Set;
import org.bukkit.block.BlockFace;
import com.google.common.base.Preconditions;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.BellAttachType;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.Bell;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftBell extends CraftBlockData implements Bell
{
    private static final EnumProperty<BellAttachType> ATTACHMENT;
    private static final EnumProperty<Direction> FACING;
    private static final BooleanProperty POWERED;
    
    public CraftBell(final BlockState state) {
        super(state);
    }
    
    @Override
    public Attachment getAttachment() {
        return this.get(CraftBell.ATTACHMENT, Attachment.class);
    }
    
    @Override
    public void setAttachment(final Attachment attachment) {
        Preconditions.checkArgument(attachment != null, (Object)"attachment cannot be null!");
        this.set(CraftBell.ATTACHMENT, (Enum<Enum>)attachment);
    }
    
    @Override
    public BlockFace getFacing() {
        return this.get(CraftBell.FACING, BlockFace.class);
    }
    
    @Override
    public void setFacing(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace.isCartesian() && blockFace.getModY() == 0, (Object)"Invalid face, only cartesian horizontal face are allowed for this property!");
        this.set(CraftBell.FACING, (Enum<Enum>)blockFace);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        return this.getValues(CraftBell.FACING, BlockFace.class);
    }
    
    @Override
    public boolean isPowered() {
        return this.get((Property<Boolean>)CraftBell.POWERED);
    }
    
    @Override
    public void setPowered(final boolean powered) {
        this.set((Property<Comparable>)CraftBell.POWERED, powered);
    }
    
    static {
        ATTACHMENT = BellBlock.ATTACHMENT;
        FACING = BellBlock.FACING;
        POWERED = BellBlock.POWERED;
    }
}
