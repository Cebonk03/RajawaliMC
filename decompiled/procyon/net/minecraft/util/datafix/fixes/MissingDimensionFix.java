// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.types.templates.CompoundList;
import java.util.Optional;
import com.mojang.datafixers.DataFixUtils;
import java.util.function.Function;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.FieldFinder;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import java.util.Map;
import java.util.List;
import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.util.Unit;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.DSL;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class MissingDimensionFix extends DataFix
{
    public MissingDimensionFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }
    
    protected static <A> Type<Pair<A, Dynamic<?>>> fields(final String name, final Type<A> element) {
        return DSL.and(DSL.field(name, element), DSL.remainderType());
    }
    
    protected static <A> Type<Pair<Either<A, Unit>, Dynamic<?>>> optionalFields(final String name, final Type<A> element) {
        return DSL.and(DSL.optional(DSL.field(name, element)), DSL.remainderType());
    }
    
    protected static <A1, A2> Type<Pair<Either<A1, Unit>, Pair<Either<A2, Unit>, Dynamic<?>>>> optionalFields(final String name1, final Type<A1> element1, final String name2, final Type<A2> element2) {
        return DSL.and(DSL.optional(DSL.field(name1, element1)), DSL.optional(DSL.field(name2, element2)), DSL.remainderType());
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Schema inputSchema = this.getInputSchema();
        final Type<?> type = DSL.taggedChoiceType("type", DSL.string(), ImmutableMap.of("minecraft:debug", DSL.remainderType(), "minecraft:flat", (Type<Dynamic<?>>)flatType(inputSchema), "minecraft:noise", (Type<Dynamic<?>>)optionalFields("biome_source", DSL.taggedChoiceType("type", DSL.string(), ImmutableMap.of("minecraft:fixed", (Type<List<A>>)fields("biome", inputSchema.getType(References.BIOME)), "minecraft:multi_noise", (Type<List<A>>)DSL.list(fields("biome", inputSchema.getType(References.BIOME))), "minecraft:checkerboard", (Type<List<A>>)fields("biomes", DSL.list(inputSchema.getType(References.BIOME))), "minecraft:vanilla_layered", (Type<List<A>>)DSL.remainderType(), "minecraft:the_end", (Type<List<A>>)DSL.remainderType())), "settings", DSL.or(DSL.string(), optionalFields("default_block", inputSchema.getType(References.BLOCK_NAME), "default_fluid", inputSchema.getType(References.BLOCK_NAME))))));
        final CompoundList.CompoundListType<String, ?> compoundListType = DSL.compoundList(NamespacedSchema.namespacedString(), (Type<?>)fields("generator", type));
        final Type<?> type2 = DSL.and((Type<Object>)compoundListType, DSL.remainderType());
        final Type<?> type3 = inputSchema.getType(References.WORLD_GEN_SETTINGS);
        final FieldFinder<?> fieldFinder = new FieldFinder<Object>("dimensions", type2);
        if (!type3.findFieldType("dimensions").equals(type2)) {
            throw new IllegalStateException();
        }
        final OpticFinder<? extends List<? extends Pair<String, ?>>> opticFinder = compoundListType.finder();
        return this.fixTypeEverywhereTyped("MissingDimensionFix", type3, typed -> typed.updateTyped((OpticFinder)fieldFinder, typed1 -> typed1.updateTyped(opticFinder, typed2 -> {
            if (!(typed2.getValue() instanceof List)) {
                throw new IllegalStateException("List exptected");
            }
            else if (((List)typed2.getValue()).isEmpty()) {
                final Dynamic<?> dynamic = (Dynamic<?>)typed.get((OpticFinder)DSL.remainderFinder());
                final Dynamic<?> dynamic2 = this.recreateSettings(dynamic);
                return (Typed)DataFixUtils.orElse(compoundListType.readTyped(dynamic2).result().map(Pair::getFirst), typed2);
            }
            else {
                return typed2;
            }
        })));
    }
    
    protected static Type<? extends Pair<? extends Either<? extends Pair<? extends Either<?, Unit>, ? extends Pair<? extends Either<? extends List<? extends Pair<? extends Either<?, Unit>, Dynamic<?>>>, Unit>, Dynamic<?>>>, Unit>, Dynamic<?>>> flatType(final Schema schema) {
        return (Type<? extends Pair<? extends Either<? extends Pair<? extends Either<?, Unit>, ? extends Pair<? extends Either<? extends List<? extends Pair<? extends Either<?, Unit>, Dynamic<?>>>, Unit>, Dynamic<?>>>, Unit>, Dynamic<?>>>)optionalFields("settings", optionalFields("biome", schema.getType(References.BIOME), "layers", (Type<Pair<Either<?, Unit>, Dynamic<?>>>)DSL.list(optionalFields("block", schema.getType(References.BLOCK_NAME)))));
    }
    
    private <T> Dynamic<T> recreateSettings(final Dynamic<T> dynamic) {
        final long _long = dynamic.get("seed").asLong(0L);
        return new Dynamic<T>(dynamic.getOps(), WorldGenSettingsFix.vanillaLevels(dynamic, _long, (Dynamic<T>)WorldGenSettingsFix.defaultOverworld((Dynamic<T>)dynamic, _long), false));
    }
}
