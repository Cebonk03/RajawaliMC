// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix;

import net.minecraft.util.datafix.fixes.References;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.CompoundTag;
import com.mojang.serialization.Dynamic;
import java.util.function.Function;
import java.util.Objects;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.datafixers.DataFixer;
import com.mojang.serialization.Codec;
import net.minecraft.SharedConstants;
import com.mojang.datafixers.DSL;
import java.util.Set;

public enum DataFixTypes
{
    LEVEL(References.LEVEL), 
    LEVEL_SUMMARY(References.LIGHTWEIGHT_LEVEL), 
    PLAYER(References.PLAYER), 
    CHUNK(References.CHUNK), 
    HOTBAR(References.HOTBAR), 
    OPTIONS(References.OPTIONS), 
    STRUCTURE(References.STRUCTURE), 
    STATS(References.STATS), 
    SAVED_DATA_COMMAND_STORAGE(References.SAVED_DATA_COMMAND_STORAGE), 
    SAVED_DATA_FORCED_CHUNKS(References.SAVED_DATA_TICKETS), 
    SAVED_DATA_MAP_DATA(References.SAVED_DATA_MAP_DATA), 
    SAVED_DATA_MAP_INDEX(References.SAVED_DATA_MAP_INDEX), 
    SAVED_DATA_RAIDS(References.SAVED_DATA_RAIDS), 
    SAVED_DATA_RANDOM_SEQUENCES(References.SAVED_DATA_RANDOM_SEQUENCES), 
    SAVED_DATA_SCOREBOARD(References.SAVED_DATA_SCOREBOARD), 
    SAVED_DATA_STOPWATCHES(References.SAVED_DATA_STOPWATCHES), 
    SAVED_DATA_STRUCTURE_FEATURE_INDICES(References.SAVED_DATA_STRUCTURE_FEATURE_INDICES), 
    SAVED_DATA_WORLD_BORDER(References.SAVED_DATA_WORLD_BORDER), 
    ADVANCEMENTS(References.ADVANCEMENTS), 
    POI_CHUNK(References.POI_CHUNK), 
    WORLD_GEN_SETTINGS(References.WORLD_GEN_SETTINGS), 
    ENTITY_CHUNK(References.ENTITY_CHUNK), 
    DEBUG_PROFILE(References.DEBUG_PROFILE);
    
    public static final Set<DSL.TypeReference> TYPES_FOR_LEVEL_LIST;
    private final DSL.TypeReference type;
    
    private DataFixTypes(final DSL.TypeReference type) {
        this.type = type;
    }
    
    static int currentVersion() {
        return SharedConstants.getCurrentVersion().dataVersion().version();
    }
    
    public <A> Codec<A> wrapCodec(final Codec<A> codec, final DataFixer dataFixer, final int dataVersion) {
        return new Codec<A>() {
            @Override
            public <T> DataResult<T> encode(final A input, final DynamicOps<T> ops, final T value) {
                return codec.encode(input, ops, value).flatMap(object -> ops.mergeToMap(object, ops.createString("DataVersion"), ops.createInt(DataFixTypes.currentVersion())));
            }
            
            @Override
            public <T> DataResult<Pair<A, T>> decode(final DynamicOps<T> ops, final T value) {
                final DataResult<T> value2 = ops.get(value, "DataVersion");
                Objects.requireNonNull(ops);
                final int i = value2.flatMap((Function<? super T, ? extends DataResult<Object>>)ops::getNumberValue).map((Function<? super Object, ?>)Number::intValue).result().orElse(dataVersion);
                final Dynamic<T> dynamic = new Dynamic<T>(ops, ops.remove(value, "DataVersion"));
                final Dynamic<T> dynamic2 = DataFixTypes.this.updateToCurrentVersion(dataFixer, dynamic, i);
                return codec.decode(dynamic2);
            }
        };
    }
    
    public <T> Dynamic<T> update(final DataFixer fixer, final Dynamic<T> input, final int version, final int newVersion) {
        return fixer.update(this.type, input, version, newVersion);
    }
    
    public <T> Dynamic<T> updateToCurrentVersion(final DataFixer fixer, final Dynamic<T> input, final int version) {
        return this.update(fixer, input, version, currentVersion());
    }
    
    public CompoundTag update(final DataFixer fixer, final CompoundTag tag, final int version, final int newVersion) {
        return this.update(fixer, new Dynamic<CompoundTag>((DynamicOps<CompoundTag>)NbtOps.INSTANCE, tag), version, newVersion).getValue();
    }
    
    public CompoundTag updateToCurrentVersion(final DataFixer fixer, final CompoundTag tag, final int version) {
        return this.update(fixer, tag, version, currentVersion());
    }
    
    static {
        TYPES_FOR_LEVEL_LIST = Set.of(DataFixTypes.LEVEL_SUMMARY.type);
    }
}
