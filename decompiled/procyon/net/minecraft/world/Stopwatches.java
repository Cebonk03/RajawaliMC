// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world;

import net.minecraft.util.datafix.DataFixTypes;
import java.util.function.Function;
import net.minecraft.util.Util;
import java.util.Collection;
import java.util.List;
import java.util.function.UnaryOperator;
import java.util.TreeMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.resources.Identifier;
import java.util.Map;
import net.minecraft.world.level.saveddata.SavedDataType;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.saveddata.SavedData;

public class Stopwatches extends SavedData
{
    private static final Codec<Stopwatches> CODEC;
    public static final SavedDataType<Stopwatches> TYPE;
    private final Map<Identifier, Stopwatch> stopwatches;
    
    private Stopwatches() {
        this.stopwatches = new Object2ObjectOpenHashMap<Identifier, Stopwatch>();
    }
    
    private static Stopwatches unpack(final Map<Identifier, Long> packed) {
        final Stopwatches stopwatches = new Stopwatches();
        final long l = currentTime();
        packed.forEach((identifier, _long) -> stopwatches.stopwatches.put(identifier, new Stopwatch(l, _long)));
        return stopwatches;
    }
    
    private Map<Identifier, Long> pack() {
        final long l = currentTime();
        final Map<Identifier, Long> map = new TreeMap<Identifier, Long>();
        this.stopwatches.forEach((identifier, stopwatch) -> map.put(identifier, stopwatch.elapsedMilliseconds(l)));
        return map;
    }
    
    public Stopwatch get(final Identifier id) {
        return this.stopwatches.get(id);
    }
    
    public boolean add(final Identifier id, final Stopwatch stopwatch) {
        if (this.stopwatches.putIfAbsent(id, stopwatch) == null) {
            this.setDirty();
            return true;
        }
        return false;
    }
    
    public boolean update(final Identifier id, final UnaryOperator<Stopwatch> operator) {
        if (this.stopwatches.computeIfPresent(id, (identifier, stopwatch) -> operator.apply(stopwatch)) != null) {
            this.setDirty();
            return true;
        }
        return false;
    }
    
    public boolean remove(final Identifier id) {
        final boolean flag = this.stopwatches.remove(id) != null;
        if (flag) {
            this.setDirty();
        }
        return flag;
    }
    
    @Override
    public boolean isDirty() {
        return super.isDirty() || !this.stopwatches.isEmpty();
    }
    
    public List<Identifier> ids() {
        return List.copyOf((Collection<? extends Identifier>)this.stopwatches.keySet());
    }
    
    public static long currentTime() {
        return Util.getMillis();
    }
    
    static {
        CODEC = Codec.unboundedMap(Identifier.CODEC, Codec.LONG).fieldOf("stopwatches").codec().xmap((Function<? super Object, ? extends Stopwatches>)Stopwatches::unpack, (Function<? super Stopwatches, ?>)Stopwatches::pack);
        TYPE = new SavedDataType<Stopwatches>("stopwatches", Stopwatches::new, Stopwatches.CODEC, DataFixTypes.SAVED_DATA_STOPWATCHES);
    }
}
