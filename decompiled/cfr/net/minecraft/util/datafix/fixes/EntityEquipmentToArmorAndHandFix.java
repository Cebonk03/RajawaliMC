/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Lists;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.util.Unit;
import com.mojang.serialization.Dynamic;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.util.datafix.fixes.References;

public class EntityEquipmentToArmorAndHandFix
extends DataFix {
    private static transient /* synthetic */ String tbulBSIdfB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public EntityEquipmentToArmorAndHandFix(Schema outputSchema) {
        super(outputSchema, true);
    }

    @Override
    public TypeRewriteRule makeRule() {
        return this.cap(this.getInputSchema().getTypeRaw(References.ITEM_STACK), this.getOutputSchema().getTypeRaw(References.ITEM_STACK));
    }

    private <ItemStackOld, ItemStackNew> TypeRewriteRule cap(Type<ItemStackOld> oldItemStackType, Type<ItemStackNew> newItemStackType) {
        Type<Pair<String, Either<ItemStackOld, Unit>>> type = DSL.named(References.ENTITY_EQUIPMENT.typeName(), DSL.optional(DSL.field("Equipment", DSL.list(oldItemStackType))));
        Type<Pair<String, Pair<Either<ItemStackNew, Unit>, Pair<Either<ItemStackNew, Unit>, Pair<Either<ItemStackNew, Unit>, Either<ItemStackNew, Unit>>>>>> type1 = DSL.named(References.ENTITY_EQUIPMENT.typeName(), DSL.and(DSL.optional(DSL.field("ArmorItems", DSL.list(newItemStackType))), DSL.optional(DSL.field("HandItems", DSL.list(newItemStackType))), DSL.optional(DSL.field("body_armor_item", newItemStackType)), DSL.optional(DSL.field("saddle", newItemStackType))));
        if (!type.equals(this.getInputSchema().getType(References.ENTITY_EQUIPMENT))) {
            throw new IllegalStateException("Input entity_equipment type does not match expected");
        }
        if (!type1.equals(this.getOutputSchema().getType(References.ENTITY_EQUIPMENT))) {
            throw new IllegalStateException("Output entity_equipment type does not match expected");
        }
        return TypeRewriteRule.seq(this.fixTypeEverywhereTyped("EntityEquipmentToArmorAndHandFix - drop chances", this.getInputSchema().getType(References.ENTITY), typed -> typed.update(DSL.remainderFinder(), EntityEquipmentToArmorAndHandFix::fixDropChances)), this.fixTypeEverywhere("EntityEquipmentToArmorAndHandFix - equipment", type, type1, dynamicOps -> {
            Object first = newItemStackType.read(new Dynamic(dynamicOps).emptyMap()).result().orElseThrow(() -> new IllegalStateException("Could not parse newly created empty itemstack.")).getFirst();
            Either either = Either.right(DSL.unit());
            return pair -> pair.mapSecond(either1 -> {
                List list = either1.map(Function.identity(), unit -> List.of());
                Either<Object, Unit> either2 = Either.right(DSL.unit());
                Either<Object, Unit> either3 = Either.right(DSL.unit());
                if (!list.isEmpty()) {
                    either2 = Either.left(Lists.newArrayList(list.getFirst(), first));
                }
                if (list.size() > 1) {
                    ArrayList<Object> list1 = Lists.newArrayList(first, first, first, first);
                    for (int i = 1; i < Math.min(list.size(), 5); ++i) {
                        list1.set(i - 1, list.get(i));
                    }
                    either3 = Either.left(list1);
                }
                return Pair.of(either3, Pair.of(either2, Pair.of(either, either)));
            });
        }));
    }

    private static Dynamic<?> fixDropChances(Dynamic<?> data) {
        Optional<Stream<Dynamic<?>>> optional = data.get("DropChances").asStreamOpt().result();
        data = data.remove("DropChances");
        if (optional.isPresent()) {
            Iterator iterator = Stream.concat(optional.get().map(dynamic -> Float.valueOf(dynamic.asFloat(0.0f))), Stream.generate(() -> Float.valueOf(0.0f))).iterator();
            float f = ((Float)iterator.next()).floatValue();
            if (data.get("HandDropChances").result().isEmpty()) {
                data = data.set("HandDropChances", data.createList(Stream.of(Float.valueOf(f), Float.valueOf(0.0f)).map(data::createFloat)));
            }
            if (data.get("ArmorDropChances").result().isEmpty()) {
                data = data.set("ArmorDropChances", data.createList(Stream.of((Float)iterator.next(), (Float)iterator.next(), (Float)iterator.next(), (Float)iterator.next()).map(data::createFloat)));
            }
        }
        return data;
    }
}

