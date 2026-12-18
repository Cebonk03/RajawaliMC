// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.logging.LogUtils;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.function.Function;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import org.slf4j.Logger;

public class LevelUUIDFix extends AbstractUUIDFix
{
    private static final Logger LOGGER;
    
    public LevelUUIDFix(final Schema outputSchema) {
        super(outputSchema, References.LEVEL);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(super.typeReference);
        final OpticFinder<?> opticFinder = type.findField("CustomBossEvents");
        final OpticFinder<?> opticFinder2 = DSL.typeFinder((Type<?>)DSL.and(DSL.optional(DSL.field("Name", this.getInputSchema().getTypeRaw(References.TEXT_COMPONENT))), DSL.remainderType()));
        return this.fixTypeEverywhereTyped("LevelUUIDFix", type, typed -> typed.update((OpticFinder)DSL.remainderFinder(), dynamic -> {
            dynamic = this.updateDragonFight(dynamic);
            return this.updateWanderingTrader(dynamic);
        }).updateTyped(opticFinder, typed1 -> typed1.updateTyped(opticFinder1, typed2 -> typed2.update((OpticFinder)DSL.remainderFinder(), (Function)this::updateCustomBossEvent))));
    }
    
    private Dynamic<?> updateWanderingTrader(final Dynamic<?> data) {
        return AbstractUUIDFix.replaceUUIDString(data, "WanderingTraderId", "WanderingTraderId").orElse(data);
    }
    
    private Dynamic<?> updateDragonFight(final Dynamic<?> data) {
        return data.update("DimensionData", dynamic -> dynamic.updateMapValues(pair -> pair.mapSecond(dynamic1 -> dynamic1.update("DragonFight", dynamic2 -> AbstractUUIDFix.replaceUUIDLeastMost(dynamic2, "DragonUUID", "Dragon").orElse(dynamic2)))));
    }
    
    private Dynamic<?> updateCustomBossEvent(final Dynamic<?> data) {
        return data.update("Players", dynamic -> data.createList(dynamic.asStream().map(dynamic1 -> AbstractUUIDFix.createUUIDFromML(dynamic1).orElseGet(() -> {
            LevelUUIDFix.LOGGER.warn("CustomBossEvents contains invalid UUIDs.");
            return dynamic1;
        }))));
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
