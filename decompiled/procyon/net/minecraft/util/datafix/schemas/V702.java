// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import net.minecraft.util.datafix.fixes.References;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.function.Supplier;
import java.util.Map;
import com.mojang.datafixers.schemas.Schema;

public class V702 extends Schema
{
    public V702(final int versionKey, final Schema parent) {
        super(versionKey, parent);
    }
    
    @Override
    public Map<String, Supplier<TypeTemplate>> registerEntities(final Schema schema) {
        final Map<String, Supplier<TypeTemplate>> map = super.registerEntities(schema);
        schema.register(map, "ZombieVillager", string -> DSL.optionalFields("Offers", DSL.optionalFields("Recipes", DSL.list(References.VILLAGER_TRADE.in(schema)))));
        schema.registerSimple(map, "Husk");
        return map;
    }
}
