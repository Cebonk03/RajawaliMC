// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.saveddata.maps;

import org.bukkit.World;
import org.bukkit.craftbukkit.CraftWorld;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.NotNull;
import net.minecraft.network.FriendlyByteBuf;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.bukkit.craftbukkit.map.CraftMapRenderer;
import org.bukkit.map.MapRenderer;
import net.minecraft.network.protocol.game.ClientboundMapItemDataPacket;
import io.papermc.paper.adventure.PaperAdventure;
import org.bukkit.craftbukkit.map.CraftMapCursor;
import org.bukkit.map.MapCursor;
import java.util.ArrayList;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import com.mojang.logging.LogUtils;
import com.mojang.datafixers.util.Function10;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Encoder;
import com.mojang.serialization.RecordBuilder;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapLike;
import java.util.function.Function;
import java.util.stream.Stream;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.network.protocol.Packet;
import com.mojang.datafixers.util.Pair;
import java.util.Optional;
import net.minecraft.world.item.component.MapItemColor;
import net.minecraft.core.Holder;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.decoration.ItemFrame;
import java.util.Collection;
import net.minecraft.world.item.component.MapDecorations;
import java.util.Objects;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import java.util.function.Predicate;
import net.minecraft.world.item.ItemStack;
import java.util.Iterator;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import java.nio.ByteBuffer;
import org.bukkit.Bukkit;
import com.google.common.collect.Maps;
import com.google.common.collect.Lists;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedDataType;
import java.util.UUID;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.map.CraftMapView;
import net.minecraft.world.entity.player.Player;
import java.util.Map;
import java.util.List;
import org.bukkit.craftbukkit.map.RenderData;
import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceKey;
import com.mojang.serialization.Codec;
import org.slf4j.Logger;
import net.minecraft.world.level.saveddata.SavedData;

public class MapItemSavedData extends SavedData
{
    private static final Logger LOGGER;
    private static final int MAP_SIZE = 128;
    private static final int HALF_MAP_SIZE = 64;
    public static final int MAX_SCALE = 4;
    public static final int TRACKED_DECORATION_LIMIT = 256;
    private static final String FRAME_PREFIX = "frame-";
    public static final Codec<MapItemSavedData> CODEC;
    public int centerX;
    public int centerZ;
    public ResourceKey<Level> dimension;
    public boolean trackingPosition;
    public boolean unlimitedTracking;
    public byte scale;
    public byte[] colors;
    public boolean locked;
    private final RenderData vanillaRender;
    public final List<HoldingPlayer> carriedBy;
    public final Map<Player, HoldingPlayer> carriedByPlayers;
    private final Map<String, MapBanner> bannerMarkers;
    public final Map<String, MapDecoration> decorations;
    private final Map<String, MapFrame> frameMarkers;
    private int trackedDecorationCount;
    public final CraftMapView mapView;
    private final CraftServer server;
    public UUID uniqueId;
    public MapId id;
    
    public static SavedDataType<MapItemSavedData> type(final MapId mapId) {
        return new SavedDataType<MapItemSavedData>(mapId.key(), () -> {
            throw new IllegalStateException("Should never create an empty map saved data");
        }, MapItemSavedData.CODEC, DataFixTypes.SAVED_DATA_MAP_DATA);
    }
    
    private MapItemSavedData(final int centerX, final int centerZ, final byte scale, final boolean trackingPosition, final boolean unlimitedTracking, final boolean locked, final ResourceKey<Level> dimension) {
        this.colors = new byte[16384];
        this.vanillaRender = new RenderData();
        this.carriedBy = (List<HoldingPlayer>)Lists.newArrayList();
        this.carriedByPlayers = (Map<Player, HoldingPlayer>)Maps.newHashMap();
        this.bannerMarkers = (Map<String, MapBanner>)Maps.newHashMap();
        this.decorations = (Map<String, MapDecoration>)Maps.newLinkedHashMap();
        this.frameMarkers = (Map<String, MapFrame>)Maps.newHashMap();
        this.scale = scale;
        this.centerX = centerX;
        this.centerZ = centerZ;
        this.dimension = dimension;
        this.trackingPosition = trackingPosition;
        this.unlimitedTracking = unlimitedTracking;
        this.locked = locked;
        this.mapView = new CraftMapView(this);
        this.server = (CraftServer)Bukkit.getServer();
        this.vanillaRender.buffer = this.colors;
    }
    
