// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.portal;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.core.Holder;
import io.papermc.paper.configuration.GlobalConfiguration;
import org.bukkit.World;
import org.bukkit.event.Event;
import org.bukkit.event.world.PortalCreateEvent;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.util.BlockStateListPopulator;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.levelgen.Heightmap;
import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.BlockUtil;
import net.minecraft.core.Direction;
import net.minecraft.world.level.chunk.ChunkAccess;
import java.util.Iterator;
import java.util.List;
import io.papermc.paper.util.PoiAccess;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import java.util.ArrayList;
import io.papermc.paper.annotation.DoNotUse;
import java.util.Optional;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

public class PortalForcer
{
    public static final int TICKET_RADIUS = 3;
    private static final int NETHER_PORTAL_RADIUS = 16;
    private static final int OVERWORLD_PORTAL_RADIUS = 128;
    private static final int FRAME_HEIGHT = 5;
    private static final int FRAME_WIDTH = 4;
    private static final int FRAME_BOX = 3;
    private static final int FRAME_HEIGHT_START = -1;
    private static final int FRAME_HEIGHT_END = 4;
    private static final int FRAME_WIDTH_START = -1;
    private static final int FRAME_WIDTH_END = 3;
    private static final int FRAME_BOX_START = -1;
    private static final int FRAME_BOX_END = 2;
    private static final int NOTHING_FOUND = -1;
    private final ServerLevel level;
    
    public PortalForcer(final ServerLevel level) {
        this.level = level;
    }
    
    @Deprecated
    @DoNotUse
    public Optional<BlockPos> findClosestPortalPosition(final BlockPos exitPos, final boolean isNether, final WorldBorder worldBorder) {
        return this.findClosestPortalPosition(exitPos, worldBorder, isNether ? 16 : 128);
    }
    
    public Optional<BlockPos> findClosestPortalPosition(final BlockPos exitPos, final WorldBorder worldBorder, final int i) {
        final PoiManager poiManager = this.level.getPoiManager();
        final List<PoiRecord> records = new ArrayList<PoiRecord>();
        PoiAccess.findClosestPoiDataRecords(poiManager, type -> type.is(PoiTypes.NETHER_PORTAL), pos -> {
            final ChunkAccess lowest = this.level.getChunk(pos.getX() >> 4, pos.getZ() >> 4, ChunkStatus.EMPTY);
            return (lowest.getPersistedStatus().isOrAfter(ChunkStatus.FULL) || (lowest.getBelowZeroRetrogen() != null && lowest.getBelowZeroRetrogen().targetStatus().isOrAfter(ChunkStatus.SPAWN))) && worldBorder.isWithinBounds(pos) && (this.level.getTypeKey() != LevelStem.NETHER || !this.level.paperConfig().environment.netherCeilingVoidDamageHeight.test(v -> pos.getY() >= v)) && lowest.getBlockState(pos).hasProperty(BlockStateProperties.HORIZONTAL_AXIS);
        }, exitPos, i, Double.MAX_VALUE, PoiManager.Occupancy.ANY, true, records);
        BlockPos lowestPos = null;
        for (final PoiRecord record : records) {
            if (lowestPos == null) {
                lowestPos = record.getPos();
            }
            else {
                if (lowestPos.getY() <= record.getPos().getY()) {
                    continue;
                }
                lowestPos = record.getPos();
            }
        }
        return Optional.ofNullable(lowestPos);
    }
    
    public Optional<BlockUtil.FoundRectangle> createPortal(final BlockPos pos, final Direction.Axis axis) {
        return this.createPortal(pos, axis, null, 16);
    }
    
