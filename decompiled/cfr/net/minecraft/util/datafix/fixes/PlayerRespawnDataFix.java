/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import net.minecraft.util.datafix.fixes.References;

public class PlayerRespawnDataFix
extends DataFix {
    private static transient /* synthetic */ String dQIbKWbDyj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PlayerRespawnDataFix(Schema outputSchema) {
        super(outputSchema, false);
    }

    @Override
    protected TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped("PlayerRespawnDataFix", this.getInputSchema().getType(References.PLAYER), typed -> typed.update(DSL.remainderFinder(), dynamic -> dynamic.update("respawn", dynamic1 -> dynamic1.set("dimension", dynamic1.createString(dynamic1.get("dimension").asString("minecraft:overworld"))).set("yaw", dynamic1.createFloat(dynamic1.get("angle").asFloat(0.0f))).set("pitch", dynamic1.createFloat(0.0f)).remove("angle"))));
    }
}

