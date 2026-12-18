// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory.view.builder;

import org.bukkit.inventory.view.builder.InventoryViewBuilder;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.inventory.MenuType;
import org.bukkit.inventory.InventoryView;

public class CraftStandardInventoryViewBuilder<V extends InventoryView> extends CraftAbstractInventoryViewBuilder<V>
{
    public CraftStandardInventoryViewBuilder(final MenuType<?> handle) {
        super(handle);
        super.defaultTitle = ChestBlockEntity.DEFAULT_NAME;
    }
    
    @Override
    protected AbstractContainerMenu buildContainer(final ServerPlayer player) {
        return (AbstractContainerMenu)super.handle.create(player.nextContainerCounter(), player.getInventory());
    }
    
    @Override
    public InventoryViewBuilder<V> copy() {
        final CraftStandardInventoryViewBuilder<V> copy = new CraftStandardInventoryViewBuilder<V>(super.handle);
        copy.title = super.title;
        return copy;
    }
}