    private MapItemSavedData(final UUIDBackedDimension dimension, final int x, final int z, final byte scale, final ByteBuffer colors, final boolean trackingPosition, final boolean unlimitedTracking, final boolean locked, final List<MapBanner> banners, final List<MapFrame> frames) {
        this(dimension.resolveOrThrow(), x, z, scale, colors, trackingPosition, unlimitedTracking, locked, banners, frames);
    }
    
    private MapItemSavedData(final ResourceKey<Level> dimension, final int centerX, final int centerZ, final byte scale, final ByteBuffer colors, final boolean trackingPosition, final boolean unlimitedTracking, final boolean locked, final List<MapBanner> banners, final List<MapFrame> frames) {
        this(centerX, centerZ, (byte)Mth.clamp(scale, 0, 4), trackingPosition, unlimitedTracking, locked, dimension);
        if (colors.array().length == 16384) {
            this.colors = colors.array();
        }
        for (final MapBanner mapBanner : banners) {
            this.bannerMarkers.put(mapBanner.getId(), mapBanner);
            this.addDecoration(mapBanner.getDecoration(), null, mapBanner.getId(), mapBanner.pos().getX(), mapBanner.pos().getZ(), 180.0, mapBanner.name().orElse(null));
        }
        for (final MapFrame mapFrame : frames) {
            this.frameMarkers.put(mapFrame.getId(), mapFrame);
            this.addDecoration(MapDecorationTypes.FRAME, null, getFrameKey(mapFrame.entityId()), mapFrame.pos().getX(), mapFrame.pos().getZ(), mapFrame.rotation(), null);
        }
        this.vanillaRender.buffer = colors.array();
    }
    
    public static MapItemSavedData createFresh(final double x, final double z, final byte scale, final boolean trackingPosition, final boolean unlimitedTracking, final ResourceKey<Level> dimension) {
        final int i = 128 * (1 << scale);
        final int floor = Mth.floor((x + 64.0) / i);
        final int floor2 = Mth.floor((z + 64.0) / i);
        final int i2 = floor * i + i / 2 - 64;
        final int i3 = floor2 * i + i / 2 - 64;
        return new MapItemSavedData(i2, i3, scale, trackingPosition, unlimitedTracking, false, dimension);
    }
    
    public static MapItemSavedData createForClient(final byte scale, final boolean locked, final ResourceKey<Level> dimension) {
        return new MapItemSavedData(0, 0, scale, false, false, locked, dimension);
    }
    
    public synchronized MapItemSavedData locked() {
        final MapItemSavedData mapItemSavedData = new MapItemSavedData(this.centerX, this.centerZ, this.scale, this.trackingPosition, this.unlimitedTracking, true, this.dimension);
        mapItemSavedData.bannerMarkers.putAll(this.bannerMarkers);
        mapItemSavedData.decorations.putAll(this.decorations);
        mapItemSavedData.trackedDecorationCount = this.trackedDecorationCount;
        System.arraycopy(this.colors, 0, mapItemSavedData.colors, 0, this.colors.length);
        return mapItemSavedData;
    }
    
    public synchronized MapItemSavedData scaled() {
        return createFresh(this.centerX, this.centerZ, (byte)Mth.clamp(this.scale + 1, 0, 4), this.trackingPosition, this.unlimitedTracking, this.dimension);
    }
    
    private static Predicate<ItemStack> mapMatcher(final ItemStack stack) {
        return itemStack -> itemStack == stack || (itemStack.is(stack.getItem()) && Objects.equals(stack.get((DataComponentType<?>)DataComponents.MAP_ID), itemStack.get((DataComponentType<?>)DataComponents.MAP_ID)));
    }
    
