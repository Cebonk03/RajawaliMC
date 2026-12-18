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

public class BlockEntityFurnaceBurnTimeFix
extends NamedEntityFix {
    private static transient /* synthetic */ String YUICpaDodX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public BlockEntityFurnaceBurnTimeFix(Schema outputSchema, String entityName) {
        super(outputSchema, false, "BlockEntityFurnaceBurnTimeFix" + entityName, References.BLOCK_ENTITY, entityName);
    }

    public Dynamic<?> fixBurnTime(Dynamic<?> tag) {
        tag = tag.renameField("CookTime", "cooking_time_spent");
        tag = tag.renameField("CookTimeTotal", "cooking_total_time");
        tag = tag.renameField("BurnTime", "lit_time_remaining");
        return tag.setFieldIfPresent("lit_total_time", tag.get("lit_time_remaining").result());
    }

    @Override
    protected Typed<?> fix(Typed<?> typed) {
        return typed.update(DSL.remainderFinder(), this::fixBurnTime);
    }
}

