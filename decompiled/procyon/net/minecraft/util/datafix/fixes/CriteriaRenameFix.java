// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import com.mojang.datafixers.util.Pair;
import java.util.Optional;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.serialization.Dynamic;
import java.util.function.Function;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.function.UnaryOperator;
import com.mojang.datafixers.DataFix;

public class CriteriaRenameFix extends DataFix
{
    private final String name;
    private final String advancementId;
    private final UnaryOperator<String> conversions;
    
    public CriteriaRenameFix(final Schema outputSchema, final String name, final String advancementId, final UnaryOperator<String> conversions) {
        super(outputSchema, false);
        this.name = name;
        this.advancementId = advancementId;
        this.conversions = conversions;
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped(this.name, this.getInputSchema().getType(References.ADVANCEMENTS), typed -> typed.update((OpticFinder)DSL.remainderFinder(), (Function)this::fixAdvancements));
    }
    
    private Dynamic<?> fixAdvancements(final Dynamic<?> advancementData) {
        return advancementData.update(this.advancementId, dynamic -> dynamic.update("criteria", dynamic1 -> dynamic1.updateMapValues(pair -> pair.mapFirst(dynamic2 -> DataFixUtils.orElse(dynamic2.asString().map(string -> dynamic2.createString(this.conversions.apply(string))).result(), dynamic2)))));
    }
}
