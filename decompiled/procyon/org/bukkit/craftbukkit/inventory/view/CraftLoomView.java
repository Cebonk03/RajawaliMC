// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory.view;

import java.util.Iterator;
import org.bukkit.craftbukkit.block.banner.CraftPatternType;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.core.Holder;
import java.util.ArrayList;
import org.bukkit.block.banner.PatternType;
import java.util.List;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.view.LoomView;
import org.bukkit.inventory.LoomInventory;
import net.minecraft.world.inventory.LoomMenu;
import org.bukkit.craftbukkit.inventory.CraftInventoryView;

public class CraftLoomView extends CraftInventoryView<LoomMenu, LoomInventory> implements LoomView
{
    public CraftLoomView(final HumanEntity player, final LoomInventory viewing, final LoomMenu container) {
        super(player, viewing, container);
    }
    
    @Override
    public List<PatternType> getSelectablePatterns() {
        final List<Holder<BannerPattern>> selectablePatterns = ((LoomMenu)super.container).getSelectablePatterns();
        final List<PatternType> patternTypes = new ArrayList<PatternType>(selectablePatterns.size());
        for (final Holder<BannerPattern> selectablePattern : selectablePatterns) {
            patternTypes.add(CraftPatternType.minecraftHolderToBukkit(selectablePattern));
        }
        return patternTypes;
    }
    
    @Override
    public int getSelectedPatternIndex() {
        return ((LoomMenu)super.container).getSelectedBannerPatternIndex();
    }
}
