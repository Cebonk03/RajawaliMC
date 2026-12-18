// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.OpticFinder;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import org.apache.commons.lang3.mutable.MutableBoolean;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;

public class FixWolfHealth extends NamedEntityFix
{
    private static final String WOLF_ID = "minecraft:wolf";
    private static final String WOLF_HEALTH = "minecraft:generic.max_health";
    
    public FixWolfHealth(final Schema outputSchema) {
        super(outputSchema, false, "FixWolfHealth", References.ENTITY, "minecraft:wolf");
    }
    
    @Override
    protected Typed<?> fix(final Typed<?> typed) {
        return (Typed<?>)typed.update((OpticFinder)DSL.remainderFinder(), dynamic -> {
            final MutableBoolean mutableBoolean = new MutableBoolean(false);
            dynamic = dynamic.update("Attributes", dynamic1 -> dynamic1.createList(dynamic1.asStream().map(dynamic2 -> "minecraft:generic.max_health".equals(NamespacedSchema.ensureNamespaced(dynamic2.get("Name").asString(""))) ? dynamic2.update("Base", dynamic3 -> {
                if (dynamic3.asDouble(0.0) == 20.0) {
                    mutableBoolean.setTrue();
                    return dynamic3.createDouble(40.0);
                }
                else {
                    return dynamic3;
                }
            }) : dynamic2)));
            if (mutableBoolean.isTrue()) {
                dynamic = dynamic.update("Health", dynamic1 -> dynamic1.createFloat(dynamic1.asFloat(0.0f) * 2.0f));
            }
            return dynamic;
        });
    }
}
