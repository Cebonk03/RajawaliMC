// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import net.minecraft.util.StringRepresentable;
import com.mojang.serialization.Codec;
import java.util.function.BiFunction;
import java.util.Optional;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.google.common.collect.ImmutableList;
import com.mojang.logging.LogUtils;
import java.util.stream.Stream;
import org.slf4j.Logger;
import java.util.List;
import com.mojang.serialization.DataResult;
import java.util.function.Function;
import com.mojang.serialization.MapCodec;

public interface ListOperation
{
    public static final MapCodec<ListOperation> UNLIMITED_CODEC = codec(Integer.MAX_VALUE);
    
    default MapCodec<ListOperation> codec(final int maxSize) {
        return Type.CODEC.dispatchMap("mode", (Function<? super ListOperation, ? extends Type>)ListOperation::mode, type -> type.mapCodec).validate(listOperation -> {
            if (listOperation instanceof final ReplaceSection replaceSection) {
                if (replaceSection.size().isPresent()) {
                    final int i = replaceSection.size().get();
                    if (i > maxSize) {
                        return DataResult.error(() -> "Size value too large: " + i + ", max size is " + maxSize);
                    }
                }
            }
            return (DataResult<Object>)DataResult.success(listOperation);
        });
    }
    
    Type mode();
    
    default <T> List<T> apply(final List<T> currentValue, final List<T> operand) {
        return this.apply(currentValue, operand, Integer.MAX_VALUE);
    }
    
     <T> List<T> apply(final List<T> p0, final List<T> p1, final int p2);
    
    public static class Append implements ListOperation
    {
        private static final Logger LOGGER;
        public static final Append INSTANCE;
        public static final MapCodec<Append> MAP_CODEC;
        
        private Append() {
        }
        
        @Override
        public Type mode() {
            return Type.APPEND;
        }
        
        @Override
        public <T> List<T> apply(final List<T> currentValue, final List<T> operand, final int maxSize) {
            if (currentValue.size() + operand.size() > maxSize) {
                Append.LOGGER.error("Contents overflow in section append");
                return currentValue;
            }
            return Stream.concat(currentValue.stream(), operand.stream()).toList();
        }
        
        static {
            LOGGER = LogUtils.getLogger();
            INSTANCE = new Append();
            MAP_CODEC = MapCodec.unit(() -> Append.INSTANCE);
        }
    }
    
    record Insert(int offset) implements ListOperation {
        private static final Logger LOGGER;
        public static final MapCodec<Insert> MAP_CODEC;
        
        @Override
        public Type mode() {
            return Type.INSERT;
        }
        
        @Override
        public <T> List<T> apply(final List<T> currentValue, final List<T> operand, final int maxSize) {
            final int size = currentValue.size();
            if (this.offset > size) {
                Insert.LOGGER.error("Cannot insert when offset is out of bounds");
                return currentValue;
            }
            if (size + operand.size() > maxSize) {
                Insert.LOGGER.error("Contents overflow in section insertion");
                return currentValue;
            }
            final ImmutableList.Builder<T> builder = ImmutableList.builder();
            builder.addAll((Iterable<? extends T>)currentValue.subList(0, this.offset));
            builder.addAll((Iterable<? extends T>)operand);
            builder.addAll((Iterable<? extends T>)currentValue.subList(this.offset, size));
            return builder.build();
        }
        
        static {
            LOGGER = LogUtils.getLogger();
            MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("offset", 0).forGetter(Insert::offset)).apply(instance, Insert::new));
        }
    }
    
    public static class ReplaceAll implements ListOperation
    {
        public static final ReplaceAll INSTANCE;
        public static final MapCodec<ReplaceAll> MAP_CODEC;
        
        private ReplaceAll() {
        }
        
        @Override
        public Type mode() {
            return Type.REPLACE_ALL;
        }
        
        @Override
        public <T> List<T> apply(final List<T> currentValue, final List<T> operand, final int maxSize) {
            return operand;
        }
        
        static {
            INSTANCE = new ReplaceAll();
            MAP_CODEC = MapCodec.unit(() -> ReplaceAll.INSTANCE);
        }
    }
    
    record ReplaceSection(int offset, Optional<Integer> size) implements ListOperation {
        private static final Logger LOGGER;
        public static final MapCodec<ReplaceSection> MAP_CODEC;
        
        public ReplaceSection(final int offset) {
            this(offset, Optional.empty());
        }
        
        @Override
        public Type mode() {
            return Type.REPLACE_SECTION;
        }
        
        @Override
        public <T> List<T> apply(final List<T> currentValue, final List<T> operand, final int maxSize) {
            final int size = currentValue.size();
            if (this.offset > size) {
                ReplaceSection.LOGGER.error("Cannot replace when offset is out of bounds");
                return currentValue;
            }
            final ImmutableList.Builder<T> builder = ImmutableList.builder();
            builder.addAll((Iterable<? extends T>)currentValue.subList(0, this.offset));
            builder.addAll((Iterable<? extends T>)operand);
            final int i = this.offset + this.size.orElse(operand.size());
            if (i < size) {
                builder.addAll((Iterable<? extends T>)currentValue.subList(i, size));
            }
            final List<T> list = builder.build();
            if (list.size() > maxSize) {
                ReplaceSection.LOGGER.error("Contents overflow in section replacement");
                return currentValue;
            }
            return list;
        }
        
        static {
            LOGGER = LogUtils.getLogger();
            MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("offset", 0).forGetter(ReplaceSection::offset), ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("size").forGetter(ReplaceSection::size)).apply(instance, ReplaceSection::new));
        }
    }
    
    record StandAlone<T>(List<T> value, ListOperation operation) {
        public static <T> Codec<StandAlone<T>> codec(final Codec<T> elementCodec, final int maxSize) {
            return RecordCodecBuilder.create(instance -> instance.group(elementCodec.sizeLimitedListOf(maxSize).fieldOf("values").forGetter(standAlone -> standAlone.value), ListOperation.codec(maxSize).forGetter(standAlone -> standAlone.operation)).apply(instance, StandAlone::new));
        }
        
        public List<T> apply(final List<T> list) {
            return this.operation.apply(list, this.value);
        }
    }
    
    public enum Type implements StringRepresentable
    {
        REPLACE_ALL("replace_all", (MapCodec<? extends ListOperation>)ReplaceAll.MAP_CODEC), 
        REPLACE_SECTION("replace_section", (MapCodec<? extends ListOperation>)ReplaceSection.MAP_CODEC), 
        INSERT("insert", (MapCodec<? extends ListOperation>)Insert.MAP_CODEC), 
        APPEND("append", (MapCodec<? extends ListOperation>)Append.MAP_CODEC);
        
        public static final Codec<Type> CODEC;
        private final String id;
        final MapCodec<? extends ListOperation> mapCodec;
        
        private Type(final String id, final MapCodec<? extends ListOperation> mapCodec) {
            this.id = id;
            this.mapCodec = mapCodec;
        }
        
        public MapCodec<? extends ListOperation> mapCodec() {
            return this.mapCodec;
        }
        
        @Override
        public String getSerializedName() {
            return this.id;
        }
        
        static {
            CODEC = StringRepresentable.fromEnum(Type::values);
        }
    }
}
