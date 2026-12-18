// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.Map;
import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;

public class VillagerDataFix extends NamedEntityFix
{
    public VillagerDataFix(final Schema outputSchema, final String entityName) {
        super(outputSchema, false, "Villager profession data fix (" + entityName, References.ENTITY, entityName);
    }
    
    @Override
    protected Typed<?> fix(final Typed<?> typed) {
        final Dynamic<?> dynamic = (Dynamic<?>)typed.get((OpticFinder)DSL.remainderFinder());
        return (Typed<?>)typed.set((OpticFinder)DSL.remainderFinder(), (Object)dynamic.remove("Profession").remove("Career").remove("CareerLevel").set("VillagerData", dynamic.createMap(ImmutableMap.of(dynamic.createString("type"), dynamic.createString("minecraft:plains"), dynamic.createString("profession"), dynamic.createString(upgradeData(dynamic.get("Profession").asInt(0), dynamic.get("Career").asInt(0))), dynamic.createString("level"), (Dynamic<Object>)DataFixUtils.orElse((Optional<? extends V>)dynamic.get("CareerLevel").result(), (V)dynamic.createInt(1))))));
    }
    
    private static String upgradeData(final int profession, final int career) {
        if (profession == 0) {
            if (career == 2) {
                return "minecraft:fisherman";
            }
            if (career == 3) {
                return "minecraft:shepherd";
            }
            return (career == 4) ? "minecraft:fletcher" : "minecraft:farmer";
        }
        else {
            if (profession == 1) {
                return (career == 2) ? "minecraft:cartographer" : "minecraft:librarian";
            }
            if (profession == 2) {
                return "minecraft:cleric";
            }
            if (profession == 3) {
                if (career == 2) {
                    return "minecraft:weaponsmith";
                }
                return (career == 3) ? "minecraft:toolsmith" : "minecraft:armorer";
            }
            else {
                if (profession == 4) {
                    return (career == 2) ? "minecraft:leatherworker" : "minecraft:butcher";
                }
                return (profession == 5) ? "minecraft:nitwit" : "minecraft:none";
            }
        }
    }
}
