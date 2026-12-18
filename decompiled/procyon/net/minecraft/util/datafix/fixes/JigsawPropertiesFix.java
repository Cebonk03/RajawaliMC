// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.function.Function;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.schemas.Schema;

public class JigsawPropertiesFix extends NamedEntityFix
{
    public JigsawPropertiesFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType, "JigsawPropertiesFix", References.BLOCK_ENTITY, "minecraft:jigsaw");
    }
    
    private static Dynamic<?> fixTag(final Dynamic<?> tag) {
        final String string = tag.get("attachement_type").asString("minecraft:empty");
        final String string2 = tag.get("target_pool").asString("minecraft:empty");
        return tag.set("name", tag.createString(string)).set("target", tag.createString(string)).remove("attachement_type").set("pool", tag.createString(string2)).remove("target_pool");
    }
    
    @Override
    protected Typed<?> fix(final Typed<?> typed) {
        return (Typed<?>)typed.update((OpticFinder)DSL.remainderFinder(), (Function)JigsawPropertiesFix::fixTag);
    }
}
