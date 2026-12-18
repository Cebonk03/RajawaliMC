/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import net.minecraft.util.datafix.fixes.References;

public class HeightmapRenamingFix
extends DataFix {
    private static transient /* synthetic */ String WnypphLnjq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public HeightmapRenamingFix(Schema outputSchema, boolean changesType) {
        super(outputSchema, changesType);
    }

    @Override
    protected TypeRewriteRule makeRule() {
        Type<?> type = this.getInputSchema().getType(References.CHUNK);
        OpticFinder<?> opticFinder = type.findField("Level");
        return this.fixTypeEverywhereTyped("HeightmapRenamingFix", type, typed -> typed.updateTyped(opticFinder, typed1 -> typed1.update(DSL.remainderFinder(), this::fix)));
    }

    private Dynamic<?> fix(Dynamic<?> dynamic) {
        Optional<Dynamic<?>> optional4;
        Optional<Dynamic<?>> optional3;
        Optional<Dynamic<?>> optional2;
        Optional<Dynamic<?>> optional = dynamic.get("Heightmaps").result();
        if (optional.isEmpty()) {
            return dynamic;
        }
        Dynamic<?> dynamic1 = optional.get();
        Optional<Dynamic<?>> optional1 = dynamic1.get("LIQUID").result();
        if (optional1.isPresent()) {
            dynamic1 = dynamic1.remove("LIQUID");
            dynamic1 = dynamic1.set("WORLD_SURFACE_WG", optional1.get());
        }
        if ((optional2 = dynamic1.get("SOLID").result()).isPresent()) {
            dynamic1 = dynamic1.remove("SOLID");
            dynamic1 = dynamic1.set("OCEAN_FLOOR_WG", optional2.get());
            dynamic1 = dynamic1.set("OCEAN_FLOOR", optional2.get());
        }
        if ((optional3 = dynamic1.get("LIGHT").result()).isPresent()) {
            dynamic1 = dynamic1.remove("LIGHT");
            dynamic1 = dynamic1.set("LIGHT_BLOCKING", optional3.get());
        }
        if ((optional4 = dynamic1.get("RAIN").result()).isPresent()) {
            dynamic1 = dynamic1.remove("RAIN");
            dynamic1 = dynamic1.set("MOTION_BLOCKING", optional4.get());
            dynamic1 = dynamic1.set("MOTION_BLOCKING_NO_LEAVES", optional4.get());
        }
        return dynamic.set("Heightmaps", dynamic1);
    }
}

