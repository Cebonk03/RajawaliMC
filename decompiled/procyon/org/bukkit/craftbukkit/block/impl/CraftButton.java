// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.properties.Property;
import java.util.Set;
import org.bukkit.block.BlockFace;
import com.google.common.base.Preconditions;
import org.bukkit.block.data.FaceAttachable;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.Switch;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftButton extends CraftBlockData implements Switch
{
    private static final EnumProperty<AttachFace> FACE;
    private static final EnumProperty<Direction> FACING;
    private static final BooleanProperty POWERED;
    
    public CraftButton(final BlockState state) {
        super(state);
    }
    
    @Override
    public FaceAttachable.AttachedFace getAttachedFace() {
        return this.get(CraftButton.FACE, FaceAttachable.AttachedFace.class);
    }
    
    @Override
    public void setAttachedFace(final FaceAttachable.AttachedFace attachedFace) {
        Preconditions.checkArgument(attachedFace != null, (Object)"attachedFace cannot be null!");
        this.set(CraftButton.FACE, (Enum<Enum>)attachedFace);
    }
    
    @Override
    public BlockFace getFacing() {
        return this.get(CraftButton.FACING, BlockFace.class);
    }
    
    @Override
    public void setFacing(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace.isCartesian() && blockFace.getModY() == 0, (Object)"Invalid face, only cartesian horizontal face are allowed for this property!");
        this.set(CraftButton.FACING, (Enum<Enum>)blockFace);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        return this.getValues(CraftButton.FACING, BlockFace.class);
    }
    
    @Override
    public boolean isPowered() {
        return this.get((Property<Boolean>)CraftButton.POWERED);
    }
    
    @Override
    public void setPowered(final boolean powered) {
        this.set((Property<Comparable>)CraftButton.POWERED, powered);
    }
    
    static {
        FACE = FaceAttachedHorizontalDirectionalBlock.FACE;
        FACING = HorizontalDirectionalBlock.FACING;
        POWERED = ButtonBlock.POWERED;
    }
}
