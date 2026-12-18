// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import com.mojang.logging.LogUtils;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.feature.Feature;
import java.util.Iterator;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.data.worldgen.features.EndFeatures;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.levelgen.feature.configurations.EndGatewayConfiguration;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import java.util.function.Predicate;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import org.slf4j.Logger;

public class TheEndGatewayBlockEntity extends TheEndPortalBlockEntity
{
    private static final Logger LOGGER;
    private static final int SPAWN_TIME = 200;
    private static final int COOLDOWN_TIME = 40;
    private static final int ATTENTION_INTERVAL = 2400;
    private static final int EVENT_COOLDOWN = 1;
    private static final int GATEWAY_HEIGHT_ABOVE_SURFACE = 10;
    private static final long DEFAULT_AGE = 0L;
    private static final boolean DEFAULT_EXACT_TELEPORT = false;
    public long age;
    private int teleportCooldown;
    public BlockPos exitPortal;
    public boolean exactTeleport;
    
    public TheEndGatewayBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.END_GATEWAY, pos, blockState);
        this.age = 0L;
        this.exactTeleport = false;
    }
    
    @Override
    protected void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        output.putLong("Age", this.age);
        output.storeNullable("exit_portal", BlockPos.CODEC, this.exitPortal);
        if (this.exactTeleport) {
            output.putBoolean("ExactTeleport", true);
        }
    }
    
    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.age = input.getLongOr("Age", 0L);
        this.exitPortal = input.read("exit_portal", BlockPos.CODEC).filter(Level::isInSpawnableBounds).orElse(null);
        this.exactTeleport = input.getBooleanOr("ExactTeleport", false);
    }
    
    public static void beamAnimationTick(final Level level, final BlockPos pos, final BlockState state, final TheEndGatewayBlockEntity blockEntity) {
        ++blockEntity.age;
        if (blockEntity.isCoolingDown()) {
            --blockEntity.teleportCooldown;
        }
    }
    
    public static void portalTick(final Level level, final BlockPos pos, final BlockState state, final TheEndGatewayBlockEntity blockEntity) {
        final boolean isSpawning = blockEntity.isSpawning();
        final boolean isCoolingDown = blockEntity.isCoolingDown();
        ++blockEntity.age;
        if (isCoolingDown) {
            --blockEntity.teleportCooldown;
        }
        else if (blockEntity.age % 2400L == 0L) {
            triggerCooldown(level, pos, state, blockEntity);
        }
        if (isSpawning != blockEntity.isSpawning() || isCoolingDown != blockEntity.isCoolingDown()) {
            BlockEntity.setChanged(level, pos, state);
        }
    }
    
    public boolean isSpawning() {
        return this.age < 200L;
    }
    
    public boolean isCoolingDown() {
        return this.teleportCooldown > 0;
    }
    
    public float getSpawnPercent(final float partialTick) {
        return Mth.clamp((this.age + partialTick) / 200.0f, 0.0f, 1.0f);
    }
    
    public float getCooldownPercent(final float partialTick) {
        return 1.0f - Mth.clamp((this.teleportCooldown - partialTick) / 40.0f, 0.0f, 1.0f);
    }
    
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
    
    @Override
    public CompoundTag getUpdateTag(final HolderLookup.Provider registries) {
        return this.saveCustomOnly(registries);
    }
    
    public static void triggerCooldown(final Level level, final BlockPos pos, final BlockState state, final TheEndGatewayBlockEntity blockEntity) {
        if (!level.isClientSide()) {
            blockEntity.teleportCooldown = 40;
            level.blockEvent(pos, state.getBlock(), 1, 0);
            BlockEntity.setChanged(level, pos, state);
        }
    }
    
    @Override
    public boolean triggerEvent(final int id, final int type) {
        if (id == 1) {
            this.teleportCooldown = 40;
            return true;
        }
        return super.triggerEvent(id, type);
    }
    
    public Vec3 getPortalPosition(final ServerLevel level, final BlockPos pos) {
        if (this.exitPortal == null && level.getTypeKey() == LevelStem.END) {
            BlockPos blockPos = findOrCreateValidTeleportPos(level, pos);
            blockPos = blockPos.above(10);
            TheEndGatewayBlockEntity.LOGGER.debug("Creating portal at {}", blockPos);
            spawnGatewayPortal(level, blockPos, EndGatewayConfiguration.knownExit(pos, false));
            this.setExitPosition(blockPos, this.exactTeleport);
        }
        if (this.exitPortal != null) {
            final BlockPos blockPos = this.exactTeleport ? this.exitPortal : findExitPosition(level, this.exitPortal);
            return blockPos.getBottomCenter();
        }
        return null;
    }
    
    private static BlockPos findExitPosition(final Level level, final BlockPos pos) {
        final BlockPos blockPos = findTallestBlock(level, pos.offset(0, 2, 0), 5, false);
        TheEndGatewayBlockEntity.LOGGER.debug("Best exit position for portal at {} is {}", pos, blockPos);
        return blockPos.above();
    }
    
    private static BlockPos findOrCreateValidTeleportPos(final ServerLevel level, final BlockPos pos) {
        final Vec3 vec3 = findExitPortalXZPosTentative(level, pos);
        final LevelChunk chunk = getChunk(level, vec3);
        BlockPos blockPos = findValidSpawnInChunk(chunk);
        if (blockPos == null) {
            final BlockPos blockPos2 = BlockPos.containing(vec3.x + 0.5, 75.0, vec3.z + 0.5);
            TheEndGatewayBlockEntity.LOGGER.debug("Failed to find a suitable block to teleport to, spawning an island on {}", blockPos2);
            level.registryAccess().lookup((ResourceKey<? extends Registry<?>>)Registries.CONFIGURED_FEATURE).flatMap(registry -> registry.get(EndFeatures.END_ISLAND)).ifPresent(reference -> reference.value().place(level, level.getChunkSource().getGenerator(), RandomSource.create(blockPos1.asLong()), blockPos1));
            blockPos = blockPos2;
        }
        else {
            TheEndGatewayBlockEntity.LOGGER.debug("Found suitable block to teleport to: {}", blockPos);
        }
        return findTallestBlock(level, blockPos, 16, true);
    }
    
    private static Vec3 findExitPortalXZPosTentative(final ServerLevel level, final BlockPos pos) {
        final Vec3 vec3 = new Vec3(pos.getX(), 0.0, pos.getZ()).normalize();
        final int i = 1024;
        Vec3 vec4 = vec3.scale(1024.0);
        for (int i2 = 16; !isChunkEmpty(level, vec4) && i2-- > 0; vec4 = vec4.add(vec3.scale(-16.0))) {
            TheEndGatewayBlockEntity.LOGGER.debug("Skipping backwards past nonempty chunk at {}", vec4);
        }
        for (int var6 = 16; isChunkEmpty(level, vec4) && var6-- > 0; vec4 = vec4.add(vec3.scale(16.0))) {
            TheEndGatewayBlockEntity.LOGGER.debug("Skipping forward past empty chunk at {}", vec4);
        }
        TheEndGatewayBlockEntity.LOGGER.debug("Found chunk at {}", vec4);
        return vec4;
    }
    
    private static boolean isChunkEmpty(final ServerLevel level, final Vec3 pos) {
        return getChunk(level, pos).getHighestFilledSectionIndex() == -1;
    }
    
    private static BlockPos findTallestBlock(final BlockGetter level, final BlockPos pos, final int radius, final boolean allowBedrock) {
        BlockPos blockPos = null;
        for (int i = -radius; i <= radius; ++i) {
            for (int i2 = -radius; i2 <= radius; ++i2) {
                if (i != 0 || i2 != 0 || allowBedrock) {
                    for (int y = level.getMaxY(); y > ((blockPos == null) ? level.getMinY() : blockPos.getY()); --y) {
                        final BlockPos blockPos2 = new BlockPos(pos.getX() + i, y, pos.getZ() + i2);
                        final BlockState blockState = level.getBlockState(blockPos2);
                        if (blockState.isCollisionShapeFullBlock(level, blockPos2) && (allowBedrock || !blockState.is(Blocks.BEDROCK))) {
                            blockPos = blockPos2;
                            break;
                        }
                    }
                }
            }
        }
        return (blockPos == null) ? pos : blockPos;
    }
    
    private static LevelChunk getChunk(final Level level, final Vec3 pos) {
        return level.getChunk(Mth.floor(pos.x / 16.0), Mth.floor(pos.z / 16.0));
    }
    
    private static BlockPos findValidSpawnInChunk(final LevelChunk chunk) {
        final ChunkPos pos = chunk.getPos();
        final BlockPos blockPos = new BlockPos(pos.getMinBlockX(), 30, pos.getMinBlockZ());
        final int i = chunk.getHighestSectionPosition() + 16 - 1;
        final BlockPos blockPos2 = new BlockPos(pos.getMaxBlockX(), i, pos.getMaxBlockZ());
        BlockPos blockPos3 = null;
        double d = 0.0;
        for (final BlockPos blockPos4 : BlockPos.betweenClosed(blockPos, blockPos2)) {
            final BlockState blockState = chunk.getBlockState(blockPos4);
            final BlockPos blockPos5 = blockPos4.above();
            final BlockPos blockPos6 = blockPos4.above(2);
            if (blockState.is(Blocks.END_STONE) && !chunk.getBlockState(blockPos5).isCollisionShapeFullBlock(chunk, blockPos5) && !chunk.getBlockState(blockPos6).isCollisionShapeFullBlock(chunk, blockPos6)) {
                final double d2 = blockPos4.distToCenterSqr(0.0, 0.0, 0.0);
                if (blockPos3 != null && d2 >= d) {
                    continue;
                }
                blockPos3 = blockPos4;
                d = d2;
            }
        }
        return blockPos3;
    }
    
    private static void spawnGatewayPortal(final ServerLevel level, final BlockPos pos, final EndGatewayConfiguration config) {
        Feature.END_GATEWAY.place(config, level, level.getChunkSource().getGenerator(), RandomSource.create(), pos);
    }
    
    @Override
    public boolean shouldRenderFace(final Direction face) {
        return Block.shouldRenderFace(this.getBlockState(), super.level.getBlockState(this.getBlockPos().relative(face)), face);
    }
    
    public int getParticleAmount() {
        int i = 0;
        for (final Direction direction : Direction.VALUES) {
            i += (this.shouldRenderFace(direction) ? 1 : 0);
        }
        return i;
    }
    
    public void setExitPosition(final BlockPos exitPortal, final boolean exactTeleport) {
        this.exactTeleport = exactTeleport;
        this.exitPortal = exitPortal;
        this.setChanged();
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
