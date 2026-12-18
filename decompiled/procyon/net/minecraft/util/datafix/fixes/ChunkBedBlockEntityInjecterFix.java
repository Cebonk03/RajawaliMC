// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.serialization.DynamicOps;
import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Iterator;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.util.Pair;
import com.google.common.collect.Streams;
import java.util.function.Function;
import com.google.common.collect.Lists;
import com.mojang.datafixers.OpticFinder;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.List;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class ChunkBedBlockEntityInjecterFix extends DataFix
{
    public ChunkBedBlockEntityInjecterFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }
    
    public TypeRewriteRule makeRule() {
        final Type<?> type = this.getOutputSchema().getType(References.CHUNK);
        final Type<?> type2 = type.findFieldType("Level");
        final Type<?> fieldType = type2.findFieldType("TileEntities");
        if (fieldType instanceof List.ListType) {
            final List.ListType<?> listType = (List.ListType<?>)fieldType;
            return this.cap(type2, listType);
        }
        throw new IllegalStateException("Tile entity type is not a list type.");
    }
    
    private <TE> TypeRewriteRule cap(final Type<?> levelType, final List.ListType<TE> tileEntityTypes) {
        final Type<TE> element = tileEntityTypes.getElement();
        final OpticFinder<?> opticFinder = DSL.fieldFinder("Level", levelType);
        final OpticFinder<java.util.List<TE>> opticFinder2 = DSL.fieldFinder("TileEntities", tileEntityTypes);
        final int i = 416;
        return TypeRewriteRule.seq(this.fixTypeEverywhere("InjectBedBlockEntityType", (Type<?>)this.getInputSchema().findChoiceType(References.BLOCK_ENTITY), (Type<?>)this.getOutputSchema().findChoiceType(References.BLOCK_ENTITY), dynamicOps -> pair -> pair), this.fixTypeEverywhereTyped("BedBlockEntityInjecter", this.getOutputSchema().getType(References.CHUNK), typed -> {
            final Typed<?> typed2 = (Typed<?>)typed.getTyped(opticFinder);
            final Dynamic<?> dynamic = (Dynamic<?>)typed2.get((OpticFinder)DSL.remainderFinder());
            final int _int = dynamic.get("xPos").asInt(0);
            final int _int2 = dynamic.get("zPos").asInt(0);
            final java.util.List<Object> list = Lists.newArrayList((Iterable<?>)typed2.getOrCreate(opticFinder1));
            dynamic.get("Sections").asList((Function<Dynamic<?>, Object>)Function.identity()).iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final Dynamic<?> dynamic2 = iterator.next();
                final int _int3 = dynamic2.get("Y").asInt(0);
                Streams.mapWithIndex(dynamic2.get("Blocks").asIntStream(), (i1, l) -> {
                    if (416 == (i1 & 0xFF) << 4) {
                        final int i2 = (int)l;
                        final int i3 = i2 & 0xF;
                        final int i4 = i2 >> 8 & 0xF;
                        final int i5 = i2 >> 4 & 0xF;
                        final Map<Dynamic<?>, Dynamic<?>> map = (Map<Dynamic<?>, Dynamic<?>>)Maps.newHashMap();
                        map.put(dynamic2.createString("id"), dynamic2.createString("minecraft:bed"));
                        map.put(dynamic2.createString("x"), dynamic2.createInt(i3 + (_int << 4)));
                        map.put(dynamic2.createString("y"), dynamic2.createInt(i4 + (_int3 << 4)));
                        map.put(dynamic2.createString("z"), dynamic2.createInt(i5 + (_int2 << 4)));
                        map.put(dynamic2.createString("color"), dynamic2.createShort((short)14));
                        return map;
                    }
                    return null;
                }).forEachOrdered(map -> {
                    if (map != null) {
                        list.add(element.read(dynamic1.createMap(map)).result().orElseThrow(() -> new IllegalStateException("Could not parse newly created bed block entity.")).getFirst());
                    }
                    return;
                });
            }
            return list.isEmpty() ? typed : typed.set(opticFinder, typed2.set(opticFinder1, (Object)list));
        }));
    }
}
