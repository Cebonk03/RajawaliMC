// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import com.mojang.serialization.OptionalDynamic;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class LegacyDragonFightFix extends DataFix
{
    public LegacyDragonFightFix(final Schema outputSchema) {
        super(outputSchema, false);
    }
    
    private static <T> Dynamic<T> fixDragonFight(final Dynamic<T> data) {
        return data.update("ExitPortalLocation", ExtraDataFixUtils::fixBlockPos);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped("LegacyDragonFightFix", this.getInputSchema().getType(References.LEVEL), typed -> typed.update((OpticFinder)DSL.remainderFinder(), dynamic -> {
            final OptionalDynamic<?> optionalDynamic = dynamic.get("DragonFight");
            if (optionalDynamic.result().isPresent()) {
                return dynamic;
            }
            else {
                final Dynamic<?> dynamic2 = dynamic.get("DimensionData").get("1").get("DragonFight").orElseEmptyMap();
                return dynamic.set("DragonFight", fixDragonFight(dynamic2));
            }
        }));
    }
}
