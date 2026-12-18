// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.Optional;
import java.util.stream.Stream;
import com.google.common.collect.Streams;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.schemas.Schema;

public class HorseBodyArmorItemFix extends NamedEntityWriteReadFix
{
    private final String previousBodyArmorTag;
    private final boolean clearArmorItems;
    
    public HorseBodyArmorItemFix(final Schema outputSchema, final String entityName, final String previousBodyArmorTag, final boolean clearArmorItems) {
        super(outputSchema, true, "Horse armor fix for " + entityName, References.ENTITY, entityName);
        this.previousBodyArmorTag = previousBodyArmorTag;
        this.clearArmorItems = clearArmorItems;
    }
    
    @Override
    protected <T> Dynamic<T> fix(final Dynamic<T> tag) {
        final Optional<? extends Dynamic<?>> optional = tag.get(this.previousBodyArmorTag).result();
        if (optional.isPresent()) {
            final Dynamic<?> dynamic = (Dynamic<?>)optional.get();
            Dynamic<T> dynamic2 = tag.remove(this.previousBodyArmorTag);
            if (this.clearArmorItems) {
                dynamic2 = dynamic2.update("ArmorItems", dynamic2 -> dynamic2.createList(Streams.mapWithIndex((Stream)dynamic2.asStream(), (dynamic3, l) -> (l == 2L) ? dynamic3.emptyMap() : dynamic3)));
                dynamic2 = dynamic2.update("ArmorDropChances", dynamic2 -> dynamic2.createList(Streams.mapWithIndex((Stream)dynamic2.asStream(), (dynamic3, l) -> (l == 2L) ? dynamic3.createFloat(0.085f) : dynamic3)));
            }
            dynamic2 = dynamic2.set("body_armor_item", dynamic);
            return dynamic2.set("body_armor_drop_chance", tag.createFloat(2.0f));
        }
        return tag;
    }
}
