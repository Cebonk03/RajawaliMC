/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.inventory.view;

import net.minecraft.world.inventory.BeaconMenu;
import org.bukkit.craftbukkit.inventory.CraftInventoryView;
import org.bukkit.craftbukkit.potion.CraftPotionEffectType;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.BeaconInventory;
import org.bukkit.inventory.view.BeaconView;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.Nullable;

public class CraftBeaconView
extends CraftInventoryView<BeaconMenu, BeaconInventory>
implements BeaconView {
    private static transient /* synthetic */ String oUzTqiZRFg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftBeaconView(HumanEntity player, BeaconInventory viewing, BeaconMenu container) {
        super(player, viewing, container);
    }

    @Override
    public int getTier() {
        return ((BeaconMenu)this.container).getLevels();
    }

    @Override
    @Nullable
    public PotionEffectType getPrimaryEffect() {
        return ((BeaconMenu)this.container).getPrimaryEffect() != null ? CraftPotionEffectType.minecraftHolderToBukkit(((BeaconMenu)this.container).getPrimaryEffect()) : null;
    }

    @Override
    @Nullable
    public PotionEffectType getSecondaryEffect() {
        return ((BeaconMenu)this.container).getSecondaryEffect() != null ? CraftPotionEffectType.minecraftHolderToBukkit(((BeaconMenu)this.container).getSecondaryEffect()) : null;
    }

    @Override
    public void setPrimaryEffect(@Nullable PotionEffectType effectType) {
        ((BeaconMenu)this.container).setData(1, BeaconMenu.encodeEffect(effectType == null ? null : CraftPotionEffectType.bukkitToMinecraftHolder(effectType)));
    }

    @Override
    public void setSecondaryEffect(@Nullable PotionEffectType effectType) {
        ((BeaconMenu)this.container).setData(2, BeaconMenu.encodeEffect(effectType == null ? null : CraftPotionEffectType.bukkitToMinecraftHolder(effectType)));
    }
}

