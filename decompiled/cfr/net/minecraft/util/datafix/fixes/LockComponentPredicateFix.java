/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.fixes;

import com.google.common.escape.Escaper;
import com.google.common.escape.Escapers;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import net.minecraft.util.datafix.fixes.DataComponentRemainderFix;
import org.jspecify.annotations.Nullable;

public class LockComponentPredicateFix
extends DataComponentRemainderFix {
    public static final Escaper ESCAPER = Escapers.builder().addEscape('\"', "\\\"").addEscape('\\', "\\\\").build();
    private static transient /* synthetic */ String GUhpGXlYVx = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public LockComponentPredicateFix(Schema outputSchema) {
        super(outputSchema, "LockComponentPredicateFix", "minecraft:lock");
    }

    @Override
    protected <T> @Nullable Dynamic<T> fixComponent(Dynamic<T> component) {
        return LockComponentPredicateFix.fixLock(component);
    }

    public static <T> @Nullable Dynamic<T> fixLock(Dynamic<T> tag) {
        Optional<String> optional = tag.asString().result();
        if (optional.isEmpty()) {
            return null;
        }
        if (optional.get().isEmpty()) {
            return null;
        }
        Dynamic dynamic = tag.createString("\"" + ESCAPER.escape(optional.get()) + "\"");
        Dynamic dynamic1 = tag.emptyMap().set("minecraft:custom_name", dynamic);
        return tag.emptyMap().set("components", dynamic1);
    }
}

