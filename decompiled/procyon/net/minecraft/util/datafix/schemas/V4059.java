// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.schemas;

import java.util.Map;
import com.mojang.datafixers.DSL;
import net.minecraft.util.datafix.fixes.References;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.function.Supplier;
import java.util.SequencedMap;
import com.mojang.datafixers.schemas.Schema;

public class V4059 extends NamespacedSchema
{
    public V4059(final int versionKey, final Schema parent) {
        super(versionKey, parent);
    }
    
    public static SequencedMap<String, Supplier<TypeTemplate>> components(final Schema schema) {
        final SequencedMap<String, Supplier<TypeTemplate>> map = V3818_3.components(schema);
        map.remove("minecraft:food");
        map.put("minecraft:use_remainder", () -> References.ITEM_STACK.in(schema));
        map.put("minecraft:equippable", () -> DSL.optionalFields("allowed_entities", DSL.or(References.ENTITY_NAME.in(schema), DSL.list(References.ENTITY_NAME.in(schema)))));
        return map;
    }
    
    @Override
    public void registerTypes(final Schema schema, final Map<String, Supplier<TypeTemplate>> entityTypes, final Map<String, Supplier<TypeTemplate>> blockEntityTypes) {
        super.registerTypes(schema, entityTypes, blockEntityTypes);
        schema.registerType(true, References.DATA_COMPONENTS, () -> DSL.optionalFieldsLazy(components(schema)));
    }
}
