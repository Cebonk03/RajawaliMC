// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.component.MapPostProcessing;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;
import net.minecraft.tags.BiomeTags;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import com.google.common.collect.Iterables;
import com.google.common.collect.Multiset;
import com.google.common.collect.Multisets;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.SectionPos;
import com.google.common.collect.LinkedHashMultiset;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.ItemLike;
import net.minecraft.server.level.ServerLevel;

public class MapItem extends Item
{
    public static final int IMAGE_WIDTH = 128;
    public static final int IMAGE_HEIGHT = 128;
    
    public MapItem(final Properties properties) {
        super(properties);
    }
    
    public static ItemStack create(final ServerLevel level, final int x, final int z, final byte scale, final boolean trackingPosition, final boolean unlimitedTracking) {
        final ItemStack itemStack = new ItemStack(Items.FILLED_MAP);
        final MapId mapId = createNewSavedData(level, x, z, scale, trackingPosition, unlimitedTracking, level.dimension());
        itemStack.set(DataComponents.MAP_ID, mapId);
        return itemStack;
    }
    
    public static MapItemSavedData getSavedData(final MapId mapId, final Level level) {
        return (mapId == null) ? null : level.getMapData(mapId);
    }
    
    public static MapItemSavedData getSavedData(final ItemStack stack, final Level level) {
        final MapId mapId = stack.get((DataComponentType<? extends MapId>)DataComponents.MAP_ID);
        return getSavedData(mapId, level);
    }
    
    public static MapId createNewSavedData(final ServerLevel level, final int x, final int z, final int scale, final boolean trackingPosition, final boolean unlimitedTracking, final ResourceKey<Level> dimension) {
        final MapItemSavedData mapItemSavedData = MapItemSavedData.createFresh(x, z, (byte)scale, trackingPosition, unlimitedTracking, dimension);
        final MapId freeMapId = level.getFreeMapId();
        level.setMapData(freeMapId, mapItemSavedData);
        return freeMapId;
    }
    