    public synchronized void tickCarriedBy(final Player player, final ItemStack mapStack) {
        if (!this.carriedByPlayers.containsKey(player)) {
            final HoldingPlayer holdingPlayer = new HoldingPlayer(player);
            this.carriedByPlayers.put(player, holdingPlayer);
            this.carriedBy.add(holdingPlayer);
        }
        final Predicate<ItemStack> predicate = mapMatcher(mapStack);
        final String playerPlainTextName = player.getPlainTextName();
        if (this.decorations.containsKey(playerPlainTextName) && !player.getInventory().contains(predicate)) {
            this.removeDecoration(playerPlainTextName);
        }
        final boolean isFramed = mapStack.isFramed();
        for (int i = 0; i < (isFramed ? 1 : this.carriedBy.size()); ++i) {
            final HoldingPlayer holdingPlayer2 = isFramed ? this.carriedByPlayers.get(player) : this.carriedBy.get(i);
            if (holdingPlayer2 != null) {
                final Player player2 = holdingPlayer2.player;
                final String plainTextName = player2.getPlainTextName();
                if (!player2.isRemoved() && (isFramed || player2.getInventory().contains(predicate))) {
                    if (!isFramed && player2.level().dimension() == this.dimension && this.trackingPosition) {
                        this.addDecoration(MapDecorationTypes.PLAYER, player2.level(), plainTextName, player2.getX(), player2.getZ(), player2.getYRot(), null);
                    }
                }
                else {
                    this.carriedByPlayers.remove(player2);
                    this.carriedBy.remove(holdingPlayer2);
                    this.removeDecoration(plainTextName);
                }
                if (!player2.equals(player) && hasMapInvisibilityItemEquipped(player2)) {
                    this.removeDecoration(plainTextName);
                }
            }
        }
        if (isFramed && this.trackingPosition) {
            final ItemFrame frame = mapStack.getFrame();
            final BlockPos pos = frame.getPos();
            final MapFrame mapFrame = this.frameMarkers.get(MapFrame.frameId(pos));
            if (mapFrame != null && frame.getId() != mapFrame.entityId() && this.frameMarkers.containsKey(mapFrame.getId())) {
                this.removeDecoration(getFrameKey(mapFrame.entityId()));
            }
            final MapFrame mapFrame2 = new MapFrame(pos, frame.getDirection().get2DDataValue() * 90, frame.getId());
            if (this.decorations.size() < player.level().paperConfig().maps.itemFrameCursorLimit) {
                this.addDecoration(MapDecorationTypes.FRAME, player.level(), getFrameKey(frame.getId()), pos.getX(), pos.getZ(), frame.getDirection().get2DDataValue() * 90, null);
                final MapFrame mapFrame3 = this.frameMarkers.put(mapFrame2.getId(), mapFrame2);
                if (!mapFrame2.equals(mapFrame3)) {
                    this.setDirty();
                }
            }
        }
        final MapDecorations mapDecorations = mapStack.getOrDefault(DataComponents.MAP_DECORATIONS, MapDecorations.EMPTY);
        if (!this.decorations.keySet().containsAll(mapDecorations.decorations().keySet())) {
            mapDecorations.decorations().forEach((string, entry) -> {
                if (!this.decorations.containsKey(string)) {
                    this.addDecoration(entry.type(), player.level(), string, entry.x(), entry.z(), entry.rotation(), null);
                }
            });
        }
    }
    
    private static boolean hasMapInvisibilityItemEquipped(final Player player) {
        for (final EquipmentSlot equipmentSlot : EquipmentSlot.values()) {
            if (equipmentSlot != EquipmentSlot.MAINHAND && equipmentSlot != EquipmentSlot.OFFHAND && player.getItemBySlot(equipmentSlot).is(ItemTags.MAP_INVISIBILITY_EQUIPMENT)) {
                return true;
            }
        }
        return false;
    }
    
    private void removeDecoration(final String identifier) {
        final MapDecoration mapDecoration = this.decorations.remove(identifier);
        if (mapDecoration != null && mapDecoration.type().value().trackCount()) {
            --this.trackedDecorationCount;
        }
        if (mapDecoration != null) {
            this.setDecorationsDirty();
        }
    }
    
