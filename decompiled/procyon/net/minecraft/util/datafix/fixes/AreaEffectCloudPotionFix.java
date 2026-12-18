// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.Optional;
import com.mojang.serialization.Dynamic;
import java.util.function.Function;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;

public class AreaEffectCloudPotionFix extends NamedEntityFix
{
    public AreaEffectCloudPotionFix(final Schema outputSchema) {
        super(outputSchema, false, "AreaEffectCloudPotionFix", References.ENTITY, "minecraft:area_effect_cloud");
    }
    
    @Override
    protected Typed<?> fix(final Typed<?> typed) {
        return (Typed<?>)typed.update((OpticFinder)DSL.remainderFinder(), (Function)this::fix);
    }
    
    private <T> Dynamic<T> fix(Dynamic<T> tag) {
        final Optional<Dynamic<T>> optional = tag.get("Color").result();
        final Optional<Dynamic<T>> optional2 = tag.get("effects").result();
        final Optional<Dynamic<T>> optional3 = tag.get("Potion").result();
        tag = tag.remove("Color").remove("effects").remove("Potion");
        if (optional.isEmpty() && optional2.isEmpty() && optional3.isEmpty()) {
            return tag;
        }
        Dynamic<T> dynamic = tag.emptyMap();
        if (optional.isPresent()) {
            dynamic = dynamic.set("custom_color", optional.get());
        }
        if (optional2.isPresent()) {
            dynamic = dynamic.set("custom_effects", optional2.get());
        }
        if (optional3.isPresent()) {
            dynamic = dynamic.set("potion", optional3.get());
        }
        return tag.set("potion_contents", dynamic);
    }
}
