// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.village.poi;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceMap;
import java.util.function.BiConsumer;
import net.minecraft.util.debug.DebugPoiInfo;
import net.minecraft.util.VisibleForDebug;
import java.util.function.Supplier;
import com.mojang.logging.LogUtils;
import java.util.Objects;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.minecraft.util.Util;
import net.minecraft.core.SectionPos;
import net.minecraft.core.BlockPos;
import java.util.stream.Stream;
import java.util.function.Predicate;
import java.util.function.Function;
import java.util.function.Consumer;
import it.unimi.dsi.fastutil.shorts.Short2ObjectOpenHashMap;
import java.util.List;
import com.google.common.collect.ImmutableList;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.Holder;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.shorts.Short2ObjectMap;
import org.slf4j.Logger;
import ca.spottedleaf.moonrise.patches.chunk_system.level.poi.ChunkSystemPoiSection;

public class PoiSection implements ChunkSystemPoiSection
{
    private static final Logger LOGGER;
    private final Short2ObjectMap<PoiRecord> records;
    private final Reference2ReferenceOpenHashMap<Holder<PoiType>, Set<PoiRecord>> byType;
    private final Runnable setDirty;
    private boolean isValid;
    private final Optional<PoiSection> noAllocOptional;
    
    public final Reference2ReferenceOpenHashMap<Holder<PoiType>, Set<PoiRecord>> getData() {
        return this.byType;
    }
    
    @Override
    public final boolean moonrise$isEmpty() {
        return this.isValid && this.records.isEmpty() && this.byType.isEmpty();
    }
    
    @Override
    public final Optional<PoiSection> moonrise$asOptional() {
        return this.noAllocOptional;
    }
    
    public PoiSection(final Runnable setDirty) {
        this(setDirty, true, (List<PoiRecord>)ImmutableList.of());
    }
    
    PoiSection(final Runnable setDirty, final boolean isValid, final List<PoiRecord> records) {
        this.records = (Short2ObjectMap<PoiRecord>)new Short2ObjectOpenHashMap();
        this.byType = new Reference2ReferenceOpenHashMap<Holder<PoiType>, Set<PoiRecord>>();
        this.noAllocOptional = Optional.of(this);
        this.setDirty = setDirty;
        this.isValid = isValid;
        records.forEach(this::add);
    }
    
    public Packed pack() {
        return new Packed(this.isValid, this.records.values().stream().map((Function<? super Object, ? extends PoiRecord.Packed>)PoiRecord::pack).toList());
    }
    
    public Stream<PoiRecord> getRecords(final Predicate<Holder<PoiType>> typePredicate, final PoiManager.Occupancy status) {
        return this.byType.reference2ReferenceEntrySet().stream().filter(entry -> typePredicate.test(entry.getKey())).flatMap(entry -> ((Set)entry.getValue()).stream()).filter(status.getTest());
    }
    
    public PoiRecord add(final BlockPos pos, final Holder<PoiType> poiType) {
        final PoiRecord poiRecord = new PoiRecord(pos, poiType, this.setDirty);
        if (this.add(poiRecord)) {
            PoiSection.LOGGER.debug("Added POI of type {} @ {}", poiType.getRegisteredName(), pos);
            this.setDirty.run();
            return poiRecord;
        }
        return null;
    }
    
    private boolean add(final PoiRecord _record) {
        final BlockPos pos = _record.getPos();
        final Holder<PoiType> poiType = _record.getPoiType();
        final short s = SectionPos.sectionRelativePos(pos);
        final PoiRecord poiRecord = this.records.get(s);
        if (poiRecord != null) {
            if (poiType.equals(poiRecord.getPoiType())) {
                return false;
            }
            Util.logAndPauseIfInIde("POI data mismatch: already registered at " + String.valueOf(pos));
        }
        this.records.put(s, _record);
        this.byType.computeIfAbsent(poiType, holder -> new ObjectOpenHashSet()).add(_record);
        return true;
    }
    
