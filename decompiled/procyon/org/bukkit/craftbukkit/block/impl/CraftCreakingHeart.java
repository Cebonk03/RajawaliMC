// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.CreakingHeartBlock;
import net.minecraft.world.level.block.state.properties.Property;
import java.util.Set;
import com.google.common.base.Preconditions;
import org.bukkit.Axis;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.CreakingHeartState;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.CreakingHeart;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftCreakingHeart extends CraftBlockData implements CreakingHeart
{
    private static final EnumProperty<Direction.Axis> AXIS;
    private static final EnumProperty<CreakingHeartState> STATE;
    private static final BooleanProperty NATURAL;
    
    public CraftCreakingHeart(final BlockState state) {
        super(state);
    }
    
    @Override
    public Axis getAxis() {
        return this.get(CraftCreakingHeart.AXIS, Axis.class);
    }
    
    @Override
    public void setAxis(final Axis axis) {
        Preconditions.checkArgument(axis != null, (Object)"axis cannot be null!");
        this.set(CraftCreakingHeart.AXIS, (Enum<Enum>)axis);
    }
    
    @Override
    public Set<Axis> getAxes() {
        return this.getValues(CraftCreakingHeart.AXIS, Axis.class);
    }
    
    @Override
    public State getCreakingHeartState() {
        return this.get(CraftCreakingHeart.STATE, State.class);
    }
    
    @Override
    public void setCreakingHeartState(final State state) {
        Preconditions.checkArgument(state != null, (Object)"state cannot be null!");
        this.set(CraftCreakingHeart.STATE, (Enum<Enum>)state);
    }
    
    @Override
    public boolean isNatural() {
        return this.get((Property<Boolean>)CraftCreakingHeart.NATURAL);
    }
    
    @Override
    public void setNatural(final boolean natural) {
        this.set((Property<Comparable>)CraftCreakingHeart.NATURAL, natural);
    }
    
    static {
        AXIS = CreakingHeartBlock.AXIS;
        STATE = CreakingHeartBlock.STATE;
        NATURAL = CreakingHeartBlock.NATURAL;
    }
}
