/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import net.minecraft.util.datafix.fixes.NamedEntityFix;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import org.apache.commons.lang3.mutable.MutableBoolean;

public class FixWolfHealth
extends NamedEntityFix {
    private static final String WOLF_ID = "minecraft:wolf";
    private static final String WOLF_HEALTH = "minecraft:generic.max_health";
    private static transient /* synthetic */ String eIGlflAhyG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public FixWolfHealth(Schema outputSchema) {
        super(outputSchema, false, "FixWolfHealth", References.ENTITY, WOLF_ID);
    }

    @Override
    protected Typed<?> fix(Typed<?> typed) {
        return typed.update(DSL.remainderFinder(), dynamic -> {
            MutableBoolean mutableBoolean = new MutableBoolean(false);
            dynamic = dynamic.update("Attributes", dynamic1 -> dynamic1.createList(dynamic1.asStream().map(dynamic2 -> WOLF_HEALTH.equals(NamespacedSchema.ensureNamespaced(dynamic2.get("Name").asString(""))) ? dynamic2.update("Base", dynamic3 -> {
                if (dynamic3.asDouble(0.0) == 20.0) {
                    mutableBoolean.setTrue();
                    return dynamic3.createDouble(40.0);
                }
                return dynamic3;
            }) : dynamic2)));
            if (mutableBoolean.isTrue()) {
                dynamic = dynamic.update("Health", dynamic1 -> dynamic1.createFloat(dynamic1.asFloat(0.0f) * 2.0f));
            }
            return dynamic;
        });
    }
}

