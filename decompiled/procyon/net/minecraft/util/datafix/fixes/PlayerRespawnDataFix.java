// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class PlayerRespawnDataFix extends DataFix
{
    public PlayerRespawnDataFix(final Schema outputSchema) {
        super(outputSchema, false);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped("PlayerRespawnDataFix", this.getInputSchema().getType(References.PLAYER), typed -> typed.update((OpticFinder)DSL.remainderFinder(), dynamic -> dynamic.update("respawn", dynamic1 -> dynamic1.set("dimension", dynamic1.createString(dynamic1.get("dimension").asString("minecraft:overworld"))).set("yaw", dynamic1.createFloat(dynamic1.get("angle").asFloat(0.0f))).set("pitch", dynamic1.createFloat(0.0f)).remove("angle"))));
    }
}
