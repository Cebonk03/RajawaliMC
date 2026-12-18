/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import net.minecraft.util.datafix.fixes.NamedEntityFix;
import net.minecraft.util.datafix.fixes.References;

public class JigsawPropertiesFix
extends NamedEntityFix {
    private static transient /* synthetic */ String LiRINoUcAs = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public JigsawPropertiesFix(Schema outputSchema, boolean changesType) {
        super(outputSchema, changesType, "JigsawPropertiesFix", References.BLOCK_ENTITY, "minecraft:jigsaw");
    }

    private static Dynamic<?> fixTag(Dynamic<?> tag) {
        String string = tag.get("attachement_type").asString("minecraft:empty");
        String string1 = tag.get("target_pool").asString("minecraft:empty");
        return tag.set("name", tag.createString(string)).set("target", tag.createString(string)).remove("attachement_type").set("pool", tag.createString(string1)).remove("target_pool");
    }

    @Override
    protected Typed<?> fix(Typed<?> typed) {
        return typed.update(DSL.remainderFinder(), JigsawPropertiesFix::fixTag);
    }
}

