// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.CrafterBlock;
import com.google.common.base.Preconditions;
import org.bukkit.block.Orientation;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.FrontAndTop;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.Crafter;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftCrafter extends CraftBlockData implements Crafter
{
    private static final BooleanProperty CRAFTING;
    private static final EnumProperty<FrontAndTop> ORIENTATION;
    private static final BooleanProperty TRIGGERED;
    
    public CraftCrafter(final BlockState state) {
        super(state);
    }
    
    @Override
    public boolean isCrafting() {
        return this.get((Property<Boolean>)CraftCrafter.CRAFTING);
    }
    
    @Override
    public void setCrafting(final boolean crafting) {
        this.set((Property<Comparable>)CraftCrafter.CRAFTING, crafting);
    }
    
    @Override
    public org.bukkit.block.Orientation getOrientation() {
        return this.get(CraftCrafter.ORIENTATION, org.bukkit.block.Orientation.class);
    }
    
    @Override
    public void setOrientation(final org.bukkit.block.Orientation orientation) {
        Preconditions.checkArgument(orientation != null, (Object)"orientation cannot be null!");
        this.set(CraftCrafter.ORIENTATION, (Enum<Enum>)orientation);
    }
    
    @Override
    public boolean isTriggered() {
        return this.get((Property<Boolean>)CraftCrafter.TRIGGERED);
    }
    
    @Override
    public void setTriggered(final boolean triggered) {
        this.set((Property<Comparable>)CraftCrafter.TRIGGERED, triggered);
    }
    
    static {
        CRAFTING = CrafterBlock.CRAFTING;
        ORIENTATION = BlockStateProperties.ORIENTATION;
        TRIGGERED = CrafterBlock.TRIGGERED;
    }
}
