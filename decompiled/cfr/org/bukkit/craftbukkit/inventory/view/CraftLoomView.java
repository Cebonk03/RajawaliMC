/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.inventory.view;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.inventory.LoomMenu;
import net.minecraft.world.level.block.entity.BannerPattern;
import org.bukkit.block.banner.PatternType;
import org.bukkit.craftbukkit.block.banner.CraftPatternType;
import org.bukkit.craftbukkit.inventory.CraftInventoryView;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.LoomInventory;
import org.bukkit.inventory.view.LoomView;

public class CraftLoomView
extends CraftInventoryView<LoomMenu, LoomInventory>
implements LoomView {
    private static transient /* synthetic */ String tUHrsQmDOt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftLoomView(HumanEntity player, LoomInventory viewing, LoomMenu container) {
        super(player, viewing, container);
    }

    @Override
    public List<PatternType> getSelectablePatterns() {
        List<Holder<BannerPattern>> selectablePatterns = ((LoomMenu)this.container).getSelectablePatterns();
        ArrayList<PatternType> patternTypes = new ArrayList<PatternType>(selectablePatterns.size());
        for (Holder<BannerPattern> selectablePattern : selectablePatterns) {
            patternTypes.add(CraftPatternType.minecraftHolderToBukkit(selectablePattern));
        }
        return patternTypes;
    }

    @Override
    public int getSelectedPatternIndex() {
        return ((LoomMenu)this.container).getSelectedBannerPatternIndex();
    }
}

