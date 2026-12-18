/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.util.Unit;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import net.minecraft.util.datafix.fixes.AbstractUUIDFix;
import net.minecraft.util.datafix.fixes.References;
import org.slf4j.Logger;

public class LevelUUIDFix
extends AbstractUUIDFix {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static transient /* synthetic */ String WQyYWAebBT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public LevelUUIDFix(Schema outputSchema) {
        super(outputSchema, References.LEVEL);
    }

    @Override
    protected TypeRewriteRule makeRule() {
        Type<?> type = this.getInputSchema().getType(this.typeReference);
        OpticFinder<?> opticFinder = type.findField("CustomBossEvents");
        OpticFinder<Pair<Either<?, Unit>, Dynamic<?>>> opticFinder1 = DSL.typeFinder(DSL.and(DSL.optional(DSL.field("Name", this.getInputSchema().getTypeRaw(References.TEXT_COMPONENT))), DSL.remainderType()));
        return this.fixTypeEverywhereTyped("LevelUUIDFix", type, typed -> typed.update(DSL.remainderFinder(), dynamic -> {
            dynamic = this.updateDragonFight((Dynamic<?>)dynamic);
            return this.updateWanderingTrader((Dynamic<?>)dynamic);
        }).updateTyped(opticFinder, typed1 -> typed1.updateTyped(opticFinder1, typed2 -> typed2.update(DSL.remainderFinder(), this::updateCustomBossEvent))));
    }

    private Dynamic<?> updateWanderingTrader(Dynamic<?> data) {
        return LevelUUIDFix.replaceUUIDString(data, "WanderingTraderId", "WanderingTraderId").orElse(data);
    }

    private Dynamic<?> updateDragonFight(Dynamic<?> data) {
        return data.update("DimensionData", dynamic -> dynamic.updateMapValues(pair -> pair.mapSecond(dynamic1 -> dynamic1.update("DragonFight", dynamic2 -> LevelUUIDFix.replaceUUIDLeastMost(dynamic2, "DragonUUID", "Dragon").orElse((Dynamic<?>)dynamic2)))));
    }

    private Dynamic<?> updateCustomBossEvent(Dynamic<?> data) {
        return data.update("Players", dynamic -> data.createList(dynamic.asStream().map(dynamic1 -> LevelUUIDFix.createUUIDFromML(dynamic1).orElseGet(() -> {
            LOGGER.warn("CustomBossEvents contains invalid UUIDs.");
            return dynamic1;
        }))));
    }
}

