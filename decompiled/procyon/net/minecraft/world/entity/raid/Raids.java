// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.raid;

import java.util.function.BiFunction;
import net.minecraft.util.datafix.DataFixTypes;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.VisibleForDebug;
import java.util.stream.Stream;
import java.util.function.Predicate;
import java.util.Objects;
import java.util.function.Function;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.core.Vec3i;
import java.util.function.Supplier;
import com.mojang.serialization.DynamicOps;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.core.Position;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.tags.PoiTypeTags;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.server.level.ServerLevel;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.OptionalInt;
import java.util.Iterator;
import java.util.List;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.core.Holder;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.world.level.saveddata.SavedDataType;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.saveddata.SavedData;

public class Raids extends SavedData
{
    private static final String RAID_FILE_ID = "raids";
    public static final Codec<Raids> CODEC;
    public static final SavedDataType<Raids> TYPE;
    public static final SavedDataType<Raids> TYPE_END;
    public final Int2ObjectMap<Raid> raidMap;
    private int nextId;
    private int tick;
    
    public static SavedDataType<Raids> getType(final Holder<DimensionType> dimension) {
        return dimension.is(BuiltinDimensionTypes.END) ? Raids.TYPE_END : Raids.TYPE;
    }
    
    public Raids() {
        this.raidMap = new Int2ObjectOpenHashMap<Raid>();
        this.nextId = 1;
        this.setDirty();
    }
    
    private Raids(final List<RaidWithId> raids, final int nextId, final int tick) {
        this.raidMap = new Int2ObjectOpenHashMap<Raid>();
        this.nextId = 1;
        for (final RaidWithId raidWithId : raids) {
            this.raidMap.put(raidWithId.id, raidWithId.raid);
            raidWithId.raid.idOrNegativeOne = raidWithId.id;
        }
        this.nextId = nextId;
        this.tick = tick;
    }
    
    public Raid get(final int id) {
        return this.raidMap.get(id);
    }
    
    public OptionalInt getId(final Raid raid) {
        for (final Int2ObjectMap.Entry<Raid> entry : this.raidMap.int2ObjectEntrySet()) {
            if (entry.getValue() == raid) {
                return OptionalInt.of(entry.getIntKey());
            }
        }
        return OptionalInt.empty();
    }
    
    public void tick(final ServerLevel level) {
        ++this.tick;
        final Iterator<Raid> iterator = this.raidMap.values().iterator();
        while (iterator.hasNext()) {
            final Raid raid = iterator.next();
            if (!level.getGameRules().get(GameRules.RAIDS)) {
                raid.stop();
            }
            if (raid.isStopped()) {
                iterator.remove();
                this.setDirty();
            }
            else {
                raid.tick(level);
            }
        }
        if (this.tick % 200 == 0) {
            this.setDirty();
        }
    }
    
    public static boolean canJoinRaid(final Raider raider) {
        return raider.isAlive() && raider.canJoinRaid() && raider.getNoActionTime() <= 2400;
    }
    
    public Raid createOrExtendRaid(final ServerPlayer player, final BlockPos pos) {
        if (player.isSpectator()) {
            return null;
        }
        final ServerLevel serverLevel = player.level();
        if (!serverLevel.getGameRules().get(GameRules.RAIDS)) {
            return null;
        }
        if (!serverLevel.environmentAttributes().getValue(EnvironmentAttributes.CAN_START_RAID, pos)) {
            return null;
        }
        final List<PoiRecord> list = serverLevel.getPoiManager().getInRange(holder -> holder.is(PoiTypeTags.VILLAGE), pos, 64, PoiManager.Occupancy.IS_OCCUPIED).toList();
        int i = 0;
        Vec3 vec3 = Vec3.ZERO;
        for (final PoiRecord poiRecord : list) {
            final BlockPos pos2 = poiRecord.getPos();
            vec3 = vec3.add(pos2.getX(), pos2.getY(), pos2.getZ());
            ++i;
        }
        BlockPos blockPos;
        if (i > 0) {
            vec3 = vec3.scale(1.0 / i);
            blockPos = BlockPos.containing(vec3);
        }
        else {
            blockPos = pos;
        }
        final Raid raid = this.getOrCreateRaid(serverLevel, blockPos);
        if (!raid.isStarted() || (raid.isInProgress() && raid.getRaidOmenLevel() < raid.getMaxRaidOmenLevel())) {
            if (!CraftEventFactory.callRaidTriggerEvent(serverLevel, raid, player)) {
                player.removeEffect(MobEffects.RAID_OMEN);
                return null;
            }
            if (!raid.isStarted() && !this.raidMap.containsValue(raid)) {
                this.raidMap.put(this.getUniqueId(), raid);
                raid.idOrNegativeOne = this.nextId;
            }
            raid.absorbRaidOmen(player);
        }
        this.setDirty();
        return raid;
    }
    
    private Raid getOrCreateRaid(final ServerLevel level, final BlockPos pos) {
        final Raid raidAt = level.getRaidAt(pos);
        return (raidAt != null) ? raidAt : new Raid(pos, level.getDifficulty());
    }
    
    public static Raids load(final CompoundTag tag) {
        return Raids.CODEC.parse((DynamicOps<CompoundTag>)NbtOps.INSTANCE, tag).resultOrPartial().orElseGet(Raids::new);
    }
    
    private int getUniqueId() {
        return ++this.nextId;
    }
    
    public Raid getNearbyRaid(final BlockPos pos, final int distance) {
        Raid raid = null;
        double d = distance;
        for (final Raid raid2 : this.raidMap.values()) {
            final double d2 = raid2.getCenter().distSqr(pos);
            if (raid2.isActive() && d2 < d) {
                raid = raid2;
                d = d2;
            }
        }
        return raid;
    }
    
    @VisibleForDebug
    public List<BlockPos> getRaidCentersInChunk(final ChunkPos chunkPos) {
        final Stream<Object> map = this.raidMap.values().stream().map((Function<? super Object, ?>)Raid::getCenter);
        Objects.requireNonNull(chunkPos);
        return map.filter((Predicate<? super Object>)chunkPos::contains).toList();
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(RaidWithId.CODEC.listOf().optionalFieldOf("raids", List.of()).forGetter(raids -> raids.raidMap.int2ObjectEntrySet().stream().map((Function<? super Object, ?>)RaidWithId::from).toList()), Codec.INT.fieldOf("next_id").forGetter(raids -> raids.nextId), Codec.INT.fieldOf("tick").forGetter(raids -> raids.tick)).apply(instance, Raids::new));
        TYPE = new SavedDataType<Raids>("raids", Raids::new, Raids.CODEC, DataFixTypes.SAVED_DATA_RAIDS);
        TYPE_END = new SavedDataType<Raids>("raids_end", Raids::new, Raids.CODEC, DataFixTypes.SAVED_DATA_RAIDS);
    }
    
    record RaidWithId(int id, Raid raid) {
        public static final Codec<RaidWithId> CODEC;
        
        public static RaidWithId from(final Int2ObjectMap.Entry<Raid> entry) {
            return new RaidWithId(entry.getIntKey(), entry.getValue());
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.INT.fieldOf("id").forGetter(RaidWithId::id), Raid.MAP_CODEC.forGetter(RaidWithId::raid)).apply(instance, RaidWithId::new));
        }
    }
}
