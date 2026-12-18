// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.logging.LogUtils;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.OpticFinder;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import org.slf4j.Logger;

public class SavedDataUUIDFix extends AbstractUUIDFix
{
    private static final Logger LOGGER;
    
    public SavedDataUUIDFix(final Schema outputSchema) {
        super(outputSchema, References.SAVED_DATA_RAIDS);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped("SavedDataUUIDFix", this.getInputSchema().getType(super.typeReference), typed -> typed.update((OpticFinder)DSL.remainderFinder(), dynamic -> dynamic.update("data", dynamic1 -> dynamic1.update("Raids", dynamic2 -> dynamic2.createList(dynamic2.asStream().map(dynamic3 -> dynamic3.update("HeroesOfTheVillage", dynamic4 -> dynamic4.createList(dynamic4.asStream().map(dynamic5 -> AbstractUUIDFix.createUUIDFromLongs(dynamic5, "UUIDMost", "UUIDLeast").orElseGet(() -> {
            SavedDataUUIDFix.LOGGER.warn("HeroesOfTheVillage contained invalid UUIDs.");
            return dynamic5;
        }))))))))));
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
