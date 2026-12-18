/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.fixes;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.FieldFinder;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.CompoundList;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.util.Unit;
import com.mojang.serialization.Dynamic;
import java.util.List;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.util.datafix.fixes.WorldGenSettingsFix;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

public class MissingDimensionFix
extends DataFix {
    private static transient /* synthetic */ String MGHQVoYvYE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public MissingDimensionFix(Schema outputSchema, boolean changesType) {
        super(outputSchema, changesType);
    }

    protected static <A> Type<Pair<A, Dynamic<?>>> fields(String name, Type<A> element) {
        return DSL.and(DSL.field(name, element), DSL.remainderType());
    }

    protected static <A> Type<Pair<Either<A, Unit>, Dynamic<?>>> optionalFields(String name, Type<A> element) {
        return DSL.and(DSL.optional(DSL.field(name, element)), DSL.remainderType());
    }

    protected static <A1, A2> Type<Pair<Either<A1, Unit>, Pair<Either<A2, Unit>, Dynamic<?>>>> optionalFields(String name1, Type<A1> element1, String name2, Type<A2> element2) {
        return DSL.and(DSL.optional(DSL.field(name1, element1)), DSL.optional(DSL.field(name2, element2)), DSL.remainderType());
    }

    @Override
    protected TypeRewriteRule makeRule() {
        Schema inputSchema = this.getInputSchema();
        Type<Pair<String, Pair<Either<Pair<String, Dynamic<?>>, Unit>, Pair<Either<Either<String, Pair<Either<?, Unit>, Pair<Either<?, Unit>, Dynamic<?>>>>, Unit>, Dynamic<?>>>>> type = DSL.taggedChoiceType("type", DSL.string(), ImmutableMap.of("minecraft:debug", DSL.remainderType(), "minecraft:flat", MissingDimensionFix.flatType(inputSchema), "minecraft:noise", MissingDimensionFix.optionalFields("biome_source", DSL.taggedChoiceType("type", DSL.string(), ImmutableMap.of("minecraft:fixed", MissingDimensionFix.fields("biome", inputSchema.getType(References.BIOME)), "minecraft:multi_noise", DSL.list(MissingDimensionFix.fields("biome", inputSchema.getType(References.BIOME))), "minecraft:checkerboard", MissingDimensionFix.fields("biomes", DSL.list(inputSchema.getType(References.BIOME))), "minecraft:vanilla_layered", DSL.remainderType(), "minecraft:the_end", DSL.remainderType())), "settings", DSL.or(DSL.string(), MissingDimensionFix.optionalFields("default_block", inputSchema.getType(References.BLOCK_NAME), "default_fluid", inputSchema.getType(References.BLOCK_NAME))))));
        CompoundList.CompoundListType<String, Pair<Pair<String, Pair<Either<Pair<String, Dynamic<?>>, Unit>, Pair<Either<Either<String, Pair<Either<?, Unit>, Pair<Either<?, Unit>, Dynamic<?>>>>, Unit>, Dynamic<?>>>>, Dynamic<?>>> compoundListType = DSL.compoundList(NamespacedSchema.namespacedString(), MissingDimensionFix.fields("generator", type));
        Type type1 = DSL.and(compoundListType, DSL.remainderType());
        Type<?> type2 = inputSchema.getType(References.WORLD_GEN_SETTINGS);
        FieldFinder fieldFinder = new FieldFinder("dimensions", type1);
        if (!type2.findFieldType("dimensions").equals(type1)) {
            throw new IllegalStateException();
        }
        OpticFinder opticFinder = compoundListType.finder();
        return this.fixTypeEverywhereTyped("MissingDimensionFix", type2, typed -> typed.updateTyped(fieldFinder, typed1 -> typed1.updateTyped(opticFinder, typed2 -> {
            if (!(typed2.getValue() instanceof List)) {
                throw new IllegalStateException("List exptected");
            }
            if (((List)typed2.getValue()).isEmpty()) {
                Dynamic<?> dynamic = typed.get(DSL.remainderFinder());
                Dynamic<?> dynamic1 = this.recreateSettings(dynamic);
                return DataFixUtils.orElse(compoundListType.readTyped(dynamic1).result().map(Pair::getFirst), typed2);
            }
            return typed2;
        })));
    }

    protected static Type<? extends Pair<? extends Either<? extends Pair<? extends Either<?, Unit>, ? extends Pair<? extends Either<? extends List<? extends Pair<? extends Either<?, Unit>, Dynamic<?>>>, Unit>, Dynamic<?>>>, Unit>, Dynamic<?>>> flatType(Schema schema) {
        return MissingDimensionFix.optionalFields("settings", MissingDimensionFix.optionalFields("biome", schema.getType(References.BIOME), "layers", DSL.list(MissingDimensionFix.optionalFields("block", schema.getType(References.BLOCK_NAME)))));
    }

    private <T> Dynamic<T> recreateSettings(Dynamic<T> dynamic) {
        long _long = dynamic.get("seed").asLong(0L);
        return new Dynamic(dynamic.getOps(), WorldGenSettingsFix.vanillaLevels(dynamic, _long, WorldGenSettingsFix.defaultOverworld(dynamic, _long), false));
    }
}

