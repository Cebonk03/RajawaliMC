// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.Optional;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.schemas.Schema;

public class TippedArrowPotionToItemFix extends NamedEntityWriteReadFix
{
    public TippedArrowPotionToItemFix(final Schema outputSchema) {
        super(outputSchema, false, "TippedArrowPotionToItemFix", References.ENTITY, "minecraft:arrow");
    }
    
    @Override
    protected <T> Dynamic<T> fix(final Dynamic<T> tag) {
        final Optional<Dynamic<T>> optional = tag.get("Potion").result();
        final Optional<Dynamic<T>> optional2 = tag.get("custom_potion_effects").result();
        final Optional<Dynamic<T>> optional3 = tag.get("Color").result();
        return (optional.isEmpty() && optional2.isEmpty() && optional3.isEmpty()) ? tag : tag.remove("Potion").remove("custom_potion_effects").remove("Color").update("item", dynamic -> {
            Dynamic<?> dynamic2 = dynamic.get("tag").orElseEmptyMap();
            if (optional.isPresent()) {
                dynamic2 = dynamic2.set("Potion", optional.get());
            }
            if (optional1.isPresent()) {
                dynamic2 = dynamic2.set("custom_potion_effects", optional1.get());
            }
            if (optional2.isPresent()) {
                dynamic2 = dynamic2.set("CustomPotionColor", optional2.get());
            }
            return dynamic.set("tag", dynamic2);
        });
    }
}
