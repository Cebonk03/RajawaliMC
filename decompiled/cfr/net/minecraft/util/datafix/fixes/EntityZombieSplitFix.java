/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.fixes;

import com.google.common.base.Suppliers;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.function.Supplier;
import net.minecraft.util.Util;
import net.minecraft.util.datafix.fixes.EntityRenameFix;
import net.minecraft.util.datafix.fixes.References;

public class EntityZombieSplitFix
extends EntityRenameFix {
    private final Supplier<Type<?>> zombieVillagerType = Suppliers.memoize(() -> this.getOutputSchema().getChoiceType(References.ENTITY, "ZombieVillager"));
    private static transient /* synthetic */ String RWbbqreprG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public EntityZombieSplitFix(Schema outputSchema) {
        super("EntityZombieSplitFix", outputSchema, true);
    }

    @Override
    protected Pair<String, Typed<?>> fix(String entityName, Typed<?> typed) {
        String string;
        if (!entityName.equals("Zombie")) {
            return Pair.of(entityName, typed);
        }
        Dynamic<?> dynamic = typed.getOptional(DSL.remainderFinder()).orElseThrow();
        int _int = dynamic.get("ZombieType").asInt(0);
        return Pair.of(string, (switch (_int) {
            case 1, 2, 3, 4, 5 -> {
                string = "ZombieVillager";
                yield this.changeSchemaToZombieVillager(typed, _int - 1);
            }
            case 6 -> {
                string = "Husk";
                yield typed;
            }
            default -> {
                string = "Zombie";
                yield typed;
            }
        }).update(DSL.remainderFinder(), dynamic1 -> dynamic1.remove("ZombieType")));
    }

    private Typed<?> changeSchemaToZombieVillager(Typed<?> typed, int profession) {
        return Util.writeAndReadTypedOrThrow(typed, this.zombieVillagerType.get(), dynamic -> dynamic.set("Profession", dynamic.createInt(profession)));
    }
}

