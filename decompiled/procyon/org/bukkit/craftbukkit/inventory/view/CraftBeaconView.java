// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory.view;

import org.jetbrains.annotations.Nullable;
import org.bukkit.craftbukkit.potion.CraftPotionEffectType;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.view.BeaconView;
import org.bukkit.inventory.BeaconInventory;
import net.minecraft.world.inventory.BeaconMenu;
import org.bukkit.craftbukkit.inventory.CraftInventoryView;

public class CraftBeaconView extends CraftInventoryView<BeaconMenu, BeaconInventory> implements BeaconView
{
    public CraftBeaconView(final HumanEntity player, final BeaconInventory viewing, final BeaconMenu container) {
        super(player, viewing, container);
    }
    
    @Override
    public int getTier() {
        return ((BeaconMenu)super.container).getLevels();
    }
    
    @Nullable
    @Override
    public PotionEffectType getPrimaryEffect() {
        return (((BeaconMenu)super.container).getPrimaryEffect() != null) ? CraftPotionEffectType.minecraftHolderToBukkit(((BeaconMenu)super.container).getPrimaryEffect()) : null;
    }
    
    @Nullable
    @Override
    public PotionEffectType getSecondaryEffect() {
        return (((BeaconMenu)super.container).getSecondaryEffect() != null) ? CraftPotionEffectType.minecraftHolderToBukkit(((BeaconMenu)super.container).getSecondaryEffect()) : null;
    }
    
    @Override
    public void setPrimaryEffect(@Nullable final PotionEffectType effectType) {
        ((BeaconMenu)super.container).setData(1, BeaconMenu.encodeEffect((effectType == null) ? null : CraftPotionEffectType.bukkitToMinecraftHolder(effectType)));
    }
    
    @Override
    public void setSecondaryEffect(@Nullable final PotionEffectType effectType) {
        ((BeaconMenu)super.container).setData(2, BeaconMenu.encodeEffect((effectType == null) ? null : CraftPotionEffectType.bukkitToMinecraftHolder(effectType)));
    }
}
