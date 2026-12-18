/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.fixes;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import net.minecraft.util.datafix.fixes.NamedEntityFix;
import net.minecraft.util.datafix.fixes.References;

public class VillagerDataFix
extends NamedEntityFix {
    private static transient /* synthetic */ String cZvnYkazVN = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public VillagerDataFix(Schema outputSchema, String entityName) {
        super(outputSchema, false, "Villager profession data fix (" + entityName + ")", References.ENTITY, entityName);
    }

    @Override
    protected Typed<?> fix(Typed<?> typed) {
        Dynamic dynamic = typed.get(DSL.remainderFinder());
        return typed.set(DSL.remainderFinder(), dynamic.remove("Profession").remove("Career").remove("CareerLevel").set("VillagerData", dynamic.createMap(ImmutableMap.of(dynamic.createString("type"), dynamic.createString("minecraft:plains"), dynamic.createString("profession"), dynamic.createString(VillagerDataFix.upgradeData(dynamic.get("Profession").asInt(0), dynamic.get("Career").asInt(0))), dynamic.createString("level"), DataFixUtils.orElse(dynamic.get("CareerLevel").result(), dynamic.createInt(1))))));
    }

    private static String upgradeData(int profession, int career) {
        if (profession == 0) {
            if (career == 2) {
                return "minecraft:fisherman";
            }
            if (career == 3) {
                return "minecraft:shepherd";
            }
            return career == 4 ? "minecraft:fletcher" : "minecraft:farmer";
        }
        if (profession == 1) {
            return career == 2 ? "minecraft:cartographer" : "minecraft:librarian";
        }
        if (profession == 2) {
            return "minecraft:cleric";
        }
        if (profession == 3) {
            if (career == 2) {
                return "minecraft:weaponsmith";
            }
            return career == 3 ? "minecraft:toolsmith" : "minecraft:armorer";
        }
        if (profession == 4) {
            return career == 2 ? "minecraft:leatherworker" : "minecraft:butcher";
        }
        return profession == 5 ? "minecraft:nitwit" : "minecraft:none";
    }
}

