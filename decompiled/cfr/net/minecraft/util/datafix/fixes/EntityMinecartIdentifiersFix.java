/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import net.minecraft.util.Util;
import net.minecraft.util.datafix.fixes.EntityRenameFix;
import net.minecraft.util.datafix.fixes.References;

public class EntityMinecartIdentifiersFix
extends EntityRenameFix {
    private static transient /* synthetic */ String wYymphTDkp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public EntityMinecartIdentifiersFix(Schema outputSchema) {
        super("EntityMinecartIdentifiersFix", outputSchema, true);
    }

    @Override
    protected Pair<String, Typed<?>> fix(String entityName, Typed<?> typed) {
        if (!entityName.equals("Minecart")) {
            return Pair.of(entityName, typed);
        }
        int _int = typed.getOrCreate(DSL.remainderFinder()).get("Type").asInt(0);
        String string = switch (_int) {
            case 1 -> "MinecartChest";
            case 2 -> "MinecartFurnace";
            default -> "MinecartRideable";
        };
        Type<?> type = this.getOutputSchema().findChoiceType(References.ENTITY).types().get(string);
        return Pair.of(string, Util.writeAndReadTypedOrThrow(typed, type, dynamic -> dynamic.remove("Type")));
    }
}

