// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.Optional;
import java.util.stream.Stream;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class FoodToConsumableFix extends DataFix
{
    public FoodToConsumableFix(final Schema outputSchema) {
        super(outputSchema, true);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        return this.writeFixAndRead("Food to consumable fix", this.getInputSchema().getType(References.DATA_COMPONENTS), this.getOutputSchema().getType(References.DATA_COMPONENTS), dynamic -> {
            final Optional<Dynamic<?>> optional = (Optional<Dynamic<?>>)dynamic.get("minecraft:food").result();
            if (optional.isPresent()) {
                final float _float = optional.get().get("eat_seconds").asFloat(1.6f);
                final Stream stream = optional.get().get("effects").asStream();
                final Stream stream2 = stream.map(dynamic1 -> dynamic1.emptyMap().set("type", dynamic1.createString("minecraft:apply_effects")).set("effects", dynamic1.createList(dynamic1.get("effect").result().stream())).set("probability", dynamic1.createFloat(dynamic1.get("probability").asFloat(1.0f))));
                dynamic = Dynamic.copyField(optional.get(), "using_converts_to", dynamic, "minecraft:use_remainder");
                dynamic = dynamic.set("minecraft:food", optional.get().remove("eat_seconds").remove("effects").remove("using_converts_to"));
                return dynamic.set("minecraft:consumable", dynamic.emptyMap().set("consume_seconds", dynamic.createFloat(_float)).set("on_consume_effects", dynamic.createList(stream2)));
            }
            else {
                return dynamic;
            }
        });
    }
}
