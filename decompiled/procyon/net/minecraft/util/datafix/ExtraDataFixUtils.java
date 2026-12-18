// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix;

import net.minecraft.util.Util;
import com.mojang.datafixers.OpticFinder;
import com.mojang.serialization.DataResult;
import com.mojang.datafixers.DataFixUtils;
import java.util.Objects;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import java.util.Map;
import java.util.function.Function;
import com.mojang.datafixers.functions.PointFreeRule;
import com.mojang.datafixers.RewriteResult;
import java.util.BitSet;
import com.mojang.datafixers.View;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.serialization.DynamicOps;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.types.Type;
import java.util.stream.IntStream;
import java.util.Optional;
import com.mojang.serialization.Dynamic;

public class ExtraDataFixUtils
{
    public static Dynamic<?> fixBlockPos(final Dynamic<?> data) {
        final Optional<Number> optional = data.get("X").asNumber().result();
        final Optional<Number> optional2 = data.get("Y").asNumber().result();
        final Optional<Number> optional3 = data.get("Z").asNumber().result();
        return (!optional.isEmpty() && !optional2.isEmpty() && !optional3.isEmpty()) ? createBlockPos(data, optional.get().intValue(), optional2.get().intValue(), optional3.get().intValue()) : data;
    }
    
    public static Dynamic<?> fixInlineBlockPos(final Dynamic<?> data, final String xField, final String yField, final String zField, final String newPosField) {
        final Optional<Number> optional = data.get(xField).asNumber().result();
        final Optional<Number> optional2 = data.get(yField).asNumber().result();
        final Optional<Number> optional3 = data.get(zField).asNumber().result();
        return (!optional.isEmpty() && !optional2.isEmpty() && !optional3.isEmpty()) ? data.remove(xField).remove(yField).remove(zField).set(newPosField, createBlockPos(data, optional.get().intValue(), optional2.get().intValue(), optional3.get().intValue())) : data;
    }
    
    public static Dynamic<?> createBlockPos(final Dynamic<?> data, final int x, final int y, final int z) {
        return data.createIntList(IntStream.of(x, y, z));
    }
    
    public static <T, R> Typed<R> cast(final Type<R> type, final Typed<T> data) {
        return (Typed<R>)new Typed((Type)type, data.getOps(), data.getValue());
    }
    
    public static <T> Typed<T> cast(final Type<T> type, final Object data, final DynamicOps<?> ops) {
        return (Typed<T>)new Typed((Type)type, (DynamicOps)ops, data);
    }
    
    public static Type<?> patchSubType(final Type<?> type, final Type<?> oldSubType, final Type<?> newSubType) {
        return type.all(typePatcher(oldSubType, newSubType), true, false).view().newType();
    }
    
    private static <A, B> TypeRewriteRule typePatcher(final Type<A> oldType, final Type<B> newType) {
        final RewriteResult<A, B> rewriteResult = (RewriteResult<A, B>)RewriteResult.create(View.create("Patcher", (Type)oldType, (Type)newType, dynamicOps -> object -> {
            throw new UnsupportedOperationException();
        }), new BitSet());
        return TypeRewriteRule.everywhere(TypeRewriteRule.ifSame((Type)oldType, (RewriteResult)rewriteResult), PointFreeRule.nop(), true, true);
    }
    
    @SafeVarargs
    public static <T> Function<Typed<?>, Typed<?>> chainAllFilters(final Function<Typed<?>, Typed<?>>... filters) {
        return (Function<Typed<?>, Typed<?>>)(typed -> {
            int i = 0;
            for (int length = filters.length; i < length; ++i) {
                final Function<Typed<?>, Typed<?>> function = filters[i];
                typed = function.apply((Typed<?>)typed);
            }
            return typed;
        });
    }
    
    public static Dynamic<?> blockState(final String blockId, final Map<String, String> properties) {
        final Dynamic<Tag> dynamic = new Dynamic<Tag>(NbtOps.INSTANCE, new CompoundTag());
        Dynamic<Tag> dynamic2 = dynamic.set("Name", dynamic.createString(blockId));
        if (!properties.isEmpty()) {
            dynamic2 = dynamic2.set("Properties", dynamic.createMap(properties.entrySet().stream().collect(Collectors.toMap(entry -> dynamic.createString(entry.getKey()), entry -> dynamic.createString(entry.getValue())))));
        }
        return dynamic2;
    }
    
    public static Dynamic<?> blockState(final String blockId) {
        return blockState(blockId, Map.of());
    }
    
    public static Dynamic<?> fixStringField(final Dynamic<?> data, final String fieldName, final UnaryOperator<String> fixer) {
        return data.update(fieldName, dynamic -> {
            dynamic.asString().map(fixer);
            Objects.requireNonNull(data);
            final DataResult dataResult;
            return DataFixUtils.orElse(dataResult.map(data::createString).result(), dynamic);
        });
    }
    
    public static String dyeColorIdToName(final int colorId) {
        return switch (colorId) {
            case 1 -> "orange";
            case 2 -> "magenta";
            case 3 -> "light_blue";
            case 4 -> "yellow";
            case 5 -> "lime";
            case 6 -> "pink";
            case 7 -> "gray";
            case 8 -> "light_gray";
            case 9 -> "cyan";
            case 10 -> "purple";
            case 11 -> "blue";
            case 12 -> "brown";
            case 13 -> "green";
            case 14 -> "red";
            case 15 -> "black";
            default -> "white";
        };
    }
    
    public static <T> Typed<?> readAndSet(final Typed<?> typed, final OpticFinder<T> optic, final Dynamic<?> data) {
        return (Typed<?>)typed.set((OpticFinder)optic, (Typed)Util.readTypedOrThrow(optic.type(), data, true));
    }
}
