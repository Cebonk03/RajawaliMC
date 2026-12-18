// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.schemas;

import java.util.Optional;
import com.mojang.datafixers.DataFixUtils;
import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import net.minecraft.resources.Identifier;
import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.DSL;
import net.minecraft.util.datafix.fixes.References;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.function.Supplier;
import java.util.Map;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.Hook;

public class V1451_6 extends NamespacedSchema
{
    public static final String SPECIAL_OBJECTIVE_MARKER = "_special";
    protected static final Hook.HookFunction UNPACK_OBJECTIVE_ID;
    protected static final Hook.HookFunction REPACK_OBJECTIVE_ID;
    
    public V1451_6(final int versionKey, final Schema parent) {
        super(versionKey, parent);
    }
    
    @Override
    public void registerTypes(final Schema schema, final Map<String, Supplier<TypeTemplate>> entityTypes, final Map<String, Supplier<TypeTemplate>> blockEntityTypes) {
        super.registerTypes(schema, entityTypes, blockEntityTypes);
        final Supplier<TypeTemplate> supplier = () -> DSL.compoundList(References.ITEM_NAME.in(schema), DSL.constType(DSL.intType()));
        schema.registerType(false, References.STATS, () -> DSL.optionalFields("stats", DSL.optionalFields(Pair.of("minecraft:mined", DSL.compoundList(References.BLOCK_NAME.in(schema), DSL.constType(DSL.intType()))), Pair.of("minecraft:crafted", (Object)supplier.get()), Pair.of("minecraft:used", (Object)supplier.get()), Pair.of("minecraft:broken", (Object)supplier.get()), Pair.of("minecraft:picked_up", (Object)supplier.get()), Pair.of("minecraft:dropped", (Object)supplier.get()), Pair.of("minecraft:killed", DSL.compoundList(References.ENTITY_NAME.in(schema), DSL.constType(DSL.intType()))), Pair.of("minecraft:killed_by", DSL.compoundList(References.ENTITY_NAME.in(schema), DSL.constType(DSL.intType()))), Pair.of("minecraft:custom", DSL.compoundList(DSL.constType(NamespacedSchema.namespacedString()), DSL.constType(DSL.intType()))))));
        final Map<String, Supplier<TypeTemplate>> map = createCriterionTypes(schema);
        schema.registerType(false, References.OBJECTIVE, () -> DSL.hook(DSL.optionalFields("CriteriaType", DSL.taggedChoiceLazy("type", DSL.string(), map), "DisplayName", References.TEXT_COMPONENT.in(schema)), V1451_6.UNPACK_OBJECTIVE_ID, V1451_6.REPACK_OBJECTIVE_ID));
    }
    
    protected static Map<String, Supplier<TypeTemplate>> createCriterionTypes(final Schema schema) {
        final Supplier<TypeTemplate> supplier = () -> DSL.optionalFields("id", References.ITEM_NAME.in(schema));
        final Supplier<TypeTemplate> supplier2 = () -> DSL.optionalFields("id", References.BLOCK_NAME.in(schema));
        final Supplier<TypeTemplate> supplier3 = () -> DSL.optionalFields("id", References.ENTITY_NAME.in(schema));
        final Map<String, Supplier<TypeTemplate>> map = (Map<String, Supplier<TypeTemplate>>)Maps.newHashMap();
        map.put("minecraft:mined", supplier2);
        map.put("minecraft:crafted", supplier);
        map.put("minecraft:used", supplier);
        map.put("minecraft:broken", supplier);
        map.put("minecraft:picked_up", supplier);
        map.put("minecraft:dropped", supplier);
        map.put("minecraft:killed", supplier3);
        map.put("minecraft:killed_by", supplier3);
        map.put("minecraft:custom", () -> DSL.optionalFields("id", DSL.constType(NamespacedSchema.namespacedString())));
        map.put("_special", () -> DSL.optionalFields("id", DSL.constType(DSL.string())));
        return map;
    }
    
    public static String packNamespacedWithDot(final String namespace) {
        final Identifier identifier = Identifier.tryParse(namespace);
        return (identifier != null) ? (identifier.getNamespace() + "." + identifier.getPath()) : namespace;
    }
    
    static {
        UNPACK_OBJECTIVE_ID = new Hook.HookFunction() {
            @Override
            public <T> T apply(final DynamicOps<T> ops, final T value) {
                final Dynamic<T> dynamic = new Dynamic<T>(ops, value);
                return DataFixUtils.orElse(dynamic.get("CriteriaName").asString().result().map(string -> {
                    final int index = string.indexOf(58);
                    if (index < 0) {
                        return Pair.of("_special", string);
                    }
                    else {
                        try {
                            final Identifier identifier = Identifier.bySeparator(string.substring(0, index), '.');
                            final Identifier identifier2 = Identifier.bySeparator(string.substring(index + 1), '.');
                            return Pair.of(identifier.toString(), identifier2.toString());
                        }
                        catch (final Exception var4) {
                            return Pair.of("_special", string);
                        }
                    }
                }).map(pair -> dynamic.set("CriteriaType", dynamic.createMap(ImmutableMap.of(dynamic.createString("type"), dynamic.createString(pair.getFirst()), dynamic.createString("id"), dynamic.createString(pair.getSecond()))))), dynamic).getValue();
            }
        };
        REPACK_OBJECTIVE_ID = new Hook.HookFunction() {
            @Override
            public <T> T apply(final DynamicOps<T> ops, final T value) {
                final Dynamic<T> dynamic = new Dynamic<T>(ops, value);
                final Optional<Dynamic<T>> optional = dynamic.get("CriteriaType").get().result().flatMap(dynamic1 -> {
                    final Optional<String> optional2 = dynamic1.get("type").asString().result();
                    final Optional<String> optional3 = dynamic1.get("id").asString().result();
                    if (optional2.isPresent() && optional3.isPresent()) {
                        final String string = optional2.get();
                        return string.equals("_special") ? Optional.of(dynamic.createString(optional3.get())) : Optional.of(dynamic1.createString(V1451_6.packNamespacedWithDot(string) + ":" + V1451_6.packNamespacedWithDot(optional3.get())));
                    }
                    else {
                        return Optional.empty();
                    }
                });
                return DataFixUtils.orElse(optional.map(dynamic1 -> dynamic.set("CriteriaName", dynamic1).remove("CriteriaType")), dynamic).getValue();
            }
        };
    }
}
