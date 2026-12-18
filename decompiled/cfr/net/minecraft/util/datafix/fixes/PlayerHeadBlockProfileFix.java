/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import net.minecraft.util.datafix.fixes.ItemStackComponentizationFix;
import net.minecraft.util.datafix.fixes.NamedEntityFix;
import net.minecraft.util.datafix.fixes.References;

public class PlayerHeadBlockProfileFix
extends NamedEntityFix {
    private static transient /* synthetic */ String cSrrWICeyb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PlayerHeadBlockProfileFix(Schema outputSchema) {
        super(outputSchema, false, "PlayerHeadBlockProfileFix", References.BLOCK_ENTITY, "minecraft:skull");
    }

    @Override
    protected Typed<?> fix(Typed<?> typed) {
        return typed.update(DSL.remainderFinder(), this::fix);
    }

    private <T> Dynamic<T> fix(Dynamic<T> tag) {
        Optional<Dynamic<T>> optional1;
        Optional<Dynamic<T>> optional = tag.get("SkullOwner").result();
        Optional<Dynamic<T>> optional2 = optional.or(() -> PlayerHeadBlockProfileFix.lambda$fix$0(optional1 = tag.get("ExtraType").result()));
        if (optional2.isEmpty()) {
            return tag;
        }
        tag = tag.remove("SkullOwner").remove("ExtraType");
        return tag.set("profile", ItemStackComponentizationFix.fixProfile(optional2.get()));
    }

    private static /* synthetic */ Optional lambda$fix$0(Optional optional1) {
        return optional1;
    }
}

