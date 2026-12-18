// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import java.util.ArrayList;
import com.mojang.datafixers.kinds.App;
import java.util.Iterator;
import java.util.Optional;
import java.util.Objects;
import java.util.stream.Stream;
import com.google.common.collect.Lists;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.util.Pair;
import java.util.function.Function;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.util.Unit;
import java.util.List;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class EntityEquipmentToArmorAndHandFix extends DataFix
{
    public EntityEquipmentToArmorAndHandFix(final Schema outputSchema) {
        super(outputSchema, true);
    }
    
    public TypeRewriteRule makeRule() {
        return this.cap(this.getInputSchema().getTypeRaw(References.ITEM_STACK), this.getOutputSchema().getTypeRaw(References.ITEM_STACK));
    }
    
    private <ItemStackOld, ItemStackNew> TypeRewriteRule cap(final Type<ItemStackOld> oldItemStackType, final Type<ItemStackNew> newItemStackType) {
        final Type<Pair<String, Either<List<ItemStackOld>, Unit>>> type = DSL.named(References.ENTITY_EQUIPMENT.typeName(), (Type<Either<List<ItemStackOld>, Unit>>)DSL.optional(DSL.field("Equipment", DSL.list(oldItemStackType))));
        final Type<Pair<String, Pair<Either<List<ItemStackNew>, Unit>, Pair<Either<List<ItemStackNew>, Unit>, Pair<Either<ItemStackNew, Unit>, Either<ItemStackNew, Unit>>>>>> type2 = DSL.named(References.ENTITY_EQUIPMENT.typeName(), DSL.and((Type<Either<List<ItemStackNew>, Unit>>)DSL.optional(DSL.field("ArmorItems", DSL.list(newItemStackType))), (Type<Either<List<ItemStackNew>, Unit>>)DSL.optional(DSL.field("HandItems", DSL.list(newItemStackType))), DSL.optional(DSL.field("body_armor_item", newItemStackType)), DSL.optional(DSL.field("saddle", newItemStackType))));
        if (!type.equals(this.getInputSchema().getType(References.ENTITY_EQUIPMENT))) {
            throw new IllegalStateException("Input entity_equipment type does not match expected");
        }
        if (!type2.equals(this.getOutputSchema().getType(References.ENTITY_EQUIPMENT))) {
            throw new IllegalStateException("Output entity_equipment type does not match expected");
        }
        return TypeRewriteRule.seq(this.fixTypeEverywhereTyped("EntityEquipmentToArmorAndHandFix - drop chances", this.getInputSchema().getType(References.ENTITY), typed -> typed.update((OpticFinder)DSL.remainderFinder(), (Function)EntityEquipmentToArmorAndHandFix::fixDropChances)), this.fixTypeEverywhere("EntityEquipmentToArmorAndHandFix - equipment", type, type2, dynamicOps -> {
            final Object first = newItemStackType.read(new Dynamic<Object>(dynamicOps).emptyMap()).result().orElseThrow(() -> new IllegalStateException("Could not parse newly created empty itemstack.")).getFirst();
            final Either<Object, Unit> either = Either.right(DSL.unit());
            return pair -> pair.mapSecond(either1 -> {
                final List<Object> list = either1.map(Function.identity(), unit -> List.of());
                Either<List<Object>, Unit> either2 = Either.right(DSL.unit());
                Either<List<Object>, Unit> either3 = Either.right(DSL.unit());
                if (!list.isEmpty()) {
                    either2 = (Either<List<Object>, Unit>)Either.left(Lists.newArrayList(list.getFirst(), first));
                }
                if (list.size() > 1) {
                    final List<Object> list2 = Lists.newArrayList(first, first, first, first);
                    for (int i = 1; i < Math.min(list.size(), 5); ++i) {
                        list2.set(i - 1, list.get(i));
                    }
                    either3 = Either.left(list2);
                }
                return Pair.of(either3, Pair.of(either2, Pair.of(either, either)));
            });
        }));
    }
    
    private static Dynamic<?> fixDropChances(Dynamic<?> data) {
        final Optional<? extends Stream<? extends Dynamic<?>>> optional = data.get("DropChances").asStreamOpt().result();
        data = data.remove("DropChances");
        if (optional.isPresent()) {
            Dynamic<?> dynamic = null;
            final Iterator<Float> iterator = Stream.concat(((Stream)optional.get()).map(dynamic -> dynamic.asFloat(0.0f)), Stream.generate(() -> 0.0f)).iterator();
            final float f = iterator.next();
            if (data.get("HandDropChances").result().isEmpty()) {
                dynamic = data;
                final String key = "HandDropChances";
                final Dynamic<?> dynamic2 = data;
                final Stream<Float> of = Stream.of(new Float[] { f, 0.0f });
                final Dynamic<?> obj = data;
                Objects.requireNonNull(obj);
                data = dynamic.set(key, dynamic2.createList((Stream<? extends Dynamic<?>>)of.map((Function<? super Float, ?>)obj::createFloat)));
            }
            if (data.get("ArmorDropChances").result().isEmpty()) {
                final Dynamic<?> dynamic3 = data;
                final String key2 = "ArmorDropChances";
                final Dynamic<?> dynamic4 = data;
                final Stream<Float> of2 = Stream.of(new Float[] { iterator.next(), iterator.next(), iterator.next(), iterator.next() });
                final Dynamic<?> obj2 = data;
                Objects.requireNonNull(obj2);
                data = dynamic3.set(key2, dynamic4.createList((Stream<? extends Dynamic<?>>)of2.map((Function<? super Float, ?>)obj2::createFloat)));
            }
        }
        return data;
    }
}
