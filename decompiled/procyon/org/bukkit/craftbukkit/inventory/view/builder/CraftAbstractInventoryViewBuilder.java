// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory.view.builder;

import net.minecraft.world.inventory.AbstractContainerMenu;
import io.papermc.paper.adventure.PaperAdventure;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import com.google.common.base.Preconditions;
import org.bukkit.entity.HumanEntity;
import net.kyori.adventure.text.Component;
import net.minecraft.world.inventory.MenuType;
import org.bukkit.inventory.view.builder.InventoryViewBuilder;
import org.bukkit.inventory.InventoryView;

public abstract class CraftAbstractInventoryViewBuilder<V extends InventoryView> implements InventoryViewBuilder<V>
{
    protected final MenuType<?> handle;
    protected boolean checkReachable;
    protected Component title;
    protected net.minecraft.network.chat.Component defaultTitle;
    
    public CraftAbstractInventoryViewBuilder(final MenuType<?> handle) {
        this.checkReachable = false;
        this.title = null;
        this.defaultTitle = null;
        this.handle = handle;
    }
    
    @Override
    public InventoryViewBuilder<V> title(final Component title) {
        this.title = title;
        return this;
    }
    
    @Override
    public V build(final HumanEntity player) {
        Preconditions.checkArgument(player != null, (Object)"The given player must not be null");
        Preconditions.checkArgument(player instanceof CraftHumanEntity, (Object)"The given player must be a CraftHumanEntity");
        final CraftHumanEntity craftHuman = (CraftHumanEntity)player;
        Preconditions.checkArgument(craftHuman.getHandle() instanceof ServerPlayer, (Object)"The given player must be an ServerPlayer");
        final ServerPlayer serverPlayer = (ServerPlayer)craftHuman.getHandle();
        final AbstractContainerMenu container = this.buildContainer(serverPlayer);
        container.checkReachable = this.checkReachable;
        container.setTitle((this.title != null) ? PaperAdventure.asVanilla(this.title) : this.defaultTitle);
        return (V)container.getBukkitView();
    }
    
    protected abstract AbstractContainerMenu buildContainer(final ServerPlayer p0);
}
