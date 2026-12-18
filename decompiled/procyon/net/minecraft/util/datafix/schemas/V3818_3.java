// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.schemas;

import java.util.Map;
import com.mojang.datafixers.DSL;
import net.minecraft.util.datafix.fixes.References;
import java.util.LinkedHashMap;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.function.Supplier;
import java.util.SequencedMap;
import com.mojang.datafixers.schemas.Schema;

public class V3818_3 extends NamespacedSchema
{
    public V3818_3(final int versionKey, final Schema parent) {
        super(versionKey, parent);
    }
    
    public static SequencedMap<String, Supplier<TypeTemplate>> components(final Schema schema) {
        final SequencedMap<String, Supplier<TypeTemplate>> map = new LinkedHashMap<String, Supplier<TypeTemplate>>();
        map.put("minecraft:bees", () -> DSL.list(DSL.optionalFields("entity_data", References.ENTITY_TREE.in(schema))));
        map.put("minecraft:block_entity_data", () -> References.BLOCK_ENTITY.in(schema));
        map.put("minecraft:bundle_contents", () -> DSL.list(References.ITEM_STACK.in(schema)));
        map.put("minecraft:can_break", () -> DSL.optionalFields("predicates", DSL.list(DSL.optionalFields("blocks", DSL.or(References.BLOCK_NAME.in(schema), DSL.list(References.BLOCK_NAME.in(schema)))))));
        map.put("minecraft:can_place_on", () -> DSL.optionalFields("predicates", DSL.list(DSL.optionalFields("blocks", DSL.or(References.BLOCK_NAME.in(schema), DSL.list(References.BLOCK_NAME.in(schema)))))));
        map.put("minecraft:charged_projectiles", () -> DSL.list(References.ITEM_STACK.in(schema)));
        map.put("minecraft:container", () -> DSL.list(DSL.optionalFields("item", References.ITEM_STACK.in(schema))));
        map.put("minecraft:entity_data", () -> References.ENTITY_TREE.in(schema));
        map.put("minecraft:pot_decorations", () -> DSL.list(References.ITEM_NAME.in(schema)));
        map.put("minecraft:food", () -> DSL.optionalFields("using_converts_to", References.ITEM_STACK.in(schema)));
        map.put("minecraft:custom_name", () -> References.TEXT_COMPONENT.in(schema));
        map.put("minecraft:item_name", () -> References.TEXT_COMPONENT.in(schema));
        map.put("minecraft:lore", () -> DSL.list(References.TEXT_COMPONENT.in(schema)));
        map.put("minecraft:written_book_content", () -> DSL.optionalFields("pages", DSL.list(DSL.or(DSL.optionalFields("raw", References.TEXT_COMPONENT.in(schema), "filtered", References.TEXT_COMPONENT.in(schema)), References.TEXT_COMPONENT.in(schema)))));
        return map;
    }
    
    @Override
    public void registerTypes(final Schema schema, final Map<String, Supplier<TypeTemplate>> entityTypes, final Map<String, Supplier<TypeTemplate>> blockEntityTypes) {
        super.registerTypes(schema, entityTypes, blockEntityTypes);
        schema.registerType(true, References.DATA_COMPONENTS, () -> DSL.optionalFieldsLazy(components(schema)));
    }
}
