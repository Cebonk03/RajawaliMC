// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.JigsawBlock;
import com.google.common.base.Preconditions;
import org.bukkit.block.Orientation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.FrontAndTop;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.Jigsaw;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftJigsaw extends CraftBlockData implements Jigsaw
{
    private static final EnumProperty<FrontAndTop> ORIENTATION;
    
    public CraftJigsaw(final BlockState state) {
        super(state);
    }
    
    @Override
    public org.bukkit.block.Orientation getOrientation() {
        return this.get(CraftJigsaw.ORIENTATION, org.bukkit.block.Orientation.class);
    }
    
    @Override
    public void setOrientation(final org.bukkit.block.Orientation orientation) {
        Preconditions.checkArgument(orientation != null, (Object)"orientation cannot be null!");
        this.set(CraftJigsaw.ORIENTATION, (Enum<Enum>)orientation);
    }
    
    static {
        ORIENTATION = JigsawBlock.ORIENTATION;
    }
}