    public Optional<BlockUtil.FoundRectangle> createPortal(final BlockPos pos, final Direction.Axis axis, @Nullable final Entity entity, final int createRadius) {
        final Direction direction = Direction.get(Direction.AxisDirection.POSITIVE, axis);
        double d = -1.0;
        BlockPos blockPos = null;
        double d2 = -1.0;
        BlockPos blockPos2 = null;
        final WorldBorder worldBorder = this.level.getWorldBorder();
        int min = Math.min(this.level.getMaxY(), this.level.getMinY() + this.level.getLogicalHeight() - 1);
        if (this.level.getTypeKey() == LevelStem.NETHER && this.level.paperConfig().environment.netherCeilingVoidDamageHeight.enabled()) {
            min = Math.min(min, this.level.paperConfig().environment.netherCeilingVoidDamageHeight.intValue() - 1);
        }
        final int i = 1;
        final BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();
        for (final BlockPos.MutableBlockPos mutableBlockPos2 : BlockPos.spiralAround(pos, createRadius, Direction.EAST, Direction.SOUTH)) {
            final int min2 = Math.min(min, this.level.getHeight(Heightmap.Types.MOTION_BLOCKING, mutableBlockPos2.getX(), mutableBlockPos2.getZ()));
            if (worldBorder.isWithinBounds(mutableBlockPos2) && worldBorder.isWithinBounds(mutableBlockPos2.move(direction, 1))) {
                mutableBlockPos2.move(direction.getOpposite(), 1);
                for (int i2 = min2; i2 >= this.level.getMinY(); --i2) {
                    mutableBlockPos2.setY(i2);
                    if (this.canPortalReplaceBlock(mutableBlockPos2)) {
                        final int i3 = i2;
                        while (i2 > this.level.getMinY() && this.canPortalReplaceBlock(mutableBlockPos2.move(Direction.DOWN))) {
                            --i2;
                        }
                        if (i2 + 4 <= min) {
                            final int i4 = i3 - i2;
                            if (i4 <= 0 || i4 >= 3) {
                                mutableBlockPos2.setY(i2);
                                if (this.canHostFrame(mutableBlockPos2, mutableBlockPos, direction, 0)) {
                                    final double d3 = pos.distSqr(mutableBlockPos2);
                                    if (this.canHostFrame(mutableBlockPos2, mutableBlockPos, direction, -1) && this.canHostFrame(mutableBlockPos2, mutableBlockPos, direction, 1) && (d == -1.0 || d > d3)) {
                                        d = d3;
                                        blockPos = mutableBlockPos2.immutable();
                                    }
                                    if (d == -1.0 && (d2 == -1.0 || d2 > d3)) {
                                        d2 = d3;
                                        blockPos2 = mutableBlockPos2.immutable();
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        if (d == -1.0 && d2 != -1.0) {
            blockPos = blockPos2;
            d = d2;
        }
        final BlockStateListPopulator blockList = new BlockStateListPopulator(this.level);
        if (d == -1.0) {
            final int max = Math.max(this.level.getMinY() + 1, 70);
            final int i5 = min - 9;
            if (i5 < max) {
                return Optional.empty();
            }
            blockPos = new BlockPos(pos.getX() - direction.getStepX() * 1, Mth.clamp(pos.getY(), max, i5), pos.getZ() - direction.getStepZ() * 1).immutable();
            blockPos = worldBorder.clampToBounds(blockPos);
            final Direction clockWise = direction.getClockWise();
            for (int i1x = -1; i1x < 2; ++i1x) {
                for (int i6 = 0; i6 < 2; ++i6) {
                    for (int i7 = -1; i7 < 3; ++i7) {
                        final BlockState blockState = (i7 < 0) ? Blocks.OBSIDIAN.defaultBlockState() : Blocks.AIR.defaultBlockState();
                        mutableBlockPos.setWithOffset(blockPos, i6 * direction.getStepX() + i1x * clockWise.getStepX(), i7, i6 * direction.getStepZ() + i1x * clockWise.getStepZ());
                        blockList.setBlock(mutableBlockPos, blockState, 3);
                    }
                }
            }
        }
        for (int max = -1; max < 3; ++max) {
            for (int i5 = -1; i5 < 4; ++i5) {
                if (max == -1 || max == 2 || i5 == -1 || i5 == 3) {
                    mutableBlockPos.setWithOffset(blockPos, max * direction.getStepX(), i5, max * direction.getStepZ());
                    blockList.setBlock(mutableBlockPos, Blocks.OBSIDIAN.defaultBlockState(), 3);
                }
            }
        }
        final BlockState blockState2 = ((StateHolder<O, BlockState>)Blocks.NETHER_PORTAL.defaultBlockState()).setValue(NetherPortalBlock.AXIS, axis);
        for (int i4x = 0; i4x < 2; ++i4x) {
            for (int min3 = 0; min3 < 3; ++min3) {
                mutableBlockPos.setWithOffset(blockPos, i4x * direction.getStepX(), min3, i4x * direction.getStepZ());
                blockList.setBlock(mutableBlockPos, blockState2, 18);
            }
        }
        final World bworld = this.level.getWorld();
        final PortalCreateEvent event = new PortalCreateEvent((List<org.bukkit.block.BlockState>)blockList.getSnapshotBlocks(), bworld, (entity == null) ? null : entity.getBukkitEntity(), PortalCreateEvent.CreateReason.NETHER_PAIR);
        this.level.getCraftServer().getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return Optional.empty();
        }
        blockList.placeBlocks();
        return Optional.of(new BlockUtil.FoundRectangle(blockPos.immutable(), 2, 3));
    }
    
    private boolean canPortalReplaceBlock(final BlockPos.MutableBlockPos pos) {
        final BlockState blockState = this.level.getBlockState(pos);
        return blockState.canBeReplaced() && blockState.getFluidState().isEmpty();
    }
    
    private boolean canHostFrame(final BlockPos originalPos, final BlockPos.MutableBlockPos offsetPos, final Direction direction, final int offsetScale) {
        final Direction clockWise = direction.getClockWise();
        for (int i = -1; i < 3; ++i) {
            for (int i2 = -1; i2 < 4; ++i2) {
                offsetPos.setWithOffset(originalPos, direction.getStepX() * i + clockWise.getStepX() * offsetScale, i2, direction.getStepZ() * i + clockWise.getStepZ() * offsetScale);
                if (!GlobalConfiguration.get().unsupportedSettings.allowPermanentBlockBreakExploits && !this.level.getBlockState(offsetPos).isDestroyable()) {
                    return false;
                }
                if (i2 < 0 && !this.level.getBlockState(offsetPos).isSolid()) {
                    return false;
                }
                if (i2 >= 0 && !this.canPortalReplaceBlock(offsetPos)) {
                    return false;
                }
            }
        }
        return true;
    }
}
