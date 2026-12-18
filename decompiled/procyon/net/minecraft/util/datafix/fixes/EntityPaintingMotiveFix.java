// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DataFixUtils;
import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.function.Function;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import java.util.Optional;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import java.util.Locale;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.schemas.Schema;
import java.util.Map;

public class EntityPaintingMotiveFix extends NamedEntityFix
{
    private static final Map<String, String> MAP;
    
    public EntityPaintingMotiveFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType, "EntityPaintingMotiveFix", References.ENTITY, "minecraft:painting");
    }
    
    public Dynamic<?> fixTag(final Dynamic<?> tag) {
        final Optional<String> optional = tag.get("Motive").asString().result();
        if (optional.isPresent()) {
            final String string = optional.get().toLowerCase(Locale.ROOT);
            return tag.set("Motive", tag.createString(NamespacedSchema.ensureNamespaced(EntityPaintingMotiveFix.MAP.getOrDefault(string, string))));
        }
        return tag;
    }
    
    @Override
    protected Typed<?> fix(final Typed<?> typed) {
        return (Typed<?>)typed.update((OpticFinder)DSL.remainderFinder(), (Function)this::fixTag);
    }
    
    static {
        MAP = DataFixUtils.make((Map<String, String>)Maps.newHashMap(), map -> {
            map.put("donkeykong", "donkey_kong");
            map.put("burningskull", "burning_skull");
            map.put("skullandroses", "skull_and_roses");
        });
    }
}
