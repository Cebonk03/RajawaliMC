// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.saveddata.maps;

import net.minecraft.util.datafix.DataFixTypes;
import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.world.level.saveddata.SavedDataType;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.saveddata.SavedData;

public class MapIndex extends SavedData
{
    private static final int NO_MAP_ID = -1;
    public static final Codec<MapIndex> CODEC;
    public static final SavedDataType<MapIndex> TYPE;
    private final AtomicInteger lastMapId;
    
    public MapIndex() {
        this(-1);
    }
    
    public MapIndex(final int lastMapId) {
        (this.lastMapId = new AtomicInteger()).set(lastMapId);
    }
    
    public MapId getNextMapId() {
        final MapId mapId = new MapId(this.lastMapId.incrementAndGet());
        this.setDirty();
        return mapId;
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.INT.optionalFieldOf("map", -1).forGetter(mapIndex -> mapIndex.lastMapId.get())).apply(instance, MapIndex::new));
        TYPE = new SavedDataType<MapIndex>("idcounts", MapIndex::new, MapIndex.CODEC, DataFixTypes.SAVED_DATA_MAP_INDEX);
    }
}