    public static void addTargetDecoration(final ItemStack stack, final BlockPos pos, final String type, final Holder<MapDecorationType> mapDecorationType) {
        final MapDecorations.Entry entry = new MapDecorations.Entry(mapDecorationType, pos.getX(), pos.getZ(), 180.0f);
        stack.update(DataComponents.MAP_DECORATIONS, MapDecorations.EMPTY, mapDecorations -> mapDecorations.withDecoration(type, entry));
        if (mapDecorationType.value().hasMapColor()) {
            stack.set(DataComponents.MAP_COLOR, new MapItemColor(mapDecorationType.value().mapColor()));
        }
    }
    
    private void addDecoration(final Holder<MapDecorationType> decorationType, final LevelAccessor level, final String id, final double x, final double z, final double yRot, final Component displayName) {
        final int i = 1 << this.scale;
        final float f = (float)(x - this.centerX) / i;
        final float f2 = (float)(z - this.centerZ) / i;
        final MapDecorationLocation mapDecorationLocation = this.calculateDecorationLocationAndType(decorationType, level, yRot, f, f2);
        if (mapDecorationLocation == null) {
            this.removeDecoration(id);
        }
        else {
            final MapDecoration mapDecoration = new MapDecoration(mapDecorationLocation.type(), mapDecorationLocation.x(), mapDecorationLocation.y(), mapDecorationLocation.rot(), Optional.ofNullable(displayName));
            final MapDecoration mapDecoration2 = this.decorations.put(id, mapDecoration);
            if (!mapDecoration.equals(mapDecoration2)) {
                if (mapDecoration2 != null && mapDecoration2.type().value().trackCount()) {
                    --this.trackedDecorationCount;
                }
                if (mapDecorationLocation.type().value().trackCount()) {
                    ++this.trackedDecorationCount;
                }
                this.setDecorationsDirty();
            }
        }
    }
    
    private MapDecorationLocation calculateDecorationLocationAndType(final Holder<MapDecorationType> decorationType, final LevelAccessor level, final double yRot, final float x, final float z) {
        final byte b = clampMapCoordinate(x);
        final byte b2 = clampMapCoordinate(z);
        if (decorationType.is(MapDecorationTypes.PLAYER)) {
            final Pair<Holder<MapDecorationType>, Byte> pair = this.playerDecorationTypeAndRotation(decorationType, level, yRot, x, z);
            return (pair == null) ? null : new MapDecorationLocation(pair.getFirst(), b, b2, pair.getSecond());
        }
        return (isInsideMap(x, z) || this.unlimitedTracking) ? new MapDecorationLocation(decorationType, b, b2, this.calculateRotation(level, yRot)) : null;
    }
    
    private Pair<Holder<MapDecorationType>, Byte> playerDecorationTypeAndRotation(final Holder<MapDecorationType> decorationType, final LevelAccessor level, final double yRot, final float x, final float z) {
        if (isInsideMap(x, z)) {
            return Pair.of(decorationType, this.calculateRotation(level, yRot));
        }
        final Holder<MapDecorationType> holder = this.decorationTypeForPlayerOutsideMap(x, z);
        return (holder == null) ? null : Pair.of(holder, (Byte)0);
    }
    
    private byte calculateRotation(final LevelAccessor level, final double yRot) {
        if (this.dimension == Level.NETHER && level != null) {
            final int i = (int)(level.getGameTime() / 10L);
            return (byte)(i * i * 34187121 + i * 121 >> 15 & 0xF);
        }
        final double d = (yRot < 0.0) ? (yRot - 8.0) : (yRot + 8.0);
        return (byte)(d * 16.0 / 360.0);
    }
    
    private static boolean isInsideMap(final float x, final float z) {
        final int i = 63;
        return x >= -63.0f && z >= -63.0f && x <= 63.0f && z <= 63.0f;
    }
    
    private Holder<MapDecorationType> decorationTypeForPlayerOutsideMap(final float x, final float z) {
        final int i = 320;
        final boolean flag = Math.abs(x) < 320.0f && Math.abs(z) < 320.0f;
        if (flag) {
            return MapDecorationTypes.PLAYER_OFF_MAP;
        }
        return this.unlimitedTracking ? MapDecorationTypes.PLAYER_OFF_LIMITS : null;
    }
    
