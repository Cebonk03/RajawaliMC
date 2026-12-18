/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.OptionalDynamic;
import java.util.List;
import net.minecraft.util.datafix.fixes.References;

public class DropChancesFormatFix
extends DataFix {
    private static final List<String> ARMOR_SLOT_NAMES = List.of("feet", "legs", "chest", "head");
    private static final List<String> HAND_SLOT_NAMES = List.of("mainhand", "offhand");
    private static final float DEFAULT_CHANCE = 0.085f;
    private static transient /* synthetic */ String FTxyuQYwJq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public DropChancesFormatFix(Schema outputSchema) {
        super(outputSchema, false);
    }

    @Override
    protected TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped("DropChancesFormatFix", this.getInputSchema().getType(References.ENTITY), typed -> typed.update(DSL.remainderFinder(), dynamic -> {
            List<Float> list = DropChancesFormatFix.parseDropChances(dynamic.get("ArmorDropChances"));
            List<Float> list1 = DropChancesFormatFix.parseDropChances(dynamic.get("HandDropChances"));
            float f = dynamic.get("body_armor_drop_chance").asNumber().result().map(Number::floatValue).orElse(Float.valueOf(0.085f)).floatValue();
            dynamic = dynamic.remove("ArmorDropChances").remove("HandDropChances").remove("body_armor_drop_chance");
            Dynamic<Object> dynamic1 = dynamic.emptyMap();
            dynamic1 = DropChancesFormatFix.addSlotChances(dynamic1, list, ARMOR_SLOT_NAMES);
            dynamic1 = DropChancesFormatFix.addSlotChances(dynamic1, list1, HAND_SLOT_NAMES);
            if (f != 0.085f) {
                dynamic1 = dynamic1.set("body", dynamic.createFloat(f));
            }
            return !dynamic1.equals(dynamic.emptyMap()) ? dynamic.set("drop_chances", dynamic1) : dynamic;
        }));
    }

    private static Dynamic<?> addSlotChances(Dynamic<?> tag, List<Float> chances, List<String> names) {
        for (int i = 0; i < names.size() && i < chances.size(); ++i) {
            String string = names.get(i);
            float f = chances.get(i).floatValue();
            if (f == 0.085f) continue;
            tag = tag.set(string, tag.createFloat(f));
        }
        return tag;
    }

    private static List<Float> parseDropChances(OptionalDynamic<?> data) {
        return data.asStream().map(dynamic -> Float.valueOf(dynamic.asFloat(0.085f))).toList();
    }
}

