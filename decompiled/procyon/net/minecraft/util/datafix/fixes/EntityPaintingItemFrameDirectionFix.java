// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class EntityPaintingItemFrameDirectionFix extends DataFix
{
    private static final int[][] DIRECTIONS;
    
    public EntityPaintingItemFrameDirectionFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }
    
    private Dynamic<?> doFix(Dynamic<?> dynamic, final boolean fixDirection, final boolean fixItemRotation) {
        if ((fixDirection || fixItemRotation) && dynamic.get("Facing").asNumber().result().isEmpty()) {
            int i;
            if (dynamic.get("Direction").asNumber().result().isPresent()) {
                i = dynamic.get("Direction").asByte((byte)0) % EntityPaintingItemFrameDirectionFix.DIRECTIONS.length;
                final int[] ints = EntityPaintingItemFrameDirectionFix.DIRECTIONS[i];
                dynamic = dynamic.set("TileX", dynamic.createInt(dynamic.get("TileX").asInt(0) + ints[0]));
                dynamic = dynamic.set("TileY", dynamic.createInt(dynamic.get("TileY").asInt(0) + ints[1]));
                dynamic = dynamic.set("TileZ", dynamic.createInt(dynamic.get("TileZ").asInt(0) + ints[2]));
                dynamic = dynamic.remove("Direction");
                if (fixItemRotation && dynamic.get("ItemRotation").asNumber().result().isPresent()) {
                    dynamic = dynamic.set("ItemRotation", dynamic.createByte((byte)(dynamic.get("ItemRotation").asByte((byte)0) * 2)));
                }
            }
            else {
                i = dynamic.get("Dir").asByte((byte)0) % EntityPaintingItemFrameDirectionFix.DIRECTIONS.length;
                dynamic = dynamic.remove("Dir");
            }
            dynamic = dynamic.set("Facing", dynamic.createByte((byte)i));
        }
        return dynamic;
    }
    
    public TypeRewriteRule makeRule() {
        final Type<?> choiceType = this.getInputSchema().getChoiceType(References.ENTITY, "Painting");
        final OpticFinder<?> opticFinder = DSL.namedChoice("Painting", choiceType);
        final Type<?> choiceType2 = this.getInputSchema().getChoiceType(References.ENTITY, "ItemFrame");
        final OpticFinder<?> opticFinder2 = DSL.namedChoice("ItemFrame", choiceType2);
        final Type<?> type = this.getInputSchema().getType(References.ENTITY);
        final TypeRewriteRule typeRewriteRule = this.fixTypeEverywhereTyped("EntityPaintingFix", type, typed -> typed.updateTyped(opticFinder, choiceType, typed1 -> typed1.update((OpticFinder)DSL.remainderFinder(), dynamic -> this.doFix(dynamic, true, false))));
        final TypeRewriteRule typeRewriteRule2 = this.fixTypeEverywhereTyped("EntityItemFrameFix", type, typed -> typed.updateTyped(opticFinder1, choiceType1, typed1 -> typed1.update((OpticFinder)DSL.remainderFinder(), dynamic -> this.doFix(dynamic, false, true))));
        return TypeRewriteRule.seq(typeRewriteRule, typeRewriteRule2);
    }
    
    static {
        DIRECTIONS = new int[][] { { 0, 0, 1 }, { -1, 0, 0 }, { 0, 0, -1 }, { 1, 0, 0 } };
    }
}
