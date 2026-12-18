// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import com.mojang.datafixers.OpticFinder;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.util.Unit;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class ChestedHorsesInventoryZeroIndexingFix extends DataFix
{
    public ChestedHorsesInventoryZeroIndexingFix(final Schema outputSchema) {
        super(outputSchema, false);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final OpticFinder<Pair<String, Pair<Either<Pair<String, String>, Unit>, Pair<Either<?, Unit>, Dynamic<?>>>>> opticFinder = DSL.typeFinder(this.getInputSchema().getType(References.ITEM_STACK));
        final Type<?> type = this.getInputSchema().getType(References.ENTITY);
        return TypeRewriteRule.seq(this.horseLikeInventoryIndexingFixer(opticFinder, type, "minecraft:llama"), new TypeRewriteRule[] { this.horseLikeInventoryIndexingFixer(opticFinder, type, "minecraft:trader_llama"), this.horseLikeInventoryIndexingFixer(opticFinder, type, "minecraft:mule"), this.horseLikeInventoryIndexingFixer(opticFinder, type, "minecraft:donkey") });
    }
    
    private TypeRewriteRule horseLikeInventoryIndexingFixer(final OpticFinder<Pair<String, Pair<Either<Pair<String, String>, Unit>, Pair<Either<?, Unit>, Dynamic<?>>>>> opticFinder, final Type<?> type, final String entityId) {
        final Type<?> choiceType = this.getInputSchema().getChoiceType(References.ENTITY, entityId);
        final OpticFinder<?> opticFinder2 = DSL.namedChoice(entityId, choiceType);
        final OpticFinder<?> opticFinder3 = choiceType.findField("Items");
        return this.fixTypeEverywhereTyped("Fix non-zero indexing in chest horse type " + entityId, type, typed -> typed.updateTyped(opticFinder1, typed1 -> typed1.updateTyped(opticFinder2, typed2 -> typed2.update(opticFinder, pair -> pair.mapSecond(pair1 -> pair1.mapSecond(pair2 -> pair2.mapSecond(dynamic -> dynamic.update("Slot", dynamic1 -> dynamic1.createByte((byte)(dynamic1.asInt(2) - 2))))))))));
    }
}
