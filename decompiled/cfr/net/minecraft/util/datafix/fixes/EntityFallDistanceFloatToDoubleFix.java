/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;

public class EntityFallDistanceFloatToDoubleFix
extends DataFix {
    private final DSL.TypeReference type;
    private static transient /* synthetic */ String YWwMasXZEd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public EntityFallDistanceFloatToDoubleFix(Schema outputSchema, DSL.TypeReference type) {
        super(outputSchema, false);
        this.type = type;
    }

    @Override
    protected TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped("EntityFallDistanceFloatToDoubleFixFor" + this.type.typeName(), this.getOutputSchema().getType(this.type), EntityFallDistanceFloatToDoubleFix::fixEntity);
    }

    private static Typed<?> fixEntity(Typed<?> data) {
        return data.update(DSL.remainderFinder(), dynamic -> dynamic.renameAndFixField("FallDistance", "fall_distance", dynamic1 -> dynamic1.createDouble(dynamic1.asFloat(0.0f))));
    }
}

