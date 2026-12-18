// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity.vault;

import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.UUIDUtil;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Mth;
import java.util.Objects;
import java.util.Iterator;
import com.google.common.annotations.VisibleForTesting;
import net.minecraft.world.entity.player.Player;
import java.util.Collection;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import net.minecraft.world.item.ItemStack;
import java.util.List;
import java.util.UUID;
import java.util.Set;
import com.mojang.serialization.Codec;

public class VaultServerData
{
    static final String TAG_NAME = "server_data";
    static Codec<VaultServerData> CODEC;
    private static final int MAX_REWARD_PLAYERS = 128;
    private final Set<UUID> rewardedPlayers;
    private long stateUpdatingResumesAt;
    private final List<ItemStack> itemsToEject;
    private long lastInsertFailTimestamp;
    private int totalEjectionsNeeded;
    boolean isDirty;
    
    VaultServerData(final Set<UUID> rewardedPlayers, final long stateUpdatingResumesAt, final List<ItemStack> itemsToEject, final int totalEjectionsNeeded) {
        this.rewardedPlayers = new ObjectLinkedOpenHashSet<UUID>();
        this.itemsToEject = new ObjectArrayList<ItemStack>();
        this.rewardedPlayers.addAll(rewardedPlayers);
        this.stateUpdatingResumesAt = stateUpdatingResumesAt;
        this.itemsToEject.addAll(itemsToEject);
        this.totalEjectionsNeeded = totalEjectionsNeeded;
    }
    
    VaultServerData() {
        this.rewardedPlayers = new ObjectLinkedOpenHashSet<UUID>();
        this.itemsToEject = new ObjectArrayList<ItemStack>();
    }
    
    void setLastInsertFailTimestamp(final long lastInsertFailTimestamp) {
        this.lastInsertFailTimestamp = lastInsertFailTimestamp;
    }
    
    long getLastInsertFailTimestamp() {
        return this.lastInsertFailTimestamp;
    }
    
    public Set<UUID> getRewardedPlayers() {
        return this.rewardedPlayers;
    }
    
    boolean hasRewardedPlayer(final Player player) {
        return this.rewardedPlayers.contains(player.getUUID());
    }
    
    @VisibleForTesting
    public void addToRewardedPlayers(final Player player) {
        this.addToRewardedPlayers(player.getUUID());
    }
    
    public boolean addToRewardedPlayers(final UUID player) {
        final boolean removed = this.rewardedPlayers.add(player);
        if (this.rewardedPlayers.size() > 128) {
            final Iterator<UUID> iterator = this.rewardedPlayers.iterator();
            if (iterator.hasNext()) {
                iterator.next();
                iterator.remove();
            }
        }
        this.markChanged();
        return removed;
    }
    
    public long stateUpdatingResumesAt() {
        return this.stateUpdatingResumesAt;
    }
    
    public void pauseStateUpdatingUntil(final long time) {
        this.stateUpdatingResumesAt = time;
        this.markChanged();
    }
    
    List<ItemStack> getItemsToEject() {
        return this.itemsToEject;
    }
    
    void markEjectionFinished() {
        this.totalEjectionsNeeded = 0;
        this.markChanged();
    }
    
    void setItemsToEject(final List<ItemStack> itemsToEject) {
        this.itemsToEject.clear();
        this.itemsToEject.addAll(itemsToEject);
        this.totalEjectionsNeeded = this.itemsToEject.size();
        this.markChanged();
    }
    
    ItemStack getNextItemToEject() {
        return this.itemsToEject.isEmpty() ? ItemStack.EMPTY : Objects.requireNonNullElse(this.itemsToEject.get(this.itemsToEject.size() - 1), ItemStack.EMPTY);
    }
    
    ItemStack popNextItemToEject() {
        if (this.itemsToEject.isEmpty()) {
            return ItemStack.EMPTY;
        }
        this.markChanged();
        return Objects.requireNonNullElse(this.itemsToEject.remove(this.itemsToEject.size() - 1), ItemStack.EMPTY);
    }
    
    void set(final VaultServerData other) {
        this.stateUpdatingResumesAt = other.stateUpdatingResumesAt();
        this.itemsToEject.clear();
        this.itemsToEject.addAll(other.itemsToEject);
        this.rewardedPlayers.clear();
        this.rewardedPlayers.addAll(other.rewardedPlayers);
    }
    
    private void markChanged() {
        this.isDirty = true;
    }
    
    public float ejectionProgress() {
        return (this.totalEjectionsNeeded == 1) ? 1.0f : (1.0f - Mth.inverseLerp((float)this.getItemsToEject().size(), 1.0f, (float)this.totalEjectionsNeeded));
    }
    
    public boolean removeFromRewardedPlayers(final UUID uuid) {
        if (this.rewardedPlayers.remove(uuid)) {
            this.markChanged();
            return true;
        }
        return false;
    }
    
    static {
        VaultServerData.CODEC = RecordCodecBuilder.create(instance -> instance.group(UUIDUtil.CODEC_LINKED_SET.lenientOptionalFieldOf("rewarded_players", Set.of()).forGetter(vaultServerData -> vaultServerData.rewardedPlayers), Codec.LONG.lenientOptionalFieldOf("state_updating_resumes_at", 0L).forGetter(vaultServerData -> vaultServerData.stateUpdatingResumesAt), ItemStack.CODEC.listOf().lenientOptionalFieldOf("items_to_eject", List.of()).forGetter(vaultServerData -> vaultServerData.itemsToEject), Codec.INT.lenientOptionalFieldOf("total_ejections_needed", 0).forGetter(vaultServerData -> vaultServerData.totalEjectionsNeeded)).apply(instance, VaultServerData::new));
    }
}
