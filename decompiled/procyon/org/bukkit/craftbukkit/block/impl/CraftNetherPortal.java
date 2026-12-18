// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.NetherPortalBlock;
import java.util.Set;
import com.google.common.base.Preconditions;
import org.bukkit.Axis;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.Orientable;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftNetherPortal extends CraftBlockData implements Orientable
{
    private static final EnumProperty<Direction.Axis> AXIS;
    
    public CraftNetherPortal(final BlockState state) {
        super(state);
    }
    
    @Override
    public Axis getAxis() {
        return this.get(CraftNetherPortal.AXIS, Axis.class);
    }
    
    @Override
    public void setAxis(final Axis axis) {
        Preconditions.checkArgument(axis != null, (Object)"axis cannot be null!");
        Preconditions.checkArgument(axis == Axis.X || axis == Axis.Z, (Object)"Invalid axis, only horizontal axis are allowed for this property!");
        this.set(CraftNetherPortal.AXIS, (Enum<Enum>)axis);
    }
    
    @Override
    public Set<Axis> getAxes() {
        return this.getValues(CraftNetherPortal.AXIS, Axis.class);
    }
    
    static {
        AXIS = NetherPortalBlock.AXIS;
    }
}