    private static byte clampMapCoordinate(final float coord) {
        final int i = 63;
        if (coord <= -63.0f) {
            return -128;
        }
        return (byte)((coord >= 63.0f) ? 127 : ((byte)(coord * 2.0f + 0.5)));
    }
    
    public synchronized Packet<?> getUpdatePacket(final MapId mapId, final Player player) {
        final HoldingPlayer holdingPlayer = this.carriedByPlayers.get(player);
        return (holdingPlayer == null) ? null : holdingPlayer.nextUpdatePacket(mapId);
    }
    
    public void setColorsDirty(final int x, final int z) {
        this.setColorsDirty(x, z, true);
    }
    
    public synchronized void setColorsDirty(final int x, final int z, final boolean markFileDirty) {
        for (final HoldingPlayer holdingPlayer : this.carriedBy) {
            if (holdingPlayer != null) {
                holdingPlayer.markColorsDirty(x, z);
            }
        }
        if (markFileDirty) {
            this.setDirty();
        }
    }
    
    public synchronized void setDecorationsDirty() {
        this.carriedBy.forEach(HoldingPlayer::markDecorationsDirty);
    }
    
    public synchronized HoldingPlayer getHoldingPlayer(final Player player) {
        HoldingPlayer holdingPlayer = this.carriedByPlayers.get(player);
        if (holdingPlayer == null) {
            holdingPlayer = new HoldingPlayer(player);
            this.carriedByPlayers.put(player, holdingPlayer);
            this.carriedBy.add(holdingPlayer);
        }
        return holdingPlayer;
    }
    
    public synchronized boolean toggleBanner(final LevelAccessor level, final BlockPos pos) {
        final double d = pos.getX() + 0.5;
        final double d2 = pos.getZ() + 0.5;
        final int i = 1 << this.scale;
        final double d3 = (d - this.centerX) / i;
        final double d4 = (d2 - this.centerZ) / i;
        final int i2 = 63;
        if (d3 >= -63.0 && d4 >= -63.0 && d3 <= 63.0 && d4 <= 63.0) {
            final MapBanner mapBanner = MapBanner.fromWorld(level, pos);
            if (mapBanner == null) {
                return false;
            }
            if (this.bannerMarkers.remove(mapBanner.getId(), mapBanner)) {
                this.removeDecoration(mapBanner.getId());
                this.setDirty();
                return true;
            }
            if (!this.isTrackedCountOverLimit(((Level)level).paperConfig().maps.itemFrameCursorLimit)) {
                this.bannerMarkers.put(mapBanner.getId(), mapBanner);
                this.addDecoration(mapBanner.getDecoration(), level, mapBanner.getId(), d, d2, 180.0, mapBanner.name().orElse(null));
                this.setDirty();
                return true;
            }
        }
        return false;
    }
    
    public synchronized void checkBanners(final BlockGetter level, final int x, final int z) {
        final Iterator<MapBanner> iterator = this.bannerMarkers.values().iterator();
        while (iterator.hasNext()) {
            final MapBanner mapBanner = iterator.next();
            if (mapBanner.pos().getX() == x && mapBanner.pos().getZ() == z) {
                final MapBanner mapBanner2 = MapBanner.fromWorld(level, mapBanner.pos());
                if (mapBanner.equals(mapBanner2)) {
                    continue;
                }
                iterator.remove();
                this.removeDecoration(mapBanner.getId());
                this.setDirty();
            }
        }
    }
    
    public Collection<MapBanner> getBanners() {
        return this.bannerMarkers.values();
    }
    
    public synchronized void removedFromFrame(final BlockPos pos, final int entityId) {
        this.removeDecoration(getFrameKey(entityId));
        this.frameMarkers.remove(MapFrame.frameId(pos));
        this.setDirty();
    }
    
    public synchronized boolean updateColor(final int x, final int z, final byte color) {
        final byte b = this.colors[x + z * 128];
        if (b != color) {
            this.setColor(x, z, color);
            return true;
        }
        return false;
    }
    
    public synchronized void setColor(final int x, final int z, final byte color) {
        this.colors[x + z * 128] = color;
        this.setColorsDirty(x, z);
    }
    
