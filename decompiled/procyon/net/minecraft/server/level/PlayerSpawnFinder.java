// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.level;

import net.minecraft.world.entity.EntityType;
import net.minecraft.SharedConstants;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.CrashReportCategory;
import java.util.concurrent.Executor;
import net.minecraft.ReportedException;
import net.minecraft.CrashReportDetail;
import java.util.Objects;
import net.minecraft.CrashReport;
import ca.spottedleaf.concurrentutil.util.Priority;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.core.SectionPos;
import java.util.function.Supplier;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.Direction;
import java.util.Optional;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.util.Mth;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.util.RandomSource;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.phys.Vec3;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityDimensions;

public class PlayerSpawnFinder
{
    private static final EntityDimensions PLAYER_DIMENSIONS;
    private static final int ABSOLUTE_MAX_ATTEMPTS = 1024;
    private final ServerLevel level;
    private final BlockPos spawnSuggestion;
    private final int radius;
    private final int candidateCount;
    private final int coprime;
    private final int offset;
    private int nextCandidateIndex;
    private final CompletableFuture<Vec3> finishedFuture;
    
    private PlayerSpawnFinder(final ServerLevel level, final BlockPos spawnSuggestion, final int radius) {
        this.finishedFuture = new CompletableFuture<Vec3>();
        this.level = level;
        this.spawnSuggestion = spawnSuggestion;
        this.radius = radius;
        final long l = radius * 2L + 1L;
        this.candidateCount = (int)Math.min(1024L, l * l);
        this.coprime = (UniverseConfig.disableWorldDataSaving ? 0 : getCoprime(this.candidateCount));
        this.offset = RandomSource.create().nextInt(this.candidateCount);
    }
    
    public static CompletableFuture<Vec3> findSpawn(final ServerLevel level, final BlockPos pos) {
        if (level.dimensionType().hasSkyLight() && level.serverLevelData.getGameType() != GameType.ADVENTURE) {
            int max = Math.max(0, level.getGameRules().get(GameRules.RESPAWN_RADIUS));
            final int floor = Mth.floor(level.getWorldBorder().getDistanceToBorder(pos.getX(), pos.getZ()));
            if (floor < max) {
                max = floor;
            }
            if (floor <= 1) {
                max = 1;
            }
            final PlayerSpawnFinder playerSpawnFinder = new PlayerSpawnFinder(level, pos, max);
            playerSpawnFinder.scheduleNext();
            return playerSpawnFinder.finishedFuture;
        }
        return CompletableFuture.completedFuture(fixupSpawnHeight(level, pos));
    }
    
    private void scheduleNext() {
        final int i = this.nextCandidateIndex++;
        if (i < this.candidateCount) {
            final int i2 = (this.offset + this.coprime * i) % this.candidateCount;
            final int i3 = i2 % (this.radius * 2 + 1);
            final int i4 = i2 / (this.radius * 2 + 1);
            final int i5 = this.spawnSuggestion.getX() + i3 - this.radius;
            final int i6 = this.spawnSuggestion.getZ() + i4 - this.radius;
            this.scheduleCandidate(i5, i6, i, () -> {
                final BlockPos overworldRespawnPos = getOverworldRespawnPos(this.level, i4, i5);
                return (overworldRespawnPos != null && noCollisionNoLiquid(this.level, overworldRespawnPos)) ? Optional.of(Vec3.atBottomCenterOf(overworldRespawnPos)) : Optional.empty();
            });
        }
        else {
            this.scheduleCandidate(this.spawnSuggestion.getX(), this.spawnSuggestion.getZ(), i, () -> Optional.of(fixupSpawnHeight(this.level, this.spawnSuggestion)));
        }
    }
    
    private static Vec3 fixupSpawnHeight(final CollisionGetter level, final BlockPos pos) {
        final BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();
        while (!noCollisionNoLiquid(level, mutableBlockPos) && mutableBlockPos.getY() < level.getMaxY()) {
            mutableBlockPos.move(Direction.UP);
        }
        mutableBlockPos.move(Direction.DOWN);
        while (noCollisionNoLiquid(level, mutableBlockPos) && mutableBlockPos.getY() > level.getMinY()) {
            mutableBlockPos.move(Direction.DOWN);
        }
        mutableBlockPos.move(Direction.UP);
        return Vec3.atBottomCenterOf(mutableBlockPos);
    }
    