    public void remove(final BlockPos pos) {
        final PoiRecord poiRecord = this.records.remove(SectionPos.sectionRelativePos(pos));
        if (poiRecord == null) {
            PoiSection.LOGGER.error("POI data mismatch: never registered at {}", pos);
        }
        else {
            this.byType.get(poiRecord.getPoiType()).remove(poiRecord);
            final Logger logger = PoiSection.LOGGER;
            final String s = "Removed POI of type {} @ {}";
            final PoiRecord obj = poiRecord;
            Objects.requireNonNull(obj);
            final Object defer = LogUtils.defer((Supplier<Object>)obj::getPoiType);
            final PoiRecord obj2 = poiRecord;
            Objects.requireNonNull(obj2);
            logger.debug(s, defer, LogUtils.defer((Supplier<Object>)obj2::getPos));
            this.setDirty.run();
        }
    }
    
    @Deprecated
    @VisibleForDebug
    public int getFreeTickets(final BlockPos pos) {
        return this.getPoiRecord(pos).map((Function<? super PoiRecord, ? extends Integer>)PoiRecord::getFreeTickets).orElse(0);
    }
    
    public boolean release(final BlockPos pos) {
        final PoiRecord poiRecord = this.records.get(SectionPos.sectionRelativePos(pos));
        if (poiRecord == null) {
            throw Util.pauseInIde(new IllegalStateException("POI never registered at " + String.valueOf(pos)));
        }
        final boolean flag = poiRecord.releaseTicket();
        this.setDirty.run();
        return flag;
    }
    
    public boolean exists(final BlockPos pos, final Predicate<Holder<PoiType>> typePredicate) {
        return this.getType(pos).filter(typePredicate).isPresent();
    }
    
    public Optional<Holder<PoiType>> getType(final BlockPos pos) {
        return this.getPoiRecord(pos).map((Function<? super PoiRecord, ? extends Holder<PoiType>>)PoiRecord::getPoiType);
    }
    
    private Optional<PoiRecord> getPoiRecord(final BlockPos pos) {
        return Optional.ofNullable(this.records.get(SectionPos.sectionRelativePos(pos)));
    }
    
    public Optional<DebugPoiInfo> getDebugPoiInfo(final BlockPos pos) {
        return this.getPoiRecord(pos).map((Function<? super PoiRecord, ? extends DebugPoiInfo>)DebugPoiInfo::new);
    }
    
    public void refresh(final Consumer<BiConsumer<BlockPos, Holder<PoiType>>> posToTypeConsumer) {
        if (!this.isValid) {
            final Short2ObjectMap<PoiRecord> map = (Short2ObjectMap<PoiRecord>)new Short2ObjectOpenHashMap((Short2ObjectMap)this.records);
            this.clear();
            posToTypeConsumer.accept((blockPos, holder) -> {
                final short s = SectionPos.sectionRelativePos(blockPos);
                final PoiRecord poiRecord = map.computeIfAbsent(s, s1 -> new PoiRecord(blockPos, holder, this.setDirty));
                this.add(poiRecord);
                return;
            });
            this.isValid = true;
            this.setDirty.run();
        }
    }
    
    private void clear() {
        this.records.clear();
        this.byType.clear();
    }
    
    boolean isValid() {
        return this.isValid;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    record Packed(boolean isValid, List<PoiRecord.Packed> records) {
        public static final Codec<Packed> CODEC;
        
        public PoiSection unpack(final Runnable setDirty) {
            return new PoiSection(setDirty, this.isValid, this.records.stream().map(packed -> packed.unpack(setDirty)).toList());
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.BOOL.lenientOptionalFieldOf("Valid", false).forGetter(Packed::isValid), PoiRecord.Packed.CODEC.listOf().fieldOf("Records").forGetter(Packed::records)).apply(instance, Packed::new));
        }
    }
}
