// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import java.util.Optional;
import java.util.Iterator;
import com.mojang.datafixers.OpticFinder;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.List;
import com.mojang.datafixers.DataFix;

public class LevelLegacyWorldGenSettingsFix extends DataFix
{
    private static final String WORLD_GEN_SETTINGS = "WorldGenSettings";
    private static final List<String> OLD_SETTINGS_KEYS;
    
    public LevelLegacyWorldGenSettingsFix(final Schema outputSchema) {
        super(outputSchema, false);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped("LevelLegacyWorldGenSettingsFix", this.getInputSchema().getType(References.LEVEL), typed -> typed.update((OpticFinder)DSL.remainderFinder(), dynamic -> {
            Dynamic<?> dynamic2 = dynamic.get("WorldGenSettings").orElseEmptyMap();
            LevelLegacyWorldGenSettingsFix.OLD_SETTINGS_KEYS.iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final String string = iterator.next();
                final Optional optional = dynamic.get(string).result();
                if (optional.isPresent()) {
                    dynamic = dynamic.remove(string);
                    dynamic2 = dynamic2.set(string, (Dynamic<?>)optional.get());
                }
            }
            return dynamic.set("WorldGenSettings", dynamic2);
        }));
    }
    
    static {
        OLD_SETTINGS_KEYS = List.of("RandomSeed", "generatorName", "generatorOptions", "generatorVersion", "legacy_custom_options", "MapFeatures", "BonusChest");
    }
}