    private static boolean noCollisionNoLiquid(final CollisionGetter level, final BlockPos pos) {
        return level.noCollision(null, PlayerSpawnFinder.PLAYER_DIMENSIONS.makeBoundingBox(pos.getBottomCenter()), true);
    }
    
    private static int getCoprime(final int candidateCount) {
        return (candidateCount <= 16) ? (candidateCount - 1) : 17;
    }
    
    private void scheduleCandidate(final int x, final int z, final int index, final Supplier<Optional<Vec3>> calculator) {
        if (!this.finishedFuture.isDone()) {
            final int sectionPosX = SectionPos.blockToSectionCoord(x);
            final int sectionPosZ = SectionPos.blockToSectionCoord(z);
            this.level.moonrise$getChunkTaskScheduler().chunkHolderManager.addTicketAndLoadWithRadius(TicketType.SPAWN_SEARCH, new ChunkPos(sectionPosX, sectionPosZ), 0, ChunkStatus.FULL, Priority.HIGH).whenCompleteAsync((object, throwable) -> {
                if (throwable == null) {
                    try {
                        final Optional<Vec3> optional = calculator.get();
                        if (optional.isPresent()) {
                            this.finishedFuture.complete(optional.get());
                        }
                        else {
                            this.scheduleNext();
                        }
                    }
                    catch (final Throwable var9) {
                        throwable = var9;
                    }
                }
                if (throwable != null) {
                    final CrashReport crashReport = CrashReport.forThrowable(throwable, "Searching for spawn");
                    final CrashReportCategory addCategory;
                    final CrashReportCategory crashReportCategory = addCategory = crashReport.addCategory("Spawn Lookup");
                    final BlockPos spawnSuggestion = this.spawnSuggestion;
                    Objects.requireNonNull(spawnSuggestion);
                    final Object name;
                    addCategory.setDetail((String)name, (CrashReportDetail<String>)spawnSuggestion::toString);
                    crashReportCategory.setDetail("Radius", () -> Integer.toString(this.radius));
                    crashReportCategory.setDetail("Candidate", () -> "[" + x + "," + z);
                    crashReportCategory.setDetail("Progress", () -> index + " out of " + this.candidateCount);
                    this.finishedFuture.completeExceptionally(new ReportedException(crashReport));
                }
            }, (Executor)this.level.chunkSource.mainThreadProcessor);
        }
    }
    
    protected static BlockPos getOverworldRespawnPos(final ServerLevel level, final int x, final int z) {
        final boolean hasCeiling = level.dimensionType().hasCeiling();
        final LevelChunk chunk = level.getChunk(SectionPos.blockToSectionCoord(x), SectionPos.blockToSectionCoord(z));
        final int i = hasCeiling ? level.getChunkSource().getGenerator().getSpawnHeight(level) : chunk.getHeight(Heightmap.Types.MOTION_BLOCKING, x & 0xF, z & 0xF);
        if (i < level.getMinY()) {
            return null;
        }
        final int height = chunk.getHeight(Heightmap.Types.WORLD_SURFACE, x & 0xF, z & 0xF);
        if (height <= i && height > chunk.getHeight(Heightmap.Types.OCEAN_FLOOR, x & 0xF, z & 0xF)) {
            return null;
        }
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (int i2 = i + 1; i2 >= level.getMinY(); --i2) {
            mutableBlockPos.set(x, i2, z);
            final BlockState blockState = level.getBlockState(mutableBlockPos);
            if (!blockState.getFluidState().isEmpty()) {
                break;
            }
            if (Block.isFaceFull(blockState.getCollisionShape(level, mutableBlockPos), Direction.UP)) {
                return mutableBlockPos.above().immutable();
            }
        }
        return null;
    }
    
    public static BlockPos getSpawnPosInChunk(final ServerLevel level, final ChunkPos pos) {
        if (SharedConstants.debugVoidTerrain(pos)) {
            return null;
        }
        for (int blockX = pos.getMinBlockX(); blockX <= pos.getMaxBlockX(); ++blockX) {
            for (int blockZ = pos.getMinBlockZ(); blockZ <= pos.getMaxBlockZ(); ++blockZ) {
                final BlockPos overworldRespawnPos = getOverworldRespawnPos(level, blockX, blockZ);
                if (overworldRespawnPos != null) {
                    return overworldRespawnPos;
                }
            }
        }
        return null;
    }
    
    static {
        PLAYER_DIMENSIONS = EntityType.PLAYER.getDimensions();
    }
}
