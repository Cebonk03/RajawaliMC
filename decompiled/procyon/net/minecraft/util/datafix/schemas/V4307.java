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

public class V4307 extends NamespacedSchema
{
    public V4307(final int versionKey, final Schema parent) {
        super(versionKey, parent);
    }
    
    public static SequencedMap<String, Supplier<TypeTemplate>> components(final Schema schema) {
        final SequencedMap<String, Supplier<TypeTemplate>> map = V4059.components(schema);
        map.put("minecraft:can_place_on", () -> adventureModePredicate(schema));
        map.put("minecraft:can_break", () -> adventureModePredicate(schema));
        return map;
    }
    
    private static TypeTemplate adventureModePredicate(final Schema schema) {
        final TypeTemplate typeTemplate = DSL.optionalFields("blocks", DSL.or(References.BLOCK_NAME.in(schema), DSL.list(References.BLOCK_NAME.in(schema))));
        return DSL.or(typeTemplate, DSL.list(typeTemplate));
    }
    
    @Override
    public void registerTypes(final Schema schema, final Map<String, Supplier<TypeTemplate>> entityTypes, final Map<String, Supplier<TypeTemplate>> blockEntityTypes) {
        super.registerTypes(schema, entityTypes, blockEntityTypes);
        schema.registerType(true, References.DATA_COMPONENTS, () -> DSL.optionalFieldsLazy(components(schema)));
    }
}
