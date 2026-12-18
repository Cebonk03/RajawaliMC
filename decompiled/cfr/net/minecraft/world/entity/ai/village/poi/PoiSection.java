/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.ai.village.poi;

import ca.spottedleaf.moonrise.patches.chunk_system.level.poi.ChunkSystemPoiSection;
import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.shorts.Short2ObjectMap;
import it.unimi.dsi.fastutil.shorts.Short2ObjectOpenHashMap;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Util;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.util.debug.DebugPoiInfo;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public class PoiSection
implements ChunkSystemPoiSection {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final Short2ObjectMap<PoiRecord> records = new Short2ObjectOpenHashMap<PoiRecord>();
    private final Reference2ReferenceOpenHashMap<Holder<PoiType>, Set<PoiRecord>> byType = new Reference2ReferenceOpenHashMap();
    private final Runnable setDirty;
    private boolean isValid;
    private final Optional<PoiSection> noAllocOptional = Optional.of(this);
    private static transient /* synthetic */ String NNUUjuneyw = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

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

    public PoiSection(Runnable setDirty) {
        this(setDirty, true, ImmutableList.of());
    }

    PoiSection(Runnable setDirty, boolean isValid, List<PoiRecord> records) {
        this.setDirty = setDirty;
        this.isValid = isValid;
        records.forEach(this::add);
    }

    public Packed pack() {
        return new Packed(this.isValid, this.records.values().stream().map(PoiRecord::pack).toList());
    }

    public Stream<PoiRecord> getRecords(Predicate<Holder<PoiType>> typePredicate, PoiManager.Occupancy status) {
        return this.byType.reference2ReferenceEntrySet().stream().filter(entry -> typePredicate.test((Holder)entry.getKey())).flatMap(entry -> ((Set)entry.getValue()).stream()).filter(status.getTest());
    }

    public @Nullable PoiRecord add(BlockPos pos, Holder<PoiType> poiType) {
        PoiRecord poiRecord = new PoiRecord(pos, poiType, this.setDirty);
        if (this.add(poiRecord)) {
            LOGGER.debug("Added POI of type {} @ {}", (Object)poiType.getRegisteredName(), (Object)pos);
            this.setDirty.run();
            return poiRecord;
        }
        return null;
    }

    private boolean add(PoiRecord _record) {
        BlockPos pos = _record.getPos();
        Holder<PoiType> poiType = _record.getPoiType();
        short s = SectionPos.sectionRelativePos(pos);
        PoiRecord poiRecord = (PoiRecord)this.records.get(s);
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

    public void remove(BlockPos pos) {
        PoiRecord poiRecord = (PoiRecord)this.records.remove(SectionPos.sectionRelativePos(pos));
        if (poiRecord == null) {
            LOGGER.error("POI data mismatch: never registered at {}", (Object)pos);
        } else {
            this.byType.get(poiRecord.getPoiType()).remove(poiRecord);
            LOGGER.debug("Removed POI of type {} @ {}", LogUtils.defer(poiRecord::getPoiType), LogUtils.defer(poiRecord::getPos));
            this.setDirty.run();
        }
    }

    @Deprecated
    @VisibleForDebug
    public int getFreeTickets(BlockPos pos) {
        return this.getPoiRecord(pos).map(PoiRecord::getFreeTickets).orElse(0);
    }

    public boolean release(BlockPos pos) {
        PoiRecord poiRecord = (PoiRecord)this.records.get(SectionPos.sectionRelativePos(pos));
        if (poiRecord == null) {
            throw Util.pauseInIde(new IllegalStateException("POI never registered at " + String.valueOf(pos)));
        }
        boolean flag = poiRecord.releaseTicket();
        this.setDirty.run();
        return flag;
    }

    public boolean exists(BlockPos pos, Predicate<Holder<PoiType>> typePredicate) {
        return this.getType(pos).filter(typePredicate).isPresent();
    }

    public Optional<Holder<PoiType>> getType(BlockPos pos) {
        return this.getPoiRecord(pos).map(PoiRecord::getPoiType);
    }

    private Optional<PoiRecord> getPoiRecord(BlockPos pos) {
        return Optional.ofNullable((PoiRecord)this.records.get(SectionPos.sectionRelativePos(pos)));
    }

    public Optional<DebugPoiInfo> getDebugPoiInfo(BlockPos pos) {
        return this.getPoiRecord(pos).map(DebugPoiInfo::new);
    }

    public void refresh(Consumer<BiConsumer<BlockPos, Holder<PoiType>>> posToTypeConsumer) {
        if (!this.isValid) {
            Short2ObjectOpenHashMap<PoiRecord> map = new Short2ObjectOpenHashMap<PoiRecord>(this.records);
            this.clear();
            posToTypeConsumer.accept((blockPos, holder) -> {
                short s = SectionPos.sectionRelativePos(blockPos);
                PoiRecord poiRecord = map.computeIfAbsent(s, s1 -> new PoiRecord((BlockPos)blockPos, (Holder<PoiType>)holder, this.setDirty));
                this.add(poiRecord);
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

    public record Packed(boolean isValid, List<PoiRecord.Packed> records) {
        public static final Codec<Packed> CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.BOOL.lenientOptionalFieldOf("Valid", false).forGetter(Packed::isValid), ((MapCodec)PoiRecord.Packed.CODEC.listOf().fieldOf("Records")).forGetter(Packed::records)).apply((Applicative<Packed, ?>)instance, Packed::new));
        private static transient /* synthetic */ String vzFhVQnIlQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public PoiSection unpack(Runnable setDirty) {
            return new PoiSection(setDirty, this.isValid, this.records.stream().map(packed -> packed.unpack(setDirty)).toList());
        }
    }
}

