// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.TrialSpawnerBlock;
import com.google.common.base.Preconditions;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerState;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.TrialSpawner;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftTrialSpawner extends CraftBlockData implements TrialSpawner
{
    private static final BooleanProperty OMINOUS;
    private static final EnumProperty<TrialSpawnerState> STATE;
    
    public CraftTrialSpawner(final BlockState state) {
        super(state);
    }
    
    @Override
    public boolean isOminous() {
        return this.get((Property<Boolean>)CraftTrialSpawner.OMINOUS);
    }
    
    @Override
    public void setOminous(final boolean ominous) {
        this.set((Property<Comparable>)CraftTrialSpawner.OMINOUS, ominous);
    }
    
    @Override
    public State getTrialSpawnerState() {
        return this.get(CraftTrialSpawner.STATE, State.class);
    }
    
    @Override
    public void setTrialSpawnerState(final State state) {
        Preconditions.checkArgument(state != null, (Object)"state cannot be null!");
        this.set(CraftTrialSpawner.STATE, (Enum<Enum>)state);
    }
    
    static {
        OMINOUS = TrialSpawnerBlock.OMINOUS;
        STATE = TrialSpawnerBlock.STATE;
    }
}
