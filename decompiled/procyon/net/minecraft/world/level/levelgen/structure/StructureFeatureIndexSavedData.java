// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure;

import java.util.function.Function;
import it.unimi.dsi.fastutil.longs.LongCollection;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedDataType;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.world.level.saveddata.SavedData;

public class StructureFeatureIndexSavedData extends SavedData
{
    private final LongSet all;
    private final LongSet remaining;
    private static final Codec<LongSet> LONG_SET;
    public static final Codec<StructureFeatureIndexSavedData> CODEC;
    
    public static SavedDataType<StructureFeatureIndexSavedData> type(final String id) {
        return new SavedDataType<StructureFeatureIndexSavedData>(id, StructureFeatureIndexSavedData::new, StructureFeatureIndexSavedData.CODEC, DataFixTypes.SAVED_DATA_STRUCTURE_FEATURE_INDICES);
    }
    
    private StructureFeatureIndexSavedData(final LongSet all, final LongSet remaining) {
        this.all = all;
        this.remaining = remaining;
    }
    
    public StructureFeatureIndexSavedData() {
        this(new LongOpenHashSet(), new LongOpenHashSet());
    }
    
    public void addIndex(final long index) {
        this.all.add(index);
        this.remaining.add(index);
        this.setDirty();
    }
    
    public boolean hasStartIndex(final long index) {
        return this.all.contains(index);
    }
    
    public boolean hasUnhandledIndex(final long index) {
        return this.remaining.contains(index);
    }
    
    public void removeIndex(final long index) {
        if (this.remaining.remove(index)) {
            this.setDirty();
        }
    }
    
    public LongSet getAll() {
        return this.all;
    }
    
    static {
        LONG_SET = Codec.LONG_STREAM.xmap((Function<? super Object, ? extends LongSet>)LongOpenHashSet::toSet, (Function<? super LongSet, ?>)LongCollection::longStream);
        CODEC = RecordCodecBuilder.create(instance -> instance.group(StructureFeatureIndexSavedData.LONG_SET.fieldOf("All").forGetter(data -> data.all), StructureFeatureIndexSavedData.LONG_SET.fieldOf("Remaining").forGetter(data -> data.remaining)).apply(instance, StructureFeatureIndexSavedData::new));
    }
}