    public synchronized boolean isExplorationMap() {
        for (final MapDecoration mapDecoration : this.decorations.values()) {
            if (mapDecoration.type().value().explorationMapElement()) {
                return true;
            }
        }
        return false;
    }
    
    public synchronized void addClientSideDecorations(final List<MapDecoration> decorations) {
        this.decorations.clear();
        this.trackedDecorationCount = 0;
        for (int i = 0; i < decorations.size(); ++i) {
            final MapDecoration mapDecoration = decorations.get(i);
            this.decorations.put("icon-" + i, mapDecoration);
            if (mapDecoration.type().value().trackCount()) {
                ++this.trackedDecorationCount;
            }
        }
    }
    
    public Iterable<MapDecoration> getDecorations() {
        return this.decorations.values();
    }
    
    public synchronized boolean isTrackedCountOverLimit(final int trackedCount) {
        return this.trackedDecorationCount >= trackedCount;
    }
    
    private static String getFrameKey(final int entityId) {
        return "frame-" + entityId;
    }
    
    private UUIDBackedDimension packUUIDBackedDimension() {
        final ServerLevel mappedLevel = MinecraftServer.getServer().getLevel(this.dimension);
        return new UUIDBackedDimension(this.dimension, (mappedLevel == null) ? null : new UUIDAndError(mappedLevel.uuid, ""));
    }
    
    private static MapCodec<UUIDBackedDimension> createUUIDBackedDimensionKeyCodec() {
        return new MapCodec<UUIDBackedDimension>() {
            @Override
            public <T> Stream<T> keys(final DynamicOps<T> ops) {
                final Stream<String> of = Stream.of(new String[] { "dimension", "UUIDLeast", "UUIDMost" });
                Objects.requireNonNull(ops);
                return (Stream<T>)of.map((Function<? super String, ?>)ops::createString);
            }
            
            @Override
            public <T> DataResult<UUIDBackedDimension> decode(final DynamicOps<T> ops, final MapLike<T> input) {
                final DataResult<UUIDBackedDimension> foundDimension = Level.RESOURCE_KEY_CODEC.decode(ops, input.get("dimension")).map((Function<? super Pair<Object, T>, ?>)Pair::getFirst).map((Function<? super Object, ? extends UUIDBackedDimension>)UUIDBackedDimension::new);
                if (foundDimension.isSuccess()) {
                    return foundDimension;
                }
                final DataResult<UUIDBackedDimension> fromUUID = Codec.LONG.decode(ops, input.get("UUIDMost")).map((Function<? super Pair<Long, T>, ? extends Long>)Pair::getFirst).apply2(UUID::new, Codec.LONG.decode(ops, input.get("UUIDLeast")).map((Function<? super Pair<Long, T>, ? extends Long>)Pair::getFirst)).map(uuid -> {
                    new UUIDBackedDimension(null, new UUIDAndError(uuid, String.valueOf(input.get("dimension"))));
                    return;
                });
                if (fromUUID.isSuccess()) {
                    return fromUUID;
                }
                return foundDimension;
            }
            
            @Override
            public <T> RecordBuilder<T> encode(final UUIDBackedDimension input, final DynamicOps<T> ops, final RecordBuilder<T> prefix) {
                prefix.add("dimension", input.resourceKey(), Level.RESOURCE_KEY_CODEC);
                if (input.uuid != null) {
                    prefix.add("UUIDMost", input.uuid.uuid().getMostSignificantBits(), Codec.LONG);
                    prefix.add("UUIDLeast", input.uuid.uuid().getLeastSignificantBits(), Codec.LONG);
                }
                return prefix;
            }
        };
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        CODEC = RecordCodecBuilder.create(instance -> instance.group(createUUIDBackedDimensionKeyCodec().forGetter(MapItemSavedData::packUUIDBackedDimension), Codec.INT.fieldOf("xCenter").forGetter(mapItemSavedData -> mapItemSavedData.centerX), Codec.INT.fieldOf("zCenter").forGetter(mapItemSavedData -> mapItemSavedData.centerZ), Codec.BYTE.optionalFieldOf("scale", (Byte)0).forGetter(mapItemSavedData -> mapItemSavedData.scale), Codec.BYTE_BUFFER.fieldOf("colors").forGetter(mapItemSavedData -> ByteBuffer.wrap(mapItemSavedData.colors)), Codec.BOOL.optionalFieldOf("trackingPosition", true).forGetter(mapItemSavedData -> mapItemSavedData.trackingPosition), Codec.BOOL.optionalFieldOf("unlimitedTracking", false).forGetter(mapItemSavedData -> mapItemSavedData.unlimitedTracking), Codec.BOOL.optionalFieldOf("locked", false).forGetter(mapItemSavedData -> mapItemSavedData.locked), MapBanner.CODEC.listOf().optionalFieldOf("banners", List.of()).forGetter(mapItemSavedData -> List.copyOf((Collection<?>)mapItemSavedData.bannerMarkers.values())), MapFrame.CODEC.listOf().optionalFieldOf("frames", List.of()).forGetter(mapItemSavedData -> List.copyOf((Collection<?>)mapItemSavedData.frameMarkers.values()))).apply(instance, MapItemSavedData::new));
    }
    
