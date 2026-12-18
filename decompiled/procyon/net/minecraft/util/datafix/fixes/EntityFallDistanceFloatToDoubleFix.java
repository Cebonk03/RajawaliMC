// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;

public class EntityFallDistanceFloatToDoubleFix extends DataFix
{
    private final DSL.TypeReference type;
    
    public EntityFallDistanceFloatToDoubleFix(final Schema outputSchema, final DSL.TypeReference type) {
        super(outputSchema, false);
        this.type = type;
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped("EntityFallDistanceFloatToDoubleFixFor" + this.type.typeName(), this.getOutputSchema().getType(this.type), EntityFallDistanceFloatToDoubleFix::fixEntity);
    }
    
    private static Typed<?> fixEntity(final Typed<?> data) {
        return (Typed<?>)data.update((OpticFinder)DSL.remainderFinder(), dynamic -> dynamic.renameAndFixField("FallDistance", "fall_distance", dynamic1 -> dynamic1.createDouble(dynamic1.asFloat(0.0f))));
    }
}
