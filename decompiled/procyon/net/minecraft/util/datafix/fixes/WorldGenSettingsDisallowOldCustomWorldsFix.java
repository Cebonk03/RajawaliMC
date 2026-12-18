// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.Map;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.types.Type;
import net.minecraft.nbt.NbtFormatException;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class WorldGenSettingsDisallowOldCustomWorldsFix extends DataFix
{
    public WorldGenSettingsDisallowOldCustomWorldsFix(final Schema outputSchema) {
        super(outputSchema, false);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.WORLD_GEN_SETTINGS);
        final OpticFinder<?> opticFinder = type.findField("dimensions");
        return this.fixTypeEverywhereTyped("WorldGenSettingsDisallowOldCustomWorldsFix_" + this.getOutputSchema().getVersionKey(), type, typed -> typed.updateTyped(opticFinder, typed1 -> {
            typed1.write().map(dynamic -> dynamic.getMapValues().map(map -> {
                map.forEach((dynamic1, dynamic2) -> {
                    if (dynamic2.get("type").asString().result().isEmpty()) {
                        throw new NbtFormatException("Unable load old custom worlds.");
                    }
                    else {
                        return;
                    }
                });
                return map;
            }));
            return typed1;
        }));
    }
}
