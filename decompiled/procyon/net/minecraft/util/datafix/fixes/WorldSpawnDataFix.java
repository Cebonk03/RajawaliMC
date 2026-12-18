// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.OpticFinder;
import java.util.stream.IntStream;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class WorldSpawnDataFix extends DataFix
{
    public WorldSpawnDataFix(final Schema outputSchema) {
        super(outputSchema, false);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped("WorldSpawnDataFix", this.getInputSchema().getType(References.LEVEL), typed -> typed.update((OpticFinder)DSL.remainderFinder(), dynamic -> {
            final int _int = dynamic.get("SpawnX").asInt(0);
            final int _int2 = dynamic.get("SpawnY").asInt(0);
            final int _int3 = dynamic.get("SpawnZ").asInt(0);
            final float _float = dynamic.get("SpawnAngle").asFloat(0.0f);
            final Dynamic dynamic2 = dynamic.emptyMap().set("dimension", dynamic.createString("minecraft:overworld")).set("pos", dynamic.createIntList(IntStream.of(_int, _int2, _int3))).set("yaw", dynamic.createFloat(_float)).set("pitch", dynamic.createFloat(0.0f));
            dynamic = dynamic.remove("SpawnX").remove("SpawnY").remove("SpawnZ").remove("SpawnAngle");
            return dynamic.set("spawn", dynamic2);
        }));
    }
}