    public void update(final Level level, final Entity viewer, final MapItemSavedData data) {
        synchronized (data) {
            if (level.dimension() == data.dimension && viewer instanceof Player) {
                final int i = 1 << data.scale;
                final int i2 = data.centerX;
                final int i3 = data.centerZ;
                final int i4 = Mth.floor(viewer.getX() - i2) / i + 64;
                final int i5 = Mth.floor(viewer.getZ() - i3) / i + 64;
                int i6 = 128 / i;
                if (level.dimensionType().hasCeiling()) {
                    i6 /= 2;
                }
                final MapItemSavedData.HoldingPlayer holdingPlayer2;
                final MapItemSavedData.HoldingPlayer holdingPlayer = holdingPlayer2 = data.getHoldingPlayer((Player)viewer);
                ++holdingPlayer2.step;
                final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
                final BlockPos.MutableBlockPos mutableBlockPos2 = new BlockPos.MutableBlockPos();
                boolean flag = false;
                for (int i7 = i4 - i6 + 1; i7 < i4 + i6; ++i7) {
                    if ((i7 & 0xF) == (holdingPlayer.step & 0xF) || flag) {
                        flag = false;
                        double d = 0.0;
                        for (int i8 = i5 - i6 - 1; i8 < i5 + i6; ++i8) {
                            if (i7 >= 0 && i8 >= -1 && i7 < 128 && i8 < 128) {
                                final int i9 = Mth.square(i7 - i4) + Mth.square(i8 - i5);
                                final boolean flag2 = i9 > (i6 - 2) * (i6 - 2);
                                final int i10 = (i2 / i + i7 - 64) * i;
                                final int i11 = (i3 / i + i8 - 64) * i;
                                final Multiset<MapColor> multiset = (Multiset<MapColor>)LinkedHashMultiset.create();
                                final LevelChunk chunk = level.getChunkIfLoaded(SectionPos.blockToSectionCoord(i10), SectionPos.blockToSectionCoord(i11));
                                if (chunk != null && !chunk.isEmpty()) {
                                    int i12 = 0;
                                    double d2 = 0.0;
                                    if (level.dimensionType().hasCeiling()) {
                                        int i13 = i10 + i11 * 231871;
                                        i13 = i13 * i13 * 31287121 + i13 * 11;
                                        if ((i13 >> 20 & 0x1) == 0x0) {
                                            multiset.add(Blocks.DIRT.defaultBlockState().getMapColor(level, BlockPos.ZERO), 10);
                                        }
                                        else {
                                            multiset.add(Blocks.STONE.defaultBlockState().getMapColor(level, BlockPos.ZERO), 100);
                                        }
                                        d2 = 100.0;
                                    }
                                    else {
                                        for (int i13 = 0; i13 < i; ++i13) {
                                            for (int i14 = 0; i14 < i; ++i14) {
                                                mutableBlockPos.set(i10 + i13, 0, i11 + i14);
                                                int i15 = chunk.getHeight(Heightmap.Types.WORLD_SURFACE, mutableBlockPos.getX(), mutableBlockPos.getZ()) + 1;
                                                BlockState blockState;
                                                if (i15 <= level.getMinY()) {
                                                    blockState = Blocks.BEDROCK.defaultBlockState();
                                                }
                                                else {
                                                    do {
                                                        mutableBlockPos.setY(--i15);
                                                        blockState = chunk.getBlockState(mutableBlockPos);
                                                    } while (blockState.getMapColor(level, mutableBlockPos) == MapColor.NONE && i15 > level.getMinY());
                                                    if (i15 > level.getMinY() && !blockState.getFluidState().isEmpty()) {
                                                        int i16 = i15 - 1;
                                                        mutableBlockPos2.set(mutableBlockPos);
                                                        BlockState blockState2;
                                                        do {
                                                            mutableBlockPos2.setY(i16--);
                                                            blockState2 = chunk.getBlockState(mutableBlockPos2);
                                                            ++i12;
                                                        } while (i16 > level.getMinY() && !blockState2.getFluidState().isEmpty());
                                                        blockState = this.getCorrectStateForFluidBlock(level, blockState, mutableBlockPos);
                                                    }
                                                }
                                                data.checkBanners(level, mutableBlockPos.getX(), mutableBlockPos.getZ());
                                                d2 += i15 / (double)(i * i);
                                                multiset.add(blockState.getMapColor(level, mutableBlockPos));
                                            }
                                        }
                                    }
                                    i12 /= i * i;
                                    final MapColor mapColor = Iterables.getFirst(Multisets.copyHighestCountFirst((Multiset)multiset), MapColor.NONE);
                                    MapColor.Brightness brightness;
                                    if (mapColor == MapColor.WATER) {
                                        final double d3 = i12 * 0.1 + (i7 + i8 & 0x1) * 0.2;
                                        if (d3 < 0.5) {
                                            brightness = MapColor.Brightness.HIGH;
                                        }
                                        else if (d3 > 0.9) {
                                            brightness = MapColor.Brightness.LOW;
                                        }
                                        else {
                                            brightness = MapColor.Brightness.NORMAL;
                                        }
                                    }
                                    else {
                                        final double d3 = (d2 - d) * 4.0 / (i + 4) + ((i7 + i8 & 0x1) - 0.5) * 0.4;
                                        if (d3 > 0.6) {
                                            brightness = MapColor.Brightness.HIGH;
                                        }
                                        else if (d3 < -0.6) {
                                            brightness = MapColor.Brightness.LOW;
                                        }
                                        else {
                                            brightness = MapColor.Brightness.NORMAL;
                                        }
                                    }
                                    d = d2;
                                    if (i8 >= 0 && i9 < i6 * i6 && (!flag2 || (i7 + i8 & 0x1) != 0x0)) {
                                        flag |= data.updateColor(i7, i8, mapColor.getPackedId(brightness));
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    
    private BlockState getCorrectStateForFluidBlock(final Level level, final BlockState state, final BlockPos pos) {
        final FluidState fluidState = state.getFluidState();
        return (!fluidState.isEmpty() && !state.isFaceSturdy(level, pos, Direction.UP)) ? fluidState.createLegacyBlock() : state;
    }
    
    private static boolean isBiomeWatery(final boolean[] wateryMap, final int xSample, final int zSample) {
        return wateryMap[zSample * 128 + xSample];
    }
    
    public static void renderBiomePreviewMap(final ServerLevel level, final ItemStack stack) {
        final MapItemSavedData savedData = getSavedData(stack, level);
        if (savedData != null) {
            synchronized (savedData) {
                if (level.dimension() == savedData.dimension) {
                    final int i = 1 << savedData.scale;
                    final int i2 = savedData.centerX;
                    final int i3 = savedData.centerZ;
                    final boolean[] flags = new boolean[16384];
                    final int i4 = i2 / i - 64;
                    final int i5 = i3 / i - 64;
                    final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
                    for (int i6 = 0; i6 < 128; ++i6) {
                        for (int i7 = 0; i7 < 128; ++i7) {
                            final Holder<Biome> biome = level.getUncachedNoiseBiome(QuartPos.fromBlock((i4 + i7) * i), QuartPos.fromBlock(0), QuartPos.fromBlock((i5 + i6) * i));
                            flags[i6 * 128 + i7] = biome.is(BiomeTags.WATER_ON_MAP_OUTLINES);
                        }
                    }
                    for (int i6 = 1; i6 < 127; ++i6) {
                        for (int i7 = 1; i7 < 127; ++i7) {
                            int i8 = 0;
                            for (int i9 = -1; i9 < 2; ++i9) {
                                for (int i10 = -1; i10 < 2; ++i10) {
                                    if ((i9 != 0 || i10 != 0) && isBiomeWatery(flags, i6 + i9, i7 + i10)) {
                                        ++i8;
                                    }
                                }
                            }
                            MapColor.Brightness brightness = MapColor.Brightness.LOWEST;
                            MapColor mapColor = MapColor.NONE;
                            if (isBiomeWatery(flags, i6, i7)) {
                                mapColor = MapColor.COLOR_ORANGE;
                                if (i8 > 7 && i7 % 2 == 0) {
                                    switch ((i6 + (int)(Mth.sin(i7 + 0.0f) * 7.0f)) / 8 % 5) {
                                        case 0:
                                        case 4: {
                                            brightness = MapColor.Brightness.LOW;
                                            break;
                                        }
                                        case 1:
                                        case 3: {
                                            brightness = MapColor.Brightness.NORMAL;
                                            break;
                                        }
                                        case 2: {
                                            brightness = MapColor.Brightness.HIGH;
                                            break;
                                        }
                                    }
                                }
                                else if (i8 > 7) {
                                    mapColor = MapColor.NONE;
                                }
                                else if (i8 > 5) {
                                    brightness = MapColor.Brightness.NORMAL;
                                }
                                else if (i8 > 3) {
                                    brightness = MapColor.Brightness.LOW;
                                }
                                else if (i8 > 1) {
                                    brightness = MapColor.Brightness.LOW;
                                }
                            }
                            else if (i8 > 0) {
                                mapColor = MapColor.COLOR_BROWN;
                                if (i8 > 3) {
                                    brightness = MapColor.Brightness.NORMAL;
                                }
                                else {
                                    brightness = MapColor.Brightness.LOWEST;
                                }
                            }
                            if (mapColor != MapColor.NONE) {
                                savedData.setColor(i6, i7, mapColor.getPackedId(brightness));
                            }
                        }
                    }
                }
            }
        }
    }
    
    @Override
    public void inventoryTick(final ItemStack stack, final ServerLevel level, final Entity entity, final EquipmentSlot slot) {
        final MapItemSavedData savedData = getSavedData(stack, level);
        if (savedData != null) {
            synchronized (savedData) {
                if (entity instanceof final Player player) {
                    savedData.tickCarriedBy(player, stack);
                }
                if (!savedData.locked && slot != null && slot.getType() == EquipmentSlot.Type.HAND) {
                    this.update(level, entity, savedData);
                }
            }
        }
    }
    
    @Override
    public void onCraftedPostProcess(final ItemStack stack, final Level level) {
        final MapPostProcessing mapPostProcessing = stack.remove((DataComponentType<? extends MapPostProcessing>)DataComponents.MAP_POST_PROCESSING);
        if (mapPostProcessing != null && level instanceof ServerLevel) {
            final ServerLevel serverLevel = (ServerLevel)level;
            switch (mapPostProcessing) {
                case LOCK: {
                    lockMap(stack, serverLevel);
                    break;
                }
                case SCALE: {
                    scaleMap(stack, serverLevel);
                    break;
                }
            }
        }
    }
    
    private static void scaleMap(final ItemStack stack, final ServerLevel level) {
        final MapItemSavedData savedData = getSavedData(stack, level);
        if (savedData != null) {
            final MapId freeMapId = level.getFreeMapId();
            level.setMapData(freeMapId, savedData.scaled());
            stack.set(DataComponents.MAP_ID, freeMapId);
        }
    }
    
    private static void lockMap(final ItemStack stack, final ServerLevel level) {
        final MapItemSavedData savedData = getSavedData(stack, level);
        if (savedData != null) {
            final MapId freeMapId = level.getFreeMapId();
            final MapItemSavedData mapItemSavedData = savedData.locked();
            level.setMapData(freeMapId, mapItemSavedData);
            stack.set(DataComponents.MAP_ID, freeMapId);
        }
    }
    
    @Override
    public InteractionResult useOn(final UseOnContext context) {
        final BlockState blockState = context.getLevel().getBlockState(context.getClickedPos());
        if (blockState.is(BlockTags.BANNERS)) {
            if (!context.getLevel().isClientSide()) {
                final MapItemSavedData savedData = getSavedData(context.getItemInHand(), context.getLevel());
                if (savedData != null && !savedData.toggleBanner(context.getLevel(), context.getClickedPos())) {
                    return InteractionResult.FAIL;
                }
            }
            return InteractionResult.SUCCESS;
        }
        return super.useOn(context);
    }
}