    public class HoldingPlayer
    {
        public final Player player;
        private boolean dirtyData;
        private int minDirtyX;
        private int minDirtyY;
        private int maxDirtyX;
        private int maxDirtyY;
        private boolean dirtyDecorations;
        private int tick;
        public int step;
        
        HoldingPlayer(final Player player) {
            this.dirtyData = true;
            this.maxDirtyX = 127;
            this.maxDirtyY = 127;
            this.dirtyDecorations = true;
            this.player = player;
        }
        
        private MapPatch createPatch(final byte[] buffer) {
            final int i = this.minDirtyX;
            final int i2 = this.minDirtyY;
            final int i3 = this.maxDirtyX + 1 - this.minDirtyX;
            final int i4 = this.maxDirtyY + 1 - this.minDirtyY;
            final byte[] bytes = new byte[i3 * i4];
            for (int i5 = 0; i5 < i3; ++i5) {
                for (int i6 = 0; i6 < i4; ++i6) {
                    bytes[i5 + i6 * i3] = buffer[i + i5 + (i2 + i6) * 128];
                }
            }
            return new MapPatch(i, i2, i3, i4, bytes);
        }
        
        Packet<?> nextUpdatePacket(final MapId mapId) {
            if (!this.dirtyData && this.tick % 5 != 0) {
                ++this.tick;
                return null;
            }
            final boolean vanillaMaps = this.shouldUseVanillaMap();
            final RenderData render = vanillaMaps ? MapItemSavedData.this.vanillaRender : MapItemSavedData.this.mapView.render((CraftPlayer)this.player.getBukkitEntity());
            MapPatch mapPatch;
            if (this.dirtyData) {
                this.dirtyData = false;
                mapPatch = this.createPatch(render.buffer);
            }
            else {
                mapPatch = null;
            }
            Collection<MapDecoration> collection;
            if ((!vanillaMaps || this.dirtyDecorations) && this.tick++ % 5 == 0) {
                this.dirtyDecorations = false;
                final Collection<MapDecoration> icons = new ArrayList<MapDecoration>();
                if (vanillaMaps) {
                    this.addSeenPlayers(icons);
                }
                for (final MapCursor cursor : render.cursors) {
                    if (cursor.isVisible()) {
                        icons.add(new MapDecoration(CraftMapCursor.CraftType.bukkitToMinecraftHolder(cursor.getType()), cursor.getX(), cursor.getY(), cursor.getDirection(), Optional.ofNullable(PaperAdventure.asVanilla(cursor.caption()))));
                    }
                }
                collection = icons;
            }
            else {
                collection = null;
            }
            return (collection == null && mapPatch == null) ? null : new ClientboundMapItemDataPacket(mapId, MapItemSavedData.this.scale, MapItemSavedData.this.locked, collection, mapPatch);
        }
        
