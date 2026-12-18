// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.Optional;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.OpticFinder;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.types.templates.List;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import net.minecraft.util.Mth;
import com.mojang.datafixers.DataFix;

public class VillagerRebuildLevelAndXpFix extends DataFix
{
    private static final int TRADES_PER_LEVEL = 2;
    private static final int[] LEVEL_XP_THRESHOLDS;
    
    public static int getMinXpPerLevel(final int level) {
        return VillagerRebuildLevelAndXpFix.LEVEL_XP_THRESHOLDS[Mth.clamp(level - 1, 0, VillagerRebuildLevelAndXpFix.LEVEL_XP_THRESHOLDS.length - 1)];
    }
    
    public VillagerRebuildLevelAndXpFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }
    
    public TypeRewriteRule makeRule() {
        final Type<?> choiceType = this.getInputSchema().getChoiceType(References.ENTITY, "minecraft:villager");
        final OpticFinder<?> opticFinder = DSL.namedChoice("minecraft:villager", choiceType);
        final OpticFinder<?> opticFinder2 = choiceType.findField("Offers");
        final Type<?> type = opticFinder2.type();
        final OpticFinder<?> opticFinder3 = type.findField("Recipes");
        final List.ListType<?> listType = (List.ListType)opticFinder3.type();
        final OpticFinder<?> opticFinder4 = listType.getElement().finder();
        return this.fixTypeEverywhereTyped("Villager level and xp rebuild", this.getInputSchema().getType(References.ENTITY), typed -> typed.updateTyped(opticFinder, choiceType, typed1 -> {
            final Dynamic<?> dynamic = (Dynamic<?>)typed1.get((OpticFinder)DSL.remainderFinder());
            int _int = dynamic.get("VillagerData").get("level").asInt(0);
            Typed<?> typed3 = (Typed<?>)typed1;
            if (_int == 0 || _int == 1) {
                final int i = typed1.getOptionalTyped(opticFinder1).flatMap(typed3 -> typed3.getOptionalTyped(opticFinder2)).map(typed3 -> typed3.getAllTyped(opticFinder3).size()).orElse(0);
                _int = Mth.clamp(i / 2, 1, 5);
                if (_int > 1) {
                    typed3 = addLevel((Typed<?>)typed1, _int);
                }
            }
            final Optional<Number> optional = dynamic.get("Xp").asNumber().result();
            if (optional.isEmpty()) {
                typed3 = addXpFromLevel(typed3, _int);
            }
            return typed3;
        }));
    }
    
    private static Typed<?> addLevel(final Typed<?> typed, final int level) {
        return (Typed<?>)typed.update((OpticFinder)DSL.remainderFinder(), dynamic -> dynamic.update("VillagerData", dynamic1 -> dynamic1.set("level", dynamic1.createInt(level))));
    }
    
    private static Typed<?> addXpFromLevel(final Typed<?> typed, final int xp) {
        final int minXpPerLevel = getMinXpPerLevel(xp);
        return (Typed<?>)typed.update((OpticFinder)DSL.remainderFinder(), dynamic -> dynamic.set("Xp", dynamic.createInt(minXpPerLevel)));
    }
    
    static {
        LEVEL_XP_THRESHOLDS = new int[] { 0, 10, 50, 100, 150 };
    }
}
