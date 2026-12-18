// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.Optional;
import com.google.common.collect.Lists;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.util.Unit;
import java.util.List;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class FurnaceRecipeFix extends DataFix
{
    public FurnaceRecipeFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        return this.cap(this.getOutputSchema().getTypeRaw(References.RECIPE));
    }
    
    private <R> TypeRewriteRule cap(final Type<R> type) {
        final Type<Pair<Either<Pair<List<Pair<R, Integer>>, Dynamic<?>>, Unit>, Dynamic<?>>> type2 = DSL.and((Type<Either<Pair<List<Pair<R, Integer>>, Dynamic<?>>, Unit>>)DSL.optional(DSL.field("RecipesUsed", DSL.and((Type<Object>)DSL.compoundList(type, DSL.intType()), DSL.remainderType()))), DSL.remainderType());
        final OpticFinder<?> opticFinder = DSL.namedChoice("minecraft:furnace", this.getInputSchema().getChoiceType(References.BLOCK_ENTITY, "minecraft:furnace"));
        final OpticFinder<?> opticFinder2 = DSL.namedChoice("minecraft:blast_furnace", this.getInputSchema().getChoiceType(References.BLOCK_ENTITY, "minecraft:blast_furnace"));
        final OpticFinder<?> opticFinder3 = DSL.namedChoice("minecraft:smoker", this.getInputSchema().getChoiceType(References.BLOCK_ENTITY, "minecraft:smoker"));
        final Type<?> choiceType = this.getOutputSchema().getChoiceType(References.BLOCK_ENTITY, "minecraft:furnace");
        final Type<?> choiceType2 = this.getOutputSchema().getChoiceType(References.BLOCK_ENTITY, "minecraft:blast_furnace");
        final Type<?> choiceType3 = this.getOutputSchema().getChoiceType(References.BLOCK_ENTITY, "minecraft:smoker");
        final Type<?> type3 = this.getInputSchema().getType(References.BLOCK_ENTITY);
        final Type<?> type4 = this.getOutputSchema().getType(References.BLOCK_ENTITY);
        return this.fixTypeEverywhereTyped("FurnaceRecipesFix", type3, type4, typed -> typed.updateTyped(opticFinder, choiceType, typed1 -> this.updateFurnaceContents(type, (Type<Pair<Either<Pair<List<Pair<Object, Integer>>, Dynamic<?>>, Unit>, Dynamic<?>>>)type1, (Typed<?>)typed1)).updateTyped(opticFinder1, choiceType1, typed1 -> this.updateFurnaceContents(type, (Type<Pair<Either<Pair<List<Pair<Object, Integer>>, Dynamic<?>>, Unit>, Dynamic<?>>>)type1, (Typed<?>)typed1)).updateTyped(opticFinder2, choiceType2, typed1 -> this.updateFurnaceContents(type, (Type<Pair<Either<Pair<List<Pair<Object, Integer>>, Dynamic<?>>, Unit>, Dynamic<?>>>)type1, (Typed<?>)typed1)));
    }
    
    private <R> Typed<?> updateFurnaceContents(final Type<R> type, final Type<Pair<Either<Pair<List<Pair<R, Integer>>, Dynamic<?>>, Unit>, Dynamic<?>>> recipesUsed, final Typed<?> data) {
        Dynamic<?> dynamic = (Dynamic<?>)data.getOrCreate((OpticFinder)DSL.remainderFinder());
        final int _int = dynamic.get("RecipesUsedSize").asInt(0);
        dynamic = dynamic.remove("RecipesUsedSize");
        final List<Pair<R, Integer>> list = (List<Pair<R, Integer>>)Lists.newArrayList();
        for (int i = 0; i < _int; ++i) {
            final String string = "RecipeLocation" + i;
            final String string2 = "RecipeAmount" + i;
            final Optional<? extends Dynamic<?>> optional = dynamic.get(string).result();
            final int _int2 = dynamic.get(string2).asInt(0);
            if (_int2 > 0) {
                optional.ifPresent(dynamic1 -> {
                    final Optional<? extends Pair<Object, ? extends Dynamic<?>>> optional2 = type.read(dynamic1).result();
                    optional2.ifPresent(pair -> list.add(Pair.of(pair.getFirst(), _int1)));
                    return;
                });
            }
            dynamic = dynamic.remove(string).remove(string2);
        }
        return (Typed<?>)data.set((OpticFinder)DSL.remainderFinder(), (Type)recipesUsed, (Object)Pair.of(Either.left(Pair.of(list, dynamic.emptyMap())), dynamic));
    }
}
