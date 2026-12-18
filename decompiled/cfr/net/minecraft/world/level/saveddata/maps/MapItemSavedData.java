/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.saveddata.maps;

import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import io.papermc.paper.adventure.PaperAdventure;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundMapItemDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.MapDecorations;
import net.minecraft.world.item.component.MapItemColor;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.saveddata.maps.MapBanner;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapFrame;
import net.minecraft.world.level.saveddata.maps.MapId;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.craftbukkit.map.CraftMapCursor;
import org.bukkit.craftbukkit.map.CraftMapRenderer;
import org.bukkit.craftbukkit.map.CraftMapView;
import org.bukkit.craftbukkit.map.RenderData;
import org.bukkit.map.MapCursor;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public class MapItemSavedData
extends SavedData {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int MAP_SIZE = 128;
    private static final int HALF_MAP_SIZE = 64;
    public static final int MAX_SCALE = 4;
    public static final int TRACKED_DECORATION_LIMIT = 256;
    private static final String FRAME_PREFIX = "frame-";
    public static final Codec<MapItemSavedData> CODEC = RecordCodecBuilder.create(instance -> instance.group(MapItemSavedData.createUUIDBackedDimensionKeyCodec().forGetter(MapItemSavedData::packUUIDBackedDimension), ((MapCodec)Codec.INT.fieldOf("xCenter")).forGetter(mapItemSavedData -> mapItemSavedData.centerX), ((MapCodec)Codec.INT.fieldOf("zCenter")).forGetter(mapItemSavedData -> mapItemSavedData.centerZ), Codec.BYTE.optionalFieldOf("scale", (byte)0).forGetter(mapItemSavedData -> mapItemSavedData.scale), ((MapCodec)Codec.BYTE_BUFFER.fieldOf("colors")).forGetter(mapItemSavedData -> ByteBuffer.wrap(mapItemSavedData.colors)), Codec.BOOL.optionalFieldOf("trackingPosition", true).forGetter(mapItemSavedData -> mapItemSavedData.trackingPosition), Codec.BOOL.optionalFieldOf("unlimitedTracking", false).forGetter(mapItemSavedData -> mapItemSavedData.unlimitedTracking), Codec.BOOL.optionalFieldOf("locked", false).forGetter(mapItemSavedData -> mapItemSavedData.locked), MapBanner.CODEC.listOf().optionalFieldOf("banners", List.of()).forGetter(mapItemSavedData -> List.copyOf(mapItemSavedData.bannerMarkers.values())), MapFrame.CODEC.listOf().optionalFieldOf("frames", List.of()).forGetter(mapItemSavedData -> List.copyOf(mapItemSavedData.frameMarkers.values()))).apply((Applicative<MapItemSavedData, ?>)instance, MapItemSavedData::new));
    public int centerX;
    public int centerZ;
    public ResourceKey<Level> dimension;
    public boolean trackingPosition;
    public boolean unlimitedTracking;
    public byte scale;
    public byte[] colors = new byte[16384];
    public boolean locked;
    private final RenderData vanillaRender = new RenderData();
    public final List<HoldingPlayer> carriedBy = Lists.newArrayList();
    public final Map<Player, HoldingPlayer> carriedByPlayers = Maps.newHashMap();
    private final Map<String, MapBanner> bannerMarkers = Maps.newHashMap();
    public final Map<String, MapDecoration> decorations = Maps.newLinkedHashMap();
    private final Map<String, MapFrame> frameMarkers = Maps.newHashMap();
    private int trackedDecorationCount;
    public final CraftMapView mapView;
    private final CraftServer server;
    public UUID uniqueId;
    public MapId id;
    private static transient /* synthetic */ String GiJRConiLt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static SavedDataType<MapItemSavedData> type(MapId mapId) {
        return new SavedDataType<MapItemSavedData>(mapId.key(), () -> {
            throw new IllegalStateException("Should never create an empty map saved data");
        }, CODEC, DataFixTypes.SAVED_DATA_MAP_DATA);
    }

    private MapItemSavedData(int centerX, int centerZ, byte scale, boolean trackingPosition, boolean unlimitedTracking, boolean locked, ResourceKey<Level> dimension) {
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

    private MapItemSavedData(UUIDBackedDimension dimension, int x, int z, byte scale, ByteBuffer colors, boolean trackingPosition, boolean unlimitedTracking, boolean locked, List<MapBanner> banners, List<MapFrame> frames) {
        this(dimension.resolveOrThrow(), x, z, scale, colors, trackingPosition, unlimitedTracking, locked, banners, frames);
    }

    private MapItemSavedData(ResourceKey<Level> dimension, int centerX, int centerZ, byte scale, ByteBuffer colors, boolean trackingPosition, boolean unlimitedTracking, boolean locked, List<MapBanner> banners, List<MapFrame> frames) {
        this(centerX, centerZ, (byte)Mth.clamp(scale, 0, 4), trackingPosition, unlimitedTracking, locked, dimension);
        if (colors.array().length == 16384) {
            this.colors = colors.array();
        }
        for (MapBanner mapBanner : banners) {
            this.bannerMarkers.put(mapBanner.getId(), mapBanner);
            this.addDecoration(mapBanner.getDecoration(), null, mapBanner.getId(), mapBanner.pos().getX(), mapBanner.pos().getZ(), 180.0, mapBanner.name().orElse(null));
        }
        for (MapFrame mapFrame : frames) {
            this.frameMarkers.put(mapFrame.getId(), mapFrame);
            this.addDecoration(MapDecorationTypes.FRAME, null, MapItemSavedData.getFrameKey(mapFrame.entityId()), mapFrame.pos().getX(), mapFrame.pos().getZ(), mapFrame.rotation(), null);
        }
        this.vanillaRender.buffer = colors.array();
    }

    public static MapItemSavedData createFresh(double x, double z, byte scale, boolean trackingPosition, boolean unlimitedTracking, ResourceKey<Level> dimension) {
        int i = 128 * (1 << scale);
        int floor = Mth.floor((x + 64.0) / (double)i);
        int floor1 = Mth.floor((z + 64.0) / (double)i);
        int i1 = floor * i + i / 2 - 64;
        int i2 = floor1 * i + i / 2 - 64;
        return new MapItemSavedData(i1, i2, scale, trackingPosition, unlimitedTracking, false, dimension);
    }

    public static MapItemSavedData createForClient(byte scale, boolean locked, ResourceKey<Level> dimension) {
        return new MapItemSavedData(0, 0, scale, false, false, locked, dimension);
    }

    public synchronized MapItemSavedData locked() {
        MapItemSavedData mapItemSavedData = new MapItemSavedData(this.centerX, this.centerZ, this.scale, this.trackingPosition, this.unlimitedTracking, true, this.dimension);
        mapItemSavedData.bannerMarkers.putAll(this.bannerMarkers);
        mapItemSavedData.decorations.putAll(this.decorations);
        mapItemSavedData.trackedDecorationCount = this.trackedDecorationCount;
        System.arraycopy(this.colors, 0, mapItemSavedData.colors, 0, this.colors.length);
        return mapItemSavedData;
    }

    public synchronized MapItemSavedData scaled() {
        return MapItemSavedData.createFresh(this.centerX, this.centerZ, (byte)Mth.clamp(this.scale + 1, 0, 4), this.trackingPosition, this.unlimitedTracking, this.dimension);
    }

    private static Predicate<ItemStack> mapMatcher(ItemStack stack) {
        return itemStack -> itemStack == stack || itemStack.is(stack.getItem()) && Objects.equals(stack.get(DataComponents.MAP_ID), itemStack.get(DataComponents.MAP_ID));
    }

    public synchronized void tickCarriedBy(Player player, ItemStack mapStack) {
        if (!this.carriedByPlayers.containsKey(player)) {
            HoldingPlayer holdingPlayer = new HoldingPlayer(player);
            this.carriedByPlayers.put(player, holdingPlayer);
            this.carriedBy.add(holdingPlayer);
        }
        Predicate<ItemStack> predicate = MapItemSavedData.mapMatcher(mapStack);
        String playerPlainTextName = player.getPlainTextName();
        if (this.decorations.containsKey(playerPlainTextName) && !player.getInventory().contains(predicate)) {
            this.removeDecoration(playerPlainTextName);
        }
        boolean isFramed = mapStack.isFramed();
        for (int i = 0; i < (isFramed ? 1 : this.carriedBy.size()); ++i) {
            HoldingPlayer holdingPlayer1;
            HoldingPlayer holdingPlayer = holdingPlayer1 = isFramed ? this.carriedByPlayers.get(player) : this.carriedBy.get(i);
            if (holdingPlayer1 == null) continue;
            Player player1 = holdingPlayer1.player;
            String plainTextName = player1.getPlainTextName();
            if (!player1.isRemoved() && (isFramed || player1.getInventory().contains(predicate))) {
                if (!isFramed && player1.level().dimension() == this.dimension && this.trackingPosition) {
                    this.addDecoration(MapDecorationTypes.PLAYER, player1.level(), plainTextName, player1.getX(), player1.getZ(), player1.getYRot(), null);
                }
            } else {
                this.carriedByPlayers.remove(player1);
                this.carriedBy.remove(holdingPlayer1);
                this.removeDecoration(plainTextName);
            }
            if (player1.equals(player) || !MapItemSavedData.hasMapInvisibilityItemEquipped(player1)) continue;
            this.removeDecoration(plainTextName);
        }
        if (isFramed && this.trackingPosition) {
            ItemFrame frame = mapStack.getFrame();
            BlockPos pos = frame.getPos();
            MapFrame mapFrame = this.frameMarkers.get(MapFrame.frameId(pos));
            if (mapFrame != null && frame.getId() != mapFrame.entityId() && this.frameMarkers.containsKey(mapFrame.getId())) {
                this.removeDecoration(MapItemSavedData.getFrameKey(mapFrame.entityId()));
            }
            MapFrame mapFrame1 = new MapFrame(pos, frame.getDirection().get2DDataValue() * 90, frame.getId());
            if (this.decorations.size() < player.level().paperConfig().maps.itemFrameCursorLimit) {
                this.addDecoration(MapDecorationTypes.FRAME, player.level(), MapItemSavedData.getFrameKey(frame.getId()), pos.getX(), pos.getZ(), frame.getDirection().get2DDataValue() * 90, null);
                MapFrame mapFrame2 = this.frameMarkers.put(mapFrame1.getId(), mapFrame1);
                if (!mapFrame1.equals(mapFrame2)) {
                    this.setDirty();
                }
            }
        }
        MapDecorations mapDecorations = mapStack.getOrDefault(DataComponents.MAP_DECORATIONS, MapDecorations.EMPTY);
        if (!this.decorations.keySet().containsAll(mapDecorations.decorations().keySet())) {
            mapDecorations.decorations().forEach((string, entry) -> {
                if (!this.decorations.containsKey(string)) {
                    this.addDecoration(entry.type(), player.level(), (String)string, entry.x(), entry.z(), entry.rotation(), null);
                }
            });
        }
    }

    private static boolean hasMapInvisibilityItemEquipped(Player player) {
        for (EquipmentSlot equipmentSlot : EquipmentSlot.values()) {
            if (equipmentSlot == EquipmentSlot.MAINHAND || equipmentSlot == EquipmentSlot.OFFHAND || !player.getItemBySlot(equipmentSlot).is(ItemTags.MAP_INVISIBILITY_EQUIPMENT)) continue;
            return true;
        }
        return false;
    }

    private void removeDecoration(String identifier) {
        MapDecoration mapDecoration = this.decorations.remove(identifier);
        if (mapDecoration != null && mapDecoration.type().value().trackCount()) {
            --this.trackedDecorationCount;
        }
        if (mapDecoration != null) {
            this.setDecorationsDirty();
        }
    }

    public static void addTargetDecoration(ItemStack stack, BlockPos pos, String type, Holder<MapDecorationType> mapDecorationType) {
        MapDecorations.Entry entry = new MapDecorations.Entry(mapDecorationType, pos.getX(), pos.getZ(), 180.0f);
        stack.update(DataComponents.MAP_DECORATIONS, MapDecorations.EMPTY, mapDecorations -> mapDecorations.withDecoration(type, entry));
        if (mapDecorationType.value().hasMapColor()) {
            stack.set(DataComponents.MAP_COLOR, new MapItemColor(mapDecorationType.value().mapColor()));
        }
    }

    private void addDecoration(Holder<MapDecorationType> decorationType, @Nullable LevelAccessor level, String id, double x, double z, double yRot, @Nullable Component displayName) {
        int i = 1 << this.scale;
        float f = (float)(x - (double)this.centerX) / (float)i;
        float f1 = (float)(z - (double)this.centerZ) / (float)i;
        MapDecorationLocation mapDecorationLocation = this.calculateDecorationLocationAndType(decorationType, level, yRot, f, f1);
        if (mapDecorationLocation == null) {
            this.removeDecoration(id);
        } else {
            MapDecoration mapDecoration1;
            MapDecoration mapDecoration = new MapDecoration(mapDecorationLocation.type(), mapDecorationLocation.x(), mapDecorationLocation.y(), mapDecorationLocation.rot(), Optional.ofNullable(displayName));
            if (!mapDecoration.equals(mapDecoration1 = this.decorations.put(id, mapDecoration))) {
                if (mapDecoration1 != null && mapDecoration1.type().value().trackCount()) {
                    --this.trackedDecorationCount;
                }
                if (mapDecorationLocation.type().value().trackCount()) {
                    ++this.trackedDecorationCount;
                }
                this.setDecorationsDirty();
            }
        }
    }

    private @Nullable MapDecorationLocation calculateDecorationLocationAndType(Holder<MapDecorationType> decorationType, @Nullable LevelAccessor level, double yRot, float x, float z) {
        byte b = MapItemSavedData.clampMapCoordinate(x);
        byte b1 = MapItemSavedData.clampMapCoordinate(z);
        if (decorationType.is(MapDecorationTypes.PLAYER)) {
            Pair<Holder<MapDecorationType>, Byte> pair = this.playerDecorationTypeAndRotation(decorationType, level, yRot, x, z);
            return pair == null ? null : new MapDecorationLocation(pair.getFirst(), b, b1, pair.getSecond());
        }
        return !MapItemSavedData.isInsideMap(x, z) && !this.unlimitedTracking ? null : new MapDecorationLocation(decorationType, b, b1, this.calculateRotation(level, yRot));
    }

    private @Nullable Pair<Holder<MapDecorationType>, Byte> playerDecorationTypeAndRotation(Holder<MapDecorationType> decorationType, @Nullable LevelAccessor level, double yRot, float x, float z) {
        if (MapItemSavedData.isInsideMap(x, z)) {
            return Pair.of(decorationType, this.calculateRotation(level, yRot));
        }
        Holder<MapDecorationType> holder = this.decorationTypeForPlayerOutsideMap(x, z);
        return holder == null ? null : Pair.of(holder, (byte)0);
    }

    private byte calculateRotation(@Nullable LevelAccessor level, double yRot) {
        if (this.dimension == Level.NETHER && level != null) {
            int i = (int)(level.getGameTime() / 10L);
            return (byte)(i * i * 34187121 + i * 121 >> 15 & 0xF);
        }
        double d = yRot < 0.0 ? yRot - 8.0 : yRot + 8.0;
        return (byte)(d * 16.0 / 360.0);
    }

    private static boolean isInsideMap(float x, float z) {
        int i = 63;
        return x >= -63.0f && z >= -63.0f && x <= 63.0f && z <= 63.0f;
    }

    private @Nullable Holder<MapDecorationType> decorationTypeForPlayerOutsideMap(float x, float z) {
        boolean flag;
        int i = 320;
        boolean bl = flag = Math.abs(x) < 320.0f && Math.abs(z) < 320.0f;
        if (flag) {
            return MapDecorationTypes.PLAYER_OFF_MAP;
        }
        return this.unlimitedTracking ? MapDecorationTypes.PLAYER_OFF_LIMITS : null;
    }

    private static byte clampMapCoordinate(float coord) {
        int i = 63;
        if (coord <= -63.0f) {
            return -128;
        }
        return coord >= 63.0f ? (byte)127 : (byte)((double)(coord * 2.0f) + 0.5);
    }

    public synchronized @Nullable Packet<?> getUpdatePacket(MapId mapId, Player player) {
        HoldingPlayer holdingPlayer = this.carriedByPlayers.get(player);
        return holdingPlayer == null ? null : holdingPlayer.nextUpdatePacket(mapId);
    }

    public void setColorsDirty(int x, int z) {
        this.setColorsDirty(x, z, true);
    }

    public synchronized void setColorsDirty(int x, int z, boolean markFileDirty) {
        for (HoldingPlayer holdingPlayer : this.carriedBy) {
            if (holdingPlayer == null) continue;
            holdingPlayer.markColorsDirty(x, z);
        }
        if (markFileDirty) {
            this.setDirty();
        }
    }

    public synchronized void setDecorationsDirty() {
        this.carriedBy.forEach(HoldingPlayer::markDecorationsDirty);
    }

    public synchronized HoldingPlayer getHoldingPlayer(Player player) {
        HoldingPlayer holdingPlayer = this.carriedByPlayers.get(player);
        if (holdingPlayer == null) {
            holdingPlayer = new HoldingPlayer(player);
            this.carriedByPlayers.put(player, holdingPlayer);
            this.carriedBy.add(holdingPlayer);
        }
        return holdingPlayer;
    }

    public synchronized boolean toggleBanner(LevelAccessor level, BlockPos pos) {
        double d = (double)pos.getX() + 0.5;
        double d1 = (double)pos.getZ() + 0.5;
        int i = 1 << this.scale;
        double d2 = (d - (double)this.centerX) / (double)i;
        double d3 = (d1 - (double)this.centerZ) / (double)i;
        int i1 = 63;
        if (d2 >= -63.0 && d3 >= -63.0 && d2 <= 63.0 && d3 <= 63.0) {
            MapBanner mapBanner = MapBanner.fromWorld(level, pos);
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
                this.addDecoration(mapBanner.getDecoration(), level, mapBanner.getId(), d, d1, 180.0, mapBanner.name().orElse(null));
                this.setDirty();
                return true;
            }
        }
        return false;
    }

    public synchronized void checkBanners(BlockGetter level, int x, int z) {
        Iterator<MapBanner> iterator = this.bannerMarkers.values().iterator();
        while (iterator.hasNext()) {
            MapBanner mapBanner1;
            MapBanner mapBanner = iterator.next();
            if (mapBanner.pos().getX() != x || mapBanner.pos().getZ() != z || mapBanner.equals(mapBanner1 = MapBanner.fromWorld(level, mapBanner.pos()))) continue;
            iterator.remove();
            this.removeDecoration(mapBanner.getId());
            this.setDirty();
        }
    }

    public Collection<MapBanner> getBanners() {
        return this.bannerMarkers.values();
    }

    public synchronized void removedFromFrame(BlockPos pos, int entityId) {
        this.removeDecoration(MapItemSavedData.getFrameKey(entityId));
        this.frameMarkers.remove(MapFrame.frameId(pos));
        this.setDirty();
    }

    public synchronized boolean updateColor(int x, int z, byte color) {
        byte b = this.colors[x + z * 128];
        if (b != color) {
            this.setColor(x, z, color);
            return true;
        }
        return false;
    }

    public synchronized void setColor(int x, int z, byte color) {
        this.colors[x + z * 128] = color;
        this.setColorsDirty(x, z);
    }

    public synchronized boolean isExplorationMap() {
        for (MapDecoration mapDecoration : this.decorations.values()) {
            if (!mapDecoration.type().value().explorationMapElement()) continue;
            return true;
        }
        return false;
    }

    public synchronized void addClientSideDecorations(List<MapDecoration> decorations) {
        this.decorations.clear();
        this.trackedDecorationCount = 0;
        for (int i = 0; i < decorations.size(); ++i) {
            MapDecoration mapDecoration = decorations.get(i);
            this.decorations.put("icon-" + i, mapDecoration);
            if (!mapDecoration.type().value().trackCount()) continue;
            ++this.trackedDecorationCount;
        }
    }

    public Iterable<MapDecoration> getDecorations() {
        return this.decorations.values();
    }

    public synchronized boolean isTrackedCountOverLimit(int trackedCount) {
        return this.trackedDecorationCount >= trackedCount;
    }

    private static String getFrameKey(int entityId) {
        return FRAME_PREFIX + entityId;
    }

    private UUIDBackedDimension packUUIDBackedDimension() {
        ServerLevel mappedLevel = MinecraftServer.getServer().getLevel(this.dimension);
        return new UUIDBackedDimension(this.dimension, mappedLevel == null ? null : new UUIDAndError(mappedLevel.uuid, ""));
    }

    private static MapCodec<UUIDBackedDimension> createUUIDBackedDimensionKeyCodec() {
        return new MapCodec<UUIDBackedDimension>(){
            private static transient /* synthetic */ String AwhmKwzBoL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public <T> Stream<T> keys(DynamicOps<T> ops) {
                return Stream.of("dimension", "UUIDLeast", "UUIDMost").map(ops::createString);
            }

            @Override
            public <T> DataResult<UUIDBackedDimension> decode(DynamicOps<T> ops, MapLike<T> input) {
                DataResult<UUIDBackedDimension> foundDimension = Level.RESOURCE_KEY_CODEC.decode(ops, input.get("dimension")).map(Pair::getFirst).map(UUIDBackedDimension::new);
                if (foundDimension.isSuccess()) {
                    return foundDimension;
                }
                DataResult<UUIDBackedDimension> fromUUID = Codec.LONG.decode(ops, input.get("UUIDMost")).map(Pair::getFirst).apply2(UUID::new, Codec.LONG.decode(ops, input.get("UUIDLeast")).map(Pair::getFirst)).map((? super R uuid) -> new UUIDBackedDimension(null, new UUIDAndError((UUID)uuid, String.valueOf(input.get("dimension")))));
                if (fromUUID.isSuccess()) {
                    return fromUUID;
                }
                return foundDimension;
            }

            @Override
            public <T> RecordBuilder<T> encode(UUIDBackedDimension input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
                prefix.add("dimension", input.resourceKey(), Level.RESOURCE_KEY_CODEC);
                if (input.uuid != null) {
                    prefix.add("UUIDMost", input.uuid.uuid().getMostSignificantBits(), Codec.LONG);
                    prefix.add("UUIDLeast", input.uuid.uuid().getLeastSignificantBits(), Codec.LONG);
                }
                return prefix;
            }
        };
    }

    record UUIDBackedDimension(@Nullable ResourceKey<Level> resourceKey, @Nullable UUIDAndError uuid) {
        private static transient /* synthetic */ String rnfTdYHTvn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public UUIDBackedDimension(@NotNull ResourceKey<Level> resourceKey) {
            this(resourceKey, null);
        }

        public UUIDBackedDimension(@Nullable ResourceKey<Level> resourceKey, @Nullable UUIDAndError uuid) {
            Preconditions.checkArgument(resourceKey != null || uuid != null, "Created uuid backed dimension with null level and uuid. This is a bug");
        }

        @NotNull
        public ResourceKey<Level> resolveOrThrow() {
            if (this.resourceKey != null) {
                return this.resourceKey;
            }
            World worldByUUID = Bukkit.getWorld(this.uuid.uuid());
            if (worldByUUID != null) {
                return ((CraftWorld)worldByUUID).getHandle().dimension();
            }
            throw new IllegalArgumentException("Invalid dimension " + this.uuid.faultyDimension() + " and unknown world uuid " + String.valueOf(this.uuid.uuid));
        }
    }

    public class HoldingPlayer {
        public final Player player;
        private boolean dirtyData = true;
        private int minDirtyX;
        private int minDirtyY;
        private int maxDirtyX = 127;
        private int maxDirtyY = 127;
        private boolean dirtyDecorations = true;
        private int tick;
        public int step;
        private static transient /* synthetic */ String SKXnIRPREt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        HoldingPlayer(Player player) {
            this.player = player;
        }

        private MapPatch createPatch(byte[] buffer) {
            int i = this.minDirtyX;
            int i1 = this.minDirtyY;
            int i2 = this.maxDirtyX + 1 - this.minDirtyX;
            int i3 = this.maxDirtyY + 1 - this.minDirtyY;
            byte[] bytes = new byte[i2 * i3];
            for (int i4 = 0; i4 < i2; ++i4) {
                for (int i5 = 0; i5 < i3; ++i5) {
                    bytes[i4 + i5 * i2] = buffer[i + i4 + (i1 + i5) * 128];
                }
            }
            return new MapPatch(i, i1, i2, i3, bytes);
        }

        @Nullable Packet<?> nextUpdatePacket(MapId mapId) {
            ArrayList<MapDecoration> collection;
            MapPatch mapPatch;
            RenderData render;
            if (!this.dirtyData && this.tick % 5 != 0) {
                ++this.tick;
                return null;
            }
            boolean vanillaMaps = this.shouldUseVanillaMap();
            RenderData renderData = render = !vanillaMaps ? MapItemSavedData.this.mapView.render((CraftPlayer)this.player.getBukkitEntity()) : MapItemSavedData.this.vanillaRender;
            if (this.dirtyData) {
                this.dirtyData = false;
                mapPatch = this.createPatch(render.buffer);
            } else {
                mapPatch = null;
            }
            if ((!vanillaMaps || this.dirtyDecorations) && this.tick++ % 5 == 0) {
                this.dirtyDecorations = false;
                ArrayList<MapDecoration> icons = new ArrayList<MapDecoration>();
                if (vanillaMaps) {
                    this.addSeenPlayers(icons);
                }
                for (MapCursor cursor : render.cursors) {
                    if (!cursor.isVisible()) continue;
                    icons.add(new MapDecoration(CraftMapCursor.CraftType.bukkitToMinecraftHolder(cursor.getType()), cursor.getX(), cursor.getY(), cursor.getDirection(), Optional.ofNullable(PaperAdventure.asVanilla(cursor.caption()))));
                }
                collection = icons;
            } else {
                collection = null;
            }
            return collection == null && mapPatch == null ? null : new ClientboundMapItemDataPacket(mapId, MapItemSavedData.this.scale, MapItemSavedData.this.locked, collection, mapPatch);
        }

        void markColorsDirty(int x, int z) {
            if (this.dirtyData) {
                this.minDirtyX = Math.min(this.minDirtyX, x);
                this.minDirtyY = Math.min(this.minDirtyY, z);
                this.maxDirtyX = Math.max(this.maxDirtyX, x);
                this.maxDirtyY = Math.max(this.maxDirtyY, z);
            } else {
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

        private void addSeenPlayers(Collection<MapDecoration> icons) {
            org.bukkit.entity.Player player = (org.bukkit.entity.Player)((Object)this.player.getBukkitEntity());
            MapItemSavedData.this.decorations.forEach((name, mapIcon) -> {
                org.bukkit.entity.Player other = Bukkit.getPlayerExact(name);
                if (other == null || player.canSee(other)) {
                    icons.add((MapDecoration)mapIcon);
                }
            });
        }

        private boolean shouldUseVanillaMap() {
            return MapItemSavedData.this.mapView.getRenderers().size() == 1 && MapItemSavedData.this.mapView.getRenderers().getFirst().getClass() == CraftMapRenderer.class;
        }
    }

    record MapDecorationLocation(Holder<MapDecorationType> type, byte x, byte y, byte rot) {
        private static transient /* synthetic */ String zPVJsEDULC = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }

    record UUIDAndError(UUID uuid, String faultyDimension) {
        private static transient /* synthetic */ String zQRnzxYsuD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }

    public record MapPatch(int startX, int startY, int width, int height, byte[] mapColors) {
        public static final StreamCodec<ByteBuf, Optional<MapPatch>> STREAM_CODEC = StreamCodec.of(MapPatch::write, MapPatch::read);
        private static transient /* synthetic */ String NfYDsIKwMo = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        private static void write(ByteBuf buffer, Optional<MapPatch> mapPatch) {
            if (mapPatch.isPresent()) {
                MapPatch mapPatch1 = mapPatch.get();
                buffer.writeByte(mapPatch1.width);
                buffer.writeByte(mapPatch1.height);
                buffer.writeByte(mapPatch1.startX);
                buffer.writeByte(mapPatch1.startY);
                FriendlyByteBuf.writeByteArray(buffer, mapPatch1.mapColors);
            } else {
                buffer.writeByte(0);
            }
        }

        private static Optional<MapPatch> read(ByteBuf buffer) {
            short unsignedByte = buffer.readUnsignedByte();
            if (unsignedByte > 0) {
                short unsignedByte1 = buffer.readUnsignedByte();
                short unsignedByte2 = buffer.readUnsignedByte();
                short unsignedByte3 = buffer.readUnsignedByte();
                byte[] byteArray = FriendlyByteBuf.readByteArray(buffer);
                return Optional.of(new MapPatch(unsignedByte2, unsignedByte3, unsignedByte, unsignedByte1, byteArray));
            }
            return Optional.empty();
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         */
        public void applyToMap(MapItemSavedData savedData) {
            MapItemSavedData mapItemSavedData = savedData;
            synchronized (mapItemSavedData) {
                for (int i = 0; i < this.width; ++i) {
                    for (int i1 = 0; i1 < this.height; ++i1) {
                        savedData.setColor(this.startX + i, this.startY + i1, this.mapColors[i + i1 * this.width]);
                    }
                }
            }
        }
    }
}

