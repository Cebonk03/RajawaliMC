// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DataFixUtils;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.Typed;
import net.minecraft.util.Util;
import java.util.function.Function;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class StructureSettingsFlattenFix extends DataFix
{
    public StructureSettingsFlattenFix(final Schema outputSchema) {
        super(outputSchema, false);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.WORLD_GEN_SETTINGS);
        final OpticFinder<?> opticFinder = type.findField("dimensions");
        return this.fixTypeEverywhereTyped("StructureSettingsFlatten", type, typed -> typed.updateTyped(opticFinder, typed1 -> Util.writeAndReadTypedOrThrow((com.mojang.datafixers.Typed<Object>)typed1, opticFinder.type(), dynamic -> dynamic.updateMapValues(StructureSettingsFlattenFix::fixDimension))));
    }
    
    private static Pair<Dynamic<?>, Dynamic<?>> fixDimension(final Pair<Dynamic<?>, Dynamic<?>> dimensions) {
        final Dynamic<?> dynamic = dimensions.getSecond();
        return (Pair<Dynamic<?>, Dynamic<?>>)Pair.of(dimensions.getFirst(), dynamic.update("generator", dynamic1 -> dynamic1.update("settings", dynamic2 -> dynamic2.update("structures", StructureSettingsFlattenFix::fixStructures))));
    }
    
    private static Dynamic<?> fixStructures(final Dynamic<?> dynamic) {
        final Dynamic<?> dynamic2 = dynamic.get("structures").orElseEmptyMap().updateMapValues(pair -> pair.mapSecond(dynamic2 -> dynamic2.set("type", dynamic.createString("minecraft:random_spread"))));
        return DataFixUtils.orElse(dynamic.get("stronghold").result().map(dynamic2 -> dynamic1.set("minecraft:stronghold", dynamic2.set("type", dynamic.createString("minecraft:concentric_rings")))), dynamic2);
    }
}
