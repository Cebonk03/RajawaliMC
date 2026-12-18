/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.util.Function5;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.level.storage.loot.functions.SetAttributesFunction;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;

final class SetAttributesFunction$Modifier$$Lambda
implements Function5 {
    private static transient /* synthetic */ String BLlGECpEfZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SetAttributesFunction$Modifier$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5) {
        return new SetAttributesFunction.Modifier((Identifier)object, (Holder)object2, (AttributeModifier.Operation)object3, (NumberProvider)object4, (List)object5);
    }
}

