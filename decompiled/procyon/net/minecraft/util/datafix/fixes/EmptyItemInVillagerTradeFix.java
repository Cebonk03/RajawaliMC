// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.types.Type;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class EmptyItemInVillagerTradeFix extends DataFix
{
    public EmptyItemInVillagerTradeFix(final Schema outputSchema) {
        super(outputSchema, false);
    }
    
    public TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.VILLAGER_TRADE);
        return this.writeFixAndRead("EmptyItemInVillagerTradeFix", type, type, dynamic -> {
            final Dynamic<?> dynamic2 = dynamic.get("buyB").orElseEmptyMap();
            final String string = NamespacedSchema.ensureNamespaced(dynamic2.get("id").asString("minecraft:air"));
            final int _int = dynamic2.get("count").asInt(0);
            return (!string.equals("minecraft:air") && _int != 0) ? dynamic : dynamic.remove("buyB");
        });
    }
}
