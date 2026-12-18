// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraft.core.Holder;
import java.util.function.Function;
import net.minecraft.util.Util;
import com.mojang.serialization.Codec;
import java.util.Map;

record MapDecorations(Map<String, Entry> decorations) {
    public static final MapDecorations EMPTY;
    public static final Codec<MapDecorations> CODEC;
    
    public MapDecorations withDecoration(final String type, final Entry entry) {
        return new MapDecorations(Util.copyAndPut(this.decorations, type, entry));
    }
    
    static {
        EMPTY = new MapDecorations(Map.of());
        CODEC = Codec.unboundedMap(Codec.STRING, Entry.CODEC).xmap((Function<? super Object, ? extends MapDecorations>)MapDecorations::new, (Function<? super MapDecorations, ?>)MapDecorations::decorations);
    }
    
    record Entry(Holder<MapDecorationType> type, double x, double z, float rotation) {
        public static final Codec<Entry> CODEC;
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(MapDecorationType.CODEC.fieldOf("type").forGetter(Entry::type), Codec.DOUBLE.fieldOf("x").forGetter(Entry::x), Codec.DOUBLE.fieldOf("z").forGetter(Entry::z), Codec.FLOAT.fieldOf("rotation").forGetter(Entry::rotation)).apply(instance, Entry::new));
        }
    }
}
