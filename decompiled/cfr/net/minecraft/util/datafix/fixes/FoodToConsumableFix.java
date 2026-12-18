/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.util.datafix.fixes.References;

public class FoodToConsumableFix
extends DataFix {
    private static transient /* synthetic */ String sjXVHqyaPp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public FoodToConsumableFix(Schema outputSchema) {
        super(outputSchema, true);
    }

    @Override
    protected TypeRewriteRule makeRule() {
        return this.writeFixAndRead("Food to consumable fix", this.getInputSchema().getType(References.DATA_COMPONENTS), this.getOutputSchema().getType(References.DATA_COMPONENTS), dynamic -> {
            Optional optional = dynamic.get("minecraft:food").result();
            if (optional.isPresent()) {
                float _float = optional.get().get("eat_seconds").asFloat(1.6f);
                Stream<Dynamic<Dynamic>> stream = optional.get().get("effects").asStream();
                Stream<Dynamic> stream1 = stream.map(dynamic1 -> dynamic1.emptyMap().set("type", dynamic1.createString("minecraft:apply_effects")).set("effects", dynamic1.createList(dynamic1.get("effect").result().stream())).set("probability", dynamic1.createFloat(dynamic1.get("probability").asFloat(1.0f))));
                dynamic = Dynamic.copyField(optional.get(), "using_converts_to", dynamic, "minecraft:use_remainder");
                dynamic = dynamic.set("minecraft:food", optional.get().remove("eat_seconds").remove("effects").remove("using_converts_to"));
                return dynamic.set("minecraft:consumable", dynamic.emptyMap().set("consume_seconds", dynamic.createFloat(_float)).set("on_consume_effects", dynamic.createList(stream1)));
            }
            return dynamic;
        });
    }
}

