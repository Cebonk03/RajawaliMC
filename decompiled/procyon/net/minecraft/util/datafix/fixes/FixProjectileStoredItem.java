// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.Map;
import com.google.common.collect.ImmutableMap;
import net.minecraft.util.Util;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.Typed;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import java.util.function.Function;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class FixProjectileStoredItem extends DataFix
{
    private static final String EMPTY_POTION = "minecraft:empty";
    
    public FixProjectileStoredItem(final Schema outputSchema) {
        super(outputSchema, true);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.ENTITY);
        final Type<?> type2 = this.getOutputSchema().getType(References.ENTITY);
        return this.fixTypeEverywhereTyped("Fix AbstractArrow item type", type, type2, ExtraDataFixUtils.chainAllFilters(this.fixChoice("minecraft:trident", FixProjectileStoredItem::castUnchecked), this.fixChoice("minecraft:arrow", FixProjectileStoredItem::fixArrow), this.fixChoice("minecraft:spectral_arrow", FixProjectileStoredItem::fixSpectralArrow)));
    }
    
    private Function<Typed<?>, Typed<?>> fixChoice(final String itemId, final SubFixer<?> fixer) {
        final Type<?> choiceType = this.getInputSchema().getChoiceType(References.ENTITY, itemId);
        final Type<?> choiceType2 = this.getOutputSchema().getChoiceType(References.ENTITY, itemId);
        return fixChoiceCap(itemId, fixer, choiceType, choiceType2);
    }
    
    private static <T> Function<Typed<?>, Typed<?>> fixChoiceCap(final String itemId, final SubFixer<?> fixer, final Type<?> oldType, final Type<T> newType) {
        final OpticFinder<?> opticFinder = DSL.namedChoice(itemId, oldType);
        return (Function<Typed<?>, Typed<?>>)(typed -> typed.updateTyped(opticFinder, newType, typed1 -> fixer.fix(typed1, newType)));
    }
    
    private static <T> Typed<T> fixArrow(final Typed<?> typed, final Type<T> newType) {
        return Util.writeAndReadTypedOrThrow(typed, newType, dynamic -> dynamic.set("item", createItemStack(dynamic, getArrowType(dynamic))));
    }
    
    private static String getArrowType(final Dynamic<?> arrowTag) {
        return arrowTag.get("Potion").asString("minecraft:empty").equals("minecraft:empty") ? "minecraft:arrow" : "minecraft:tipped_arrow";
    }
    
    private static <T> Typed<T> fixSpectralArrow(final Typed<?> typed, final Type<T> newType) {
        return Util.writeAndReadTypedOrThrow(typed, newType, dynamic -> dynamic.set("item", createItemStack(dynamic, "minecraft:spectral_arrow")));
    }
    
    private static Dynamic<?> createItemStack(final Dynamic<?> dynamic, final String itemId) {
        return dynamic.createMap(ImmutableMap.of(dynamic.createString("id"), dynamic.createString(itemId), dynamic.createString("Count"), dynamic.createInt(1)));
    }
    
    private static <T> Typed<T> castUnchecked(final Typed<?> typed, final Type<T> newType) {
        return (Typed<T>)new Typed((Type)newType, typed.getOps(), typed.getValue());
    }
    
    interface SubFixer<F>
    {
        Typed<F> fix(final Typed<?> p0, final Type<F> p1);
    }
}
