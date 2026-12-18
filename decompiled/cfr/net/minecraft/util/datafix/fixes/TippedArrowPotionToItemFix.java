/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import net.minecraft.util.datafix.fixes.NamedEntityWriteReadFix;
import net.minecraft.util.datafix.fixes.References;

public class TippedArrowPotionToItemFix
extends NamedEntityWriteReadFix {
    private static transient /* synthetic */ String hxjMxGHHDL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public TippedArrowPotionToItemFix(Schema outputSchema) {
        super(outputSchema, false, "TippedArrowPotionToItemFix", References.ENTITY, "minecraft:arrow");
    }

    @Override
    protected <T> Dynamic<T> fix(Dynamic<T> tag) {
        Optional optional = tag.get("Potion").result();
        Optional optional1 = tag.get("custom_potion_effects").result();
        Optional optional2 = tag.get("Color").result();
        return optional.isEmpty() && optional1.isEmpty() && optional2.isEmpty() ? tag : tag.remove("Potion").remove("custom_potion_effects").remove("Color").update("item", dynamic -> {
            Dynamic dynamic1 = dynamic.get("tag").orElseEmptyMap();
            if (optional.isPresent()) {
                dynamic1 = dynamic1.set("Potion", (Dynamic)optional.get());
            }
            if (optional1.isPresent()) {
                dynamic1 = dynamic1.set("custom_potion_effects", (Dynamic)optional1.get());
            }
            if (optional2.isPresent()) {
                dynamic1 = dynamic1.set("CustomPotionColor", (Dynamic)optional2.get());
            }
            return dynamic.set("tag", dynamic1);
        });
    }
}

