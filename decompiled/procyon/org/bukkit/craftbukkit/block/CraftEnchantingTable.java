// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.block.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.EnchantingTable;
import net.minecraft.world.level.block.entity.EnchantingTableBlockEntity;

public class CraftEnchantingTable extends CraftBlockEntityState<EnchantingTableBlockEntity> implements EnchantingTable
{
    public CraftEnchantingTable(final World world, final EnchantingTableBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftEnchantingTable(final CraftEnchantingTable state, final Location location) {
        super(state, location);
    }
    
    @Override
    public Component customName() {
        final EnchantingTableBlockEntity enchantingTable = this.getSnapshot();
        return enchantingTable.hasCustomName() ? PaperAdventure.asAdventure(enchantingTable.getCustomName()) : null;
    }
    
    @Override
    public void customName(final Component customName) {
        this.getSnapshot().setCustomName((customName != null) ? PaperAdventure.asVanilla(customName) : null);
    }
    
    @Override
    public String getCustomName() {
        final EnchantingTableBlockEntity enchant = this.getSnapshot();
        return enchant.hasCustomName() ? CraftChatMessage.fromComponent(enchant.getCustomName()) : null;
    }
    
    @Override
    public void setCustomName(final String name) {
        this.getSnapshot().setCustomName(CraftChatMessage.fromStringOrNull(name));
    }
    
    public void applyTo(final EnchantingTableBlockEntity blockEntity) {
        super.applyTo(blockEntity);
        if (!this.getSnapshot().hasCustomName()) {
            blockEntity.setCustomName(null);
        }
    }
    
    @Override
    public CraftEnchantingTable copy() {
        return new CraftEnchantingTable(this, null);
    }
    
    @Override
    public CraftEnchantingTable copy(final Location location) {
        return new CraftEnchantingTable(this, location);
    }
}
