// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import com.google.common.base.Preconditions;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.TestBlockMode;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.TestBlock;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftTestBlock extends CraftBlockData implements TestBlock
{
    private static final EnumProperty<TestBlockMode> MODE;
    
    public CraftTestBlock(final BlockState state) {
        super(state);
    }
    
    @Override
    public Mode getMode() {
        return this.get(CraftTestBlock.MODE, Mode.class);
    }
    
    @Override
    public void setMode(final Mode mode) {
        Preconditions.checkArgument(mode != null, (Object)"mode cannot be null!");
        this.set(CraftTestBlock.MODE, (Enum<Enum>)mode);
    }
    
    static {
        MODE = net.minecraft.world.level.block.TestBlock.MODE;
    }
}
