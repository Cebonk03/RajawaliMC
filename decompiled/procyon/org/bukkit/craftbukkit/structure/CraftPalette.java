// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.structure;

import java.util.Iterator;
import org.bukkit.craftbukkit.block.CraftBlockStates;
import java.util.ArrayList;
import org.bukkit.block.BlockState;
import java.util.List;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.bukkit.structure.Palette;

public class CraftPalette implements Palette
{
    private final StructureTemplate.Palette palette;
    private final RegistryAccess registry;
    
    public CraftPalette(final StructureTemplate.Palette palette, final RegistryAccess registry) {
        this.palette = palette;
        this.registry = registry;
    }
    
    @Override
    public List<BlockState> getBlocks() {
        final List<BlockState> blocks = new ArrayList<BlockState>(this.palette.blocks().size());
        for (final StructureTemplate.StructureBlockInfo blockInfo : this.palette.blocks()) {
            blocks.add(CraftBlockStates.getBlockState(this.registry, blockInfo.pos(), blockInfo.state(), blockInfo.nbt()));
        }
        return blocks;
    }
    
    @Override
    public int getBlockCount() {
        return this.palette.blocks().size();
    }
}
