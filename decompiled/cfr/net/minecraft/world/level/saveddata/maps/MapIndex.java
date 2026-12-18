/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.saveddata.maps;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.saveddata.maps.MapId;

public class MapIndex
extends SavedData {
    private static final int NO_MAP_ID = -1;
    public static final Codec<MapIndex> CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.INT.optionalFieldOf("map", -1).forGetter(mapIndex -> mapIndex.lastMapId.get())).apply((Applicative<MapIndex, ?>)instance, MapIndex::new));
    public static final SavedDataType<MapIndex> TYPE = new SavedDataType<MapIndex>("idcounts", MapIndex::new, CODEC, DataFixTypes.SAVED_DATA_MAP_INDEX);
    private final AtomicInteger lastMapId = new AtomicInteger();
    private static transient /* synthetic */ String MOdMGhWkbo = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public MapIndex() {
        this(-1);
    }

    public MapIndex(int lastMapId) {
        this.lastMapId.set(lastMapId);
    }

    public MapId getNextMapId() {
        MapId mapId = new MapId(this.lastMapId.incrementAndGet());
        this.setDirty();
        return mapId;
    }
}

