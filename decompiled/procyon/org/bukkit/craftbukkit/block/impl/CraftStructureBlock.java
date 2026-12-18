// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import com.google.common.base.Preconditions;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.StructureMode;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.StructureBlock;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftStructureBlock extends CraftBlockData implements StructureBlock
{
    private static final EnumProperty<StructureMode> MODE;
    
    public CraftStructureBlock(final BlockState state) {
        super(state);
    }
    
    @Override
    public Mode getMode() {
        return this.get(CraftStructureBlock.MODE, Mode.class);
    }
    
    @Override
    public void setMode(final Mode mode) {
        Preconditions.checkArgument(mode != null, (Object)"mode cannot be null!");
        this.set(CraftStructureBlock.MODE, (Enum<Enum>)mode);
    }
    
    static {
        MODE = net.minecraft.world.level.block.StructureBlock.MODE;
    }
}
