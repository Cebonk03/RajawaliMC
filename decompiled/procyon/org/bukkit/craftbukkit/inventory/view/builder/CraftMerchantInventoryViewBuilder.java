// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory.view.builder;

import org.bukkit.inventory.view.builder.InventoryViewBuilder;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import io.papermc.paper.adventure.PaperAdventure;
import net.minecraft.world.inventory.MerchantMenu;
import org.bukkit.craftbukkit.inventory.CraftMerchantCustom;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import com.google.common.base.Preconditions;
import org.bukkit.entity.HumanEntity;
import org.bukkit.craftbukkit.inventory.CraftMerchant;
import net.kyori.adventure.text.Component;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.trading.Merchant;
import org.bukkit.inventory.view.builder.MerchantInventoryViewBuilder;
import org.bukkit.inventory.InventoryView;

public class CraftMerchantInventoryViewBuilder<V extends InventoryView> extends CraftAbstractInventoryViewBuilder<V> implements MerchantInventoryViewBuilder<V>
{
    private Merchant merchant;
    
    public CraftMerchantInventoryViewBuilder(final MenuType<?> handle) {
        super(handle);
    }
    
    @Override
    public MerchantInventoryViewBuilder<V> title(final Component title) {
        return (MerchantInventoryViewBuilder)super.title(title);
    }
    
    @Override
    public MerchantInventoryViewBuilder<V> merchant(final org.bukkit.inventory.Merchant merchant) {
        this.merchant = ((CraftMerchant)merchant).getMerchant();
        return this;
    }
    
    @Override
    public MerchantInventoryViewBuilder<V> checkReachable(final boolean checkReachable) {
        super.checkReachable = checkReachable;
        return this;
    }
    
    @Override
    public V build(final HumanEntity player) {
        Preconditions.checkArgument(player != null, (Object)"The given player must not be null");
        Preconditions.checkArgument(player instanceof CraftHumanEntity, (Object)"The given player must be a CraftHumanEntity");
        final CraftHumanEntity craftHuman = (CraftHumanEntity)player;
        Preconditions.checkArgument(craftHuman.getHandle() instanceof ServerPlayer, (Object)"The given player must be an ServerPlayer");
        final ServerPlayer serverPlayer = (ServerPlayer)craftHuman.getHandle();
        if (this.merchant == null) {
            this.merchant = ((super.title == null) ? new CraftMerchantCustom().getMerchant() : new CraftMerchantCustom(super.title).getMerchant());
        }
        final MerchantMenu container = new MerchantMenu(serverPlayer.nextContainerCounter(), serverPlayer.getInventory(), this.merchant);
        container.checkReachable = super.checkReachable;
        this.setDefaultTitle(this.merchant);
        container.setTitle((super.title != null) ? PaperAdventure.asVanilla(super.title) : super.defaultTitle);
        return (V)container.getBukkitView();
    }
    
    private void setDefaultTitle(final Merchant merchant) {
        if (merchant instanceof final AbstractVillager villager) {
            super.defaultTitle = villager.getDisplayName();
        }
        else {
            if (!(merchant instanceof CraftMerchantCustom.MinecraftMerchant)) {
                throw new IllegalStateException("Provided merchant during MenuType creation can not find a default title! This is a bug!");
            }
            final CraftMerchantCustom.MinecraftMerchant custom = (CraftMerchantCustom.MinecraftMerchant)merchant;
            super.defaultTitle = custom.getScoreboardDisplayName();
        }
    }
    
    @Override
    protected AbstractContainerMenu buildContainer(final ServerPlayer player) {
        throw new UnsupportedOperationException("buildContainer is not supported for CraftMerchantInventoryViewBuilder");
    }
    
    @Override
    public MerchantInventoryViewBuilder<V> copy() {
        final CraftMerchantInventoryViewBuilder<V> copy = new CraftMerchantInventoryViewBuilder<V>(super.handle);
        copy.checkReachable = super.checkReachable;
        copy.merchant = this.merchant;
        copy.title = super.title;
        return copy;
    }
}
