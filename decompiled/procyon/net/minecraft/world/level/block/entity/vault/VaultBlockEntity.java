// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity.vault;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.LootParams;
import org.bukkit.event.block.VaultDisplayItemEvent;
import net.minecraft.resources.ResourceKey;
import org.bukkit.block.Block;
import io.papermc.paper.event.block.VaultChangeStateEvent;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.block.data.type.Vault;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.event.block.BlockDispenseLootEvent;
import net.minecraft.world.level.storage.loot.LootTable;
import java.util.List;
import java.util.function.Function;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.Vec3i;
import java.util.Iterator;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.RandomSource;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.VaultBlock;
import net.minecraft.world.level.Level;
import com.google.common.annotations.VisibleForTesting;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.Objects;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.util.Util;
import net.minecraft.nbt.Tag;
import com.mojang.serialization.DynamicOps;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;

public class VaultBlockEntity extends BlockEntity
{
    public final VaultServerData serverData;
    private final VaultSharedData sharedData;
    private final VaultClientData clientData;
    private VaultConfig config;
    
    public VaultBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.VAULT, pos, blockState);
        this.serverData = new VaultServerData();
        this.sharedData = new VaultSharedData();
        this.clientData = new VaultClientData();
        this.config = VaultConfig.DEFAULT;
    }
    
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
    
    @Override
    public CompoundTag getUpdateTag(final HolderLookup.Provider registries) {
        return Util.make(new CompoundTag(), tag -> tag.store("shared_data", VaultSharedData.CODEC, (DynamicOps<Tag>)registries.createSerializationContext((DynamicOps<Object>)NbtOps.INSTANCE), this.sharedData));
    }
    
    @Override
    protected void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        output.store("config", VaultConfig.CODEC, this.config);
        output.store("shared_data", VaultSharedData.CODEC, this.sharedData);
        output.store("server_data", VaultServerData.CODEC, this.serverData);
    }
    
    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        final Optional<VaultServerData> read = input.read("server_data", VaultServerData.CODEC);
        final VaultServerData serverData = this.serverData;
        Objects.requireNonNull(serverData);
        read.ifPresent(serverData::set);
        this.config = input.read("config", VaultConfig.CODEC).orElse(VaultConfig.DEFAULT);
        final Optional<VaultSharedData> read2 = input.read("shared_data", VaultSharedData.CODEC);
        final VaultSharedData sharedData = this.sharedData;
        Objects.requireNonNull(sharedData);
        read2.ifPresent(sharedData::set);
    }
    
    public VaultServerData getServerData() {
        return (super.level != null && !super.level.isClientSide()) ? this.serverData : null;
    }
    
    public VaultSharedData getSharedData() {
        return this.sharedData;
    }
    
    public VaultClientData getClientData() {
        return this.clientData;
    }
    
    public VaultConfig getConfig() {
        return this.config;
    }
    
    @VisibleForTesting
    public void setConfig(final VaultConfig config) {
        this.config = config;
    }
    
    public static final class Client
    {
        private static final int PARTICLE_TICK_RATE = 20;
        private static final float IDLE_PARTICLE_CHANCE = 0.5f;
        private static final float AMBIENT_SOUND_CHANCE = 0.02f;
        private static final int ACTIVATION_PARTICLE_COUNT = 20;
        private static final int DEACTIVATION_PARTICLE_COUNT = 20;
        
        public static void tick(final Level level, final BlockPos pos, final BlockState state, final VaultClientData clientData, final VaultSharedData sharedData) {
            clientData.updateDisplayItemSpin();
            if (level.getGameTime() % 20L == 0L) {
                emitConnectionParticlesForNearbyPlayers(level, pos, state, sharedData);
            }
            emitIdleParticles(level, pos, sharedData, state.getValue((Property<Boolean>)VaultBlock.OMINOUS) ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.SMALL_FLAME);
            playIdleSounds(level, pos, sharedData);
        }
        
        public static void emitActivationParticles(final Level level, final BlockPos pos, final BlockState state, final VaultSharedData sharedData, final ParticleOptions particle) {
            emitConnectionParticlesForNearbyPlayers(level, pos, state, sharedData);
            final RandomSource randomSource = level.random;
            for (int i = 0; i < 20; ++i) {
                final Vec3 vec3 = randomPosInsideCage(pos, randomSource);
                level.addParticle(ParticleTypes.SMOKE, vec3.x(), vec3.y(), vec3.z(), 0.0, 0.0, 0.0);
                level.addParticle(particle, vec3.x(), vec3.y(), vec3.z(), 0.0, 0.0, 0.0);
            }
        }
        
        public static void emitDeactivationParticles(final Level level, final BlockPos pos, final ParticleOptions particle) {
            final RandomSource randomSource = level.random;
            for (int i = 0; i < 20; ++i) {
                final Vec3 vec3 = randomPosCenterOfCage(pos, randomSource);
                final Vec3 vec4 = new Vec3(randomSource.nextGaussian() * 0.02, randomSource.nextGaussian() * 0.02, randomSource.nextGaussian() * 0.02);
                level.addParticle(particle, vec3.x(), vec3.y(), vec3.z(), vec4.x(), vec4.y(), vec4.z());
            }
        }
        
        private static void emitIdleParticles(final Level level, final BlockPos pos, final VaultSharedData sharedData, final ParticleOptions particle) {
            final RandomSource random = level.getRandom();
            if (random.nextFloat() <= 0.5f) {
                final Vec3 vec3 = randomPosInsideCage(pos, random);
                level.addParticle(ParticleTypes.SMOKE, vec3.x(), vec3.y(), vec3.z(), 0.0, 0.0, 0.0);
                if (shouldDisplayActiveEffects(sharedData)) {
                    level.addParticle(particle, vec3.x(), vec3.y(), vec3.z(), 0.0, 0.0, 0.0);
                }
            }
        }
        
        private static void emitConnectionParticlesForPlayer(final Level level, final Vec3 pos, final Player player) {
            final RandomSource randomSource = level.random;
            final Vec3 vec3 = pos.vectorTo(player.position().add(0.0, player.getBbHeight() / 2.0f, 0.0));
            for (int randomInt = Mth.nextInt(randomSource, 2, 5), i = 0; i < randomInt; ++i) {
                final Vec3 vec4 = vec3.offsetRandom(randomSource, 1.0f);
                level.addParticle(ParticleTypes.VAULT_CONNECTION, pos.x(), pos.y(), pos.z(), vec4.x(), vec4.y(), vec4.z());
            }
        }
        
        private static void emitConnectionParticlesForNearbyPlayers(final Level level, final BlockPos pos, final BlockState state, final VaultSharedData sharedData) {
            final Set<UUID> connectedPlayers = sharedData.getConnectedPlayers();
            if (!connectedPlayers.isEmpty()) {
                final Vec3 vec3 = keyholePos(pos, state.getValue(VaultBlock.FACING));
                for (final UUID uuid : connectedPlayers) {
                    final Player playerByUuid = level.getPlayerByUUID(uuid);
                    if (playerByUuid != null && isWithinConnectionRange(pos, sharedData, playerByUuid)) {
                        emitConnectionParticlesForPlayer(level, vec3, playerByUuid);
                    }
                }
            }
        }
        
        private static boolean isWithinConnectionRange(final BlockPos pos, final VaultSharedData sharedData, final Player player) {
            return player.blockPosition().distSqr(pos) <= Mth.square(sharedData.connectedParticlesRange());
        }
        
        private static void playIdleSounds(final Level level, final BlockPos pos, final VaultSharedData sharedData) {
            if (shouldDisplayActiveEffects(sharedData)) {
                final RandomSource random = level.getRandom();
                if (random.nextFloat() <= 0.02f) {
                    level.playLocalSound(pos, SoundEvents.VAULT_AMBIENT, SoundSource.BLOCKS, random.nextFloat() * 0.25f + 0.75f, random.nextFloat() + 0.5f, false);
                }
            }
        }
        
        public static boolean shouldDisplayActiveEffects(final VaultSharedData sharedData) {
            return sharedData.hasDisplayItem();
        }
        
        private static Vec3 randomPosCenterOfCage(final BlockPos pos, final RandomSource random) {
            return Vec3.atLowerCornerOf(pos).add(Mth.nextDouble(random, 0.4, 0.6), Mth.nextDouble(random, 0.4, 0.6), Mth.nextDouble(random, 0.4, 0.6));
        }
        
        private static Vec3 randomPosInsideCage(final BlockPos pos, final RandomSource random) {
            return Vec3.atLowerCornerOf(pos).add(Mth.nextDouble(random, 0.1, 0.9), Mth.nextDouble(random, 0.25, 0.75), Mth.nextDouble(random, 0.1, 0.9));
        }
        
        private static Vec3 keyholePos(final BlockPos pos, final Direction facing) {
            return Vec3.atBottomCenterOf(pos).add(facing.getStepX() * 0.5, 1.75, facing.getStepZ() * 0.5);
        }
    }
    
    public static final class Server
    {
        private static final int UNLOCKING_DELAY_TICKS = 14;
        private static final int DISPLAY_CYCLE_TICK_RATE = 20;
        private static final int INSERT_FAIL_SOUND_BUFFER_TICKS = 15;
        
        public static void tick(final ServerLevel level, final BlockPos pos, final BlockState state, final VaultConfig config, final VaultServerData serverData, final VaultSharedData sharedData) {
            final VaultState vaultState = state.getValue(VaultBlock.STATE);
            if (shouldCycleDisplayItem(level.getGameTime(), vaultState)) {
                cycleDisplayItemFromLootTable(level, vaultState, config, sharedData, pos);
            }
            BlockState blockState = state;
            if (level.getGameTime() >= serverData.stateUpdatingResumesAt()) {
                blockState = ((StateHolder<O, BlockState>)state).setValue(VaultBlock.STATE, vaultState.tickAndGetNext(level, pos, config, serverData, sharedData));
                if (state != blockState) {
                    setVaultState(level, pos, state, blockState, config, sharedData);
                }
            }
            if (serverData.isDirty || sharedData.isDirty) {
                BlockEntity.setChanged(level, pos, state);
                if (sharedData.isDirty) {
                    level.sendBlockUpdated(pos, state, blockState, 2);
                }
                serverData.isDirty = false;
                sharedData.isDirty = false;
            }
        }
        
        public static void tryInsertKey(final ServerLevel level, final BlockPos pos, final BlockState state, final VaultConfig config, final VaultServerData serverData, final VaultSharedData sharedData, final Player player, final ItemStack stack) {
            final VaultState vaultState = state.getValue(VaultBlock.STATE);
            if (canEjectReward(config, vaultState)) {
                if (!isValidToInsert(config, stack)) {
                    playInsertFailSound(level, serverData, pos, SoundEvents.VAULT_INSERT_ITEM_FAIL);
                }
                else if (serverData.hasRewardedPlayer(player)) {
                    playInsertFailSound(level, serverData, pos, SoundEvents.VAULT_REJECT_REWARDED_PLAYER);
                }
                else {
                    List<ItemStack> list = resolveItemsToEject(level, config, pos, player, stack);
                    if (!list.isEmpty()) {
                        player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
                        stack.consume(config.keyItem().getCount(), player);
                        final LootTable sourceLootTable = level.getServer().reloadableRegistries().getLootTable(config.lootTable());
                        final BlockDispenseLootEvent vaultDispenseLootEvent = CraftEventFactory.callBlockDispenseLootEvent(level, pos, player, list, sourceLootTable);
                        if (vaultDispenseLootEvent.isCancelled()) {
                            return;
                        }
                        list = vaultDispenseLootEvent.getDispensedLoot().stream().map((Function<? super Object, ? extends ItemStack>)CraftItemStack::asNMSCopy).toList();
                        unlock(level, state, pos, config, serverData, sharedData, list, player);
                        serverData.addToRewardedPlayers(player);
                        sharedData.updateConnectedPlayersWithinRange(level, pos, serverData, config, config.deactivationRange());
                    }
                }
            }
        }
        
        static void setVaultState(final ServerLevel level, final BlockPos pos, final BlockState oldState, final BlockState newState, final VaultConfig config, final VaultSharedData sharedData) {
            setVaultState(level, pos, oldState, newState, config, sharedData, null);
        }
        
        static void setVaultState(final ServerLevel level, final BlockPos pos, final BlockState oldState, final BlockState newState, final VaultConfig config, final VaultSharedData sharedData, final Player associatedPlayer) {
            final VaultState oldVaultState;
            final VaultState vaultState = oldVaultState = oldState.getValue(VaultBlock.STATE);
            final VaultState newVaultState;
            final VaultState vaultState2 = newVaultState = newState.getValue(VaultBlock.STATE);
            org.bukkit.entity.Player apiAssociatedPlayer = null;
            if (associatedPlayer != null) {
                apiAssociatedPlayer = (org.bukkit.entity.Player)associatedPlayer.getBukkitEntity();
            }
            else if (newVaultState == VaultState.ACTIVE) {
                final Set<UUID> connectedPlayers = sharedData.getConnectedPlayers();
                if (!connectedPlayers.isEmpty()) {
                    apiAssociatedPlayer = level.getCraftServer().getPlayer(connectedPlayers.iterator().next());
                }
            }
            final VaultChangeStateEvent event = new VaultChangeStateEvent(CraftBlock.at(level, pos), apiAssociatedPlayer, CraftBlockData.toBukkit(oldVaultState, Vault.State.class), CraftBlockData.toBukkit(newVaultState, Vault.State.class));
            if (!event.callEvent()) {
                return;
            }
            level.setBlock(pos, newState, 3);
            vaultState.onTransition(level, pos, vaultState2, config, sharedData, newState.getValue((Property<Boolean>)VaultBlock.OMINOUS));
        }
        
        static void cycleDisplayItemFromLootTable(final ServerLevel level, final VaultState state, final VaultConfig config, final VaultSharedData sharedData, final BlockPos pos) {
            if (!canEjectReward(config, state)) {
                sharedData.setDisplayItem(ItemStack.EMPTY);
            }
            else {
                ItemStack randomDisplayItemFromLootTable = getRandomDisplayItemFromLootTable(level, pos, config.overrideLootTableToDisplay().orElse(config.lootTable()));
                final VaultDisplayItemEvent event = CraftEventFactory.callVaultDisplayItemEvent(level, pos, randomDisplayItemFromLootTable);
                if (event.isCancelled()) {
                    return;
                }
                randomDisplayItemFromLootTable = CraftItemStack.asNMSCopy(event.getDisplayItem());
                sharedData.setDisplayItem(randomDisplayItemFromLootTable);
            }
        }
        
        private static ItemStack getRandomDisplayItemFromLootTable(final ServerLevel level, final BlockPos pos, final ResourceKey<LootTable> lootTable) {
            final LootTable lootTable2 = level.getServer().reloadableRegistries().getLootTable(lootTable);
            final LootParams lootParams = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos)).create(LootContextParamSets.VAULT);
            final List<ItemStack> randomItems = lootTable2.getRandomItems(lootParams, level.getRandom());
            return randomItems.isEmpty() ? ItemStack.EMPTY : Util.getRandom(randomItems, level.getRandom());
        }
        
        private static void unlock(final ServerLevel level, final BlockState state, final BlockPos pos, final VaultConfig config, final VaultServerData serverData, final VaultSharedData sharedData, final List<ItemStack> itemsToEject) {
            unlock(level, state, pos, config, serverData, sharedData, itemsToEject, null);
        }
        
        private static void unlock(final ServerLevel level, final BlockState state, final BlockPos pos, final VaultConfig config, final VaultServerData serverData, final VaultSharedData sharedData, final List<ItemStack> itemsToEject, final Player associatedPlayer) {
            serverData.setItemsToEject(itemsToEject);
            sharedData.setDisplayItem(serverData.getNextItemToEject());
            serverData.pauseStateUpdatingUntil(level.getGameTime() + 14L);
            setVaultState(level, pos, state, ((StateHolder<O, BlockState>)state).setValue(VaultBlock.STATE, VaultState.UNLOCKING), config, sharedData, associatedPlayer);
        }
        
        private static List<ItemStack> resolveItemsToEject(final ServerLevel level, final VaultConfig config, final BlockPos pos, final Player player, final ItemStack key) {
            final LootTable lootTable = level.getServer().reloadableRegistries().getLootTable(config.lootTable());
            final LootParams lootParams = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos)).withLuck(player.getLuck()).withParameter(LootContextParams.THIS_ENTITY, player).withParameter(LootContextParams.TOOL, key).create(LootContextParamSets.VAULT);
            return lootTable.getRandomItems(lootParams);
        }
        
        private static boolean canEjectReward(final VaultConfig config, final VaultState state) {
            return !config.keyItem().isEmpty() && state != VaultState.INACTIVE;
        }
        
        private static boolean isValidToInsert(final VaultConfig config, final ItemStack stack) {
            return ItemStack.isSameItemSameComponents(stack, config.keyItem()) && stack.getCount() >= config.keyItem().getCount();
        }
        
        private static boolean shouldCycleDisplayItem(final long gameTime, final VaultState state) {
            return gameTime % 20L == 0L && state == VaultState.ACTIVE;
        }
        
        private static void playInsertFailSound(final ServerLevel level, final VaultServerData serverData, final BlockPos pos, final SoundEvent sound) {
            if (level.getGameTime() >= serverData.getLastInsertFailTimestamp() + 15L) {
                level.playSound(null, pos, sound, SoundSource.BLOCKS);
                serverData.setLastInsertFailTimestamp(level.getGameTime());
            }
        }
    }
}
