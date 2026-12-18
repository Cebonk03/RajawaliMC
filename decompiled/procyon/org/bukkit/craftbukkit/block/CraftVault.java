// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.block.BlockState;
import java.util.Set;
import com.google.common.collect.ImmutableSet;
import java.util.UUID;
import java.util.Collection;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.resources.ResourceKey;
import org.bukkit.craftbukkit.CraftLootTable;
import org.bukkit.loot.LootTable;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import net.minecraft.world.level.block.entity.vault.VaultConfig;
import com.google.common.base.Preconditions;
import org.bukkit.Location;
import org.bukkit.World;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.Vault;
import net.minecraft.world.level.block.entity.vault.VaultBlockEntity;

@NullMarked
public class CraftVault extends CraftBlockEntityState<VaultBlockEntity> implements Vault
{
    public CraftVault(final World world, final VaultBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftVault(final CraftVault state, final Location location) {
        super(state, location);
    }
    
    @Override
    public CraftVault copy() {
        return new CraftVault(this, null);
    }
    
    @Override
    public CraftVault copy(final Location location) {
        return new CraftVault(this, location);
    }
    
    @Override
    public double getActivationRange() {
        return this.getSnapshot().getConfig().activationRange();
    }
    
    @Override
    public void setActivationRange(final double activationRange) {
        Preconditions.checkArgument(Double.isFinite(activationRange), (Object)"activation range must not be NaN or infinite");
        Preconditions.checkArgument(activationRange <= this.getDeactivationRange(), "New activation range (%s) must be less or equal to deactivation range (%s)", (Object)activationRange, this.getDeactivationRange());
        final VaultConfig config = this.getSnapshot().getConfig();
        this.getSnapshot().setConfig(new VaultConfig(config.lootTable(), activationRange, config.deactivationRange(), config.keyItem(), config.overrideLootTableToDisplay()));
    }
    
    @Override
    public double getDeactivationRange() {
        return this.getSnapshot().getConfig().deactivationRange();
    }
    
    @Override
    public void setDeactivationRange(final double deactivationRange) {
        Preconditions.checkArgument(Double.isFinite(deactivationRange), (Object)"deactivation range must not be NaN or infinite");
        Preconditions.checkArgument(deactivationRange >= this.getActivationRange(), "New deactivation range (%s) must be more or equal to activation range (%s)", (Object)deactivationRange, this.getActivationRange());
        final VaultConfig config = this.getSnapshot().getConfig();
        this.getSnapshot().setConfig(new VaultConfig(config.lootTable(), config.activationRange(), deactivationRange, config.keyItem(), config.overrideLootTableToDisplay()));
    }
    
    @Override
    public ItemStack getKeyItem() {
        return this.getSnapshot().getConfig().keyItem().asBukkitCopy();
    }
    
    @Override
    public void setKeyItem(final ItemStack key) {
        Preconditions.checkArgument(key != null, (Object)"key must not be null");
        final VaultConfig config = this.getSnapshot().getConfig();
        this.getSnapshot().setConfig(new VaultConfig(config.lootTable(), config.activationRange(), config.deactivationRange(), CraftItemStack.asNMSCopy(key), config.overrideLootTableToDisplay()));
    }
    
    @Override
    public LootTable getLootTable() {
        return CraftLootTable.minecraftToBukkit(this.getSnapshot().getConfig().lootTable());
    }
    
    @Override
    public void setLootTable(final LootTable lootTable) {
        final ResourceKey<net.minecraft.world.level.storage.loot.LootTable> lootTableKey = CraftLootTable.bukkitToMinecraft(lootTable);
        Preconditions.checkArgument(lootTableKey != null, (Object)"lootTable must not be null");
        final VaultConfig config = this.getSnapshot().getConfig();
        this.getSnapshot().setConfig(new VaultConfig(lootTableKey, config.activationRange(), config.deactivationRange(), config.keyItem(), config.overrideLootTableToDisplay()));
    }
    
    @Override
    public LootTable getDisplayedLootTable() {
        return this.getSnapshot().getConfig().overrideLootTableToDisplay().map((Function<? super ResourceKey<net.minecraft.world.level.storage.loot.LootTable>, ? extends LootTable>)CraftLootTable::minecraftToBukkit).orElse(null);
    }
    
    @Override
    public void setDisplayedLootTable(final LootTable lootTable) {
        final VaultConfig config = this.getSnapshot().getConfig();
        this.getSnapshot().setConfig(new VaultConfig(config.lootTable(), config.activationRange(), config.deactivationRange(), config.keyItem(), Optional.ofNullable(CraftLootTable.bukkitToMinecraft(lootTable))));
    }
    
    @Override
    public long getNextStateUpdateTime() {
        return this.getSnapshot().serverData.stateUpdatingResumesAt();
    }
    
    @Override
    public void setNextStateUpdateTime(final long nextStateUpdateTime) {
        this.getSnapshot().serverData.pauseStateUpdatingUntil(nextStateUpdateTime);
    }
    
    @Override
    public Collection<UUID> getRewardedPlayers() {
        return (Collection<UUID>)ImmutableSet.copyOf((Collection<?>)this.getSnapshot().serverData.getRewardedPlayers());
    }
    
    @Override
    public boolean addRewardedPlayer(final UUID playerUUID) {
        Preconditions.checkArgument(playerUUID != null, (Object)"playerUUID must not be null");
        return this.getSnapshot().serverData.addToRewardedPlayers(playerUUID);
    }
    
    @Override
    public boolean removeRewardedPlayer(final UUID playerUUID) {
        Preconditions.checkArgument(playerUUID != null, (Object)"playerUUID must not be null");
        return this.getSnapshot().serverData.removeFromRewardedPlayers(playerUUID);
    }
    
    @Override
    public boolean hasRewardedPlayer(final UUID playerUUID) {
        return this.getSnapshot().serverData.getRewardedPlayers().contains(playerUUID);
    }
    
    @Override
    public Set<UUID> getConnectedPlayers() {
        return (Set<UUID>)ImmutableSet.copyOf((Collection<?>)this.getSnapshot().getSharedData().getConnectedPlayers());
    }
    
    @Override
    public boolean hasConnectedPlayer(final UUID playerUUID) {
        return this.getSnapshot().getSharedData().getConnectedPlayers().contains(playerUUID);
    }
    
    @Override
    public ItemStack getDisplayedItem() {
        return CraftItemStack.asBukkitCopy(this.getSnapshot().getSharedData().getDisplayItem());
    }
    
    @Override
    public void setDisplayedItem(final ItemStack displayedItem) {
        Preconditions.checkArgument(displayedItem != null, (Object)"displayedItem must not be null");
        this.getSnapshot().getSharedData().setDisplayItem(CraftItemStack.asNMSCopy(displayedItem));
    }
}