        void markColorsDirty(final int x, final int z) {
            if (this.dirtyData) {
                this.minDirtyX = Math.min(this.minDirtyX, x);
                this.minDirtyY = Math.min(this.minDirtyY, z);
                this.maxDirtyX = Math.max(this.maxDirtyX, x);
                this.maxDirtyY = Math.max(this.maxDirtyY, z);
            }
            else {
                this.dirtyData = true;
                this.minDirtyX = x;
                this.minDirtyY = z;
                this.maxDirtyX = x;
                this.maxDirtyY = z;
            }
        }
        
        private void markDecorationsDirty() {
            this.dirtyDecorations = true;
        }
        
        private void addSeenPlayers(final Collection<MapDecoration> icons) {
            final org.bukkit.entity.Player player = (org.bukkit.entity.Player)this.player.getBukkitEntity();
            MapItemSavedData.this.decorations.forEach((name, mapIcon) -> {
                final org.bukkit.entity.Player other = Bukkit.getPlayerExact(name);
                if (other == null || player.canSee(other)) {
                    icons.add(mapIcon);
                }
            });
        }
        
        private boolean shouldUseVanillaMap() {
            return MapItemSavedData.this.mapView.getRenderers().size() == 1 && MapItemSavedData.this.mapView.getRenderers().getFirst().getClass() == CraftMapRenderer.class;
        }
    }
    
    record MapDecorationLocation(Holder<MapDecorationType> type, byte x, byte y, byte rot) {}
    
    record MapPatch(int startX, int startY, int width, int height, byte[] mapColors) {
        public static final StreamCodec<ByteBuf, Optional<MapPatch>> STREAM_CODEC;
        
        private static void write(final ByteBuf buffer, final Optional<MapPatch> mapPatch) {
            if (mapPatch.isPresent()) {
                final MapPatch mapPatch2 = mapPatch.get();
                buffer.writeByte(mapPatch2.width);
                buffer.writeByte(mapPatch2.height);
                buffer.writeByte(mapPatch2.startX);
                buffer.writeByte(mapPatch2.startY);
                FriendlyByteBuf.writeByteArray(buffer, mapPatch2.mapColors);
            }
            else {
                buffer.writeByte(0);
            }
        }
        
        private static Optional<MapPatch> read(final ByteBuf buffer) {
            final int unsignedByte = buffer.readUnsignedByte();
            if (unsignedByte > 0) {
                final int unsignedByte2 = buffer.readUnsignedByte();
                final int unsignedByte3 = buffer.readUnsignedByte();
                final int unsignedByte4 = buffer.readUnsignedByte();
                final byte[] byteArray = FriendlyByteBuf.readByteArray(buffer);
                return Optional.of(new MapPatch(unsignedByte3, unsignedByte4, unsignedByte, unsignedByte2, byteArray));
            }
            return Optional.empty();
        }
        
        public void applyToMap(final MapItemSavedData savedData) {
            synchronized (savedData) {
                for (int i = 0; i < this.width; ++i) {
                    for (int i2 = 0; i2 < this.height; ++i2) {
                        savedData.setColor(this.startX + i, this.startY + i2, this.mapColors[i + i2 * this.width]);
                    }
                }
            }
        }
        
        static {
            STREAM_CODEC = StreamCodec.of(MapPatch::write, MapPatch::read);
        }
    }
    
    record UUIDAndError(UUID uuid, String faultyDimension) {}
    
    record UUIDBackedDimension(ResourceKey<Level> resourceKey, UUIDAndError uuid) {
        public UUIDBackedDimension(@NotNull final ResourceKey<Level> resourceKey) {
            this(resourceKey, null);
        }
        
        public UUIDBackedDimension {
            Preconditions.checkArgument(resourceKey != null || uuid != null, (Object)"Created uuid backed dimension with null level and uuid. This is a bug");
        }
        
        @NotNull
        public ResourceKey<Level> resolveOrThrow() {
            if (this.resourceKey != null) {
                return this.resourceKey;
            }
            final World worldByUUID = Bukkit.getWorld(this.uuid.uuid());
            if (worldByUUID != null) {
                return ((CraftWorld)worldByUUID).getHandle().dimension();
            }
            throw new IllegalArgumentException("Invalid dimension " + this.uuid.faultyDimension() + " and unknown world uuid " + String.valueOf(this.uuid.uuid));
        }
    }
}
