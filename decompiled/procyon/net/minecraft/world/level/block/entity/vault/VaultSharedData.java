// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity.vault;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.UUIDUtil;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import java.util.Collection;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import java.util.UUID;
import java.util.Set;
import net.minecraft.world.item.ItemStack;
import com.mojang.serialization.Codec;

public class VaultSharedData
{
    static final String TAG_NAME = "shared_data";
    static Codec<VaultSharedData> CODEC;
    private ItemStack displayItem;
    private Set<UUID> connectedPlayers;
    private double connectedParticlesRange;
    boolean isDirty;
    
    VaultSharedData(final ItemStack displayItem, final Set<UUID> connectedPlayers, final double connectedParticlesRange) {
        this.displayItem = ItemStack.EMPTY;
        this.connectedPlayers = new ObjectLinkedOpenHashSet<UUID>();
        this.connectedParticlesRange = VaultConfig.DEFAULT.deactivationRange();
        this.displayItem = displayItem;
        this.connectedPlayers.addAll(connectedPlayers);
        this.connectedParticlesRange = connectedParticlesRange;
    }
    
    VaultSharedData() {
        this.displayItem = ItemStack.EMPTY;
        this.connectedPlayers = new ObjectLinkedOpenHashSet<UUID>();
        this.connectedParticlesRange = VaultConfig.DEFAULT.deactivationRange();
    }
    
    public ItemStack getDisplayItem() {
        return this.displayItem;
    }
    
    public boolean hasDisplayItem() {
        return !this.displayItem.isEmpty();
    }
    
    public void setDisplayItem(final ItemStack displayItem) {
        if (!ItemStack.matches(this.displayItem, displayItem)) {
            this.displayItem = displayItem.copy();
            this.markDirty();
        }
    }
    
    boolean hasConnectedPlayers() {
        return !this.connectedPlayers.isEmpty();
    }
    
    public Set<UUID> getConnectedPlayers() {
        return this.connectedPlayers;
    }
    
    double connectedParticlesRange() {
        return this.connectedParticlesRange;
    }
    
    void updateConnectedPlayersWithinRange(final ServerLevel level, final BlockPos pos, final VaultServerData serverData, final VaultConfig config, final double deactivationRange) {
        final Set<UUID> set = new ObjectOpenHashSet<UUID>();
        for (final UUID uuid : config.playerDetector().detect(level, config.entitySelector(), pos, deactivationRange, false)) {
            if (!serverData.getRewardedPlayers().contains(uuid)) {
                set.add(uuid);
            }
        }
        if (!this.connectedPlayers.equals(set)) {
            this.connectedPlayers = set;
            this.markDirty();
        }
    }
    
    private void markDirty() {
        this.isDirty = true;
    }
    
    void set(final VaultSharedData other) {
        this.displayItem = other.displayItem;
        this.connectedPlayers = other.connectedPlayers;
        this.connectedParticlesRange = other.connectedParticlesRange;
    }
    
    static {
        VaultSharedData.CODEC = RecordCodecBuilder.create(instance -> instance.group(ItemStack.lenientOptionalFieldOf("display_item").forGetter(vaultSharedData -> vaultSharedData.displayItem), UUIDUtil.CODEC_LINKED_SET.lenientOptionalFieldOf("connected_players", Set.of()).forGetter(vaultSharedData -> vaultSharedData.connectedPlayers), Codec.DOUBLE.lenientOptionalFieldOf("connected_particles_range", VaultConfig.DEFAULT.deactivationRange()).forGetter(vaultSharedData -> vaultSharedData.connectedParticlesRange)).apply(instance, VaultSharedData::new));
    }
}
