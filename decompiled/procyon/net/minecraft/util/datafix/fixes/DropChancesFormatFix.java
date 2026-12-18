// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import com.mojang.datafixers.OpticFinder;
import com.mojang.serialization.Dynamic;
import java.util.function.Function;
import com.mojang.serialization.OptionalDynamic;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.List;
import com.mojang.datafixers.DataFix;

public class DropChancesFormatFix extends DataFix
{
    private static final List<String> ARMOR_SLOT_NAMES;
    private static final List<String> HAND_SLOT_NAMES;
    private static final float DEFAULT_CHANCE = 0.085f;
    
    public DropChancesFormatFix(final Schema outputSchema) {
        super(outputSchema, false);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped("DropChancesFormatFix", this.getInputSchema().getType(References.ENTITY), typed -> typed.update((OpticFinder)DSL.remainderFinder(), dynamic -> {
            final List<Float> list = parseDropChances(dynamic.get("ArmorDropChances"));
            final List<Float> list2 = parseDropChances(dynamic.get("HandDropChances"));
            final float f = (float)dynamic.get("body_armor_drop_chance").asNumber().result().map(Number::floatValue).orElse(0.085f);
            dynamic = dynamic.remove("ArmorDropChances").remove("HandDropChances").remove("body_armor_drop_chance");
            final Dynamic dynamic2 = dynamic.emptyMap();
            final Dynamic<?> dynamic3 = addSlotChances(dynamic2, list, DropChancesFormatFix.ARMOR_SLOT_NAMES);
            Dynamic<?> dynamic4 = addSlotChances(dynamic3, list2, DropChancesFormatFix.HAND_SLOT_NAMES);
            if (f != 0.085f) {
                dynamic4 = dynamic4.set("body", dynamic.createFloat(f));
            }
            return dynamic4.equals(dynamic.emptyMap()) ? dynamic : dynamic.set("drop_chances", dynamic4);
        }));
    }
    
    private static Dynamic<?> addSlotChances(Dynamic<?> tag, final List<Float> chances, final List<String> names) {
        for (int i = 0; i < names.size() && i < chances.size(); ++i) {
            final String string = names.get(i);
            final float f = chances.get(i);
            if (f != 0.085f) {
                tag = tag.set(string, tag.createFloat(f));
            }
        }
        return tag;
    }
    
    private static List<Float> parseDropChances(final OptionalDynamic<?> data) {
        return data.asStream().map(dynamic -> dynamic.asFloat(0.085f)).toList();
    }
    
    static {
        ARMOR_SLOT_NAMES = List.of("feet", "legs", "chest", "head");
        HAND_SLOT_NAMES = List.of("mainhand", "offhand");
    }
}
