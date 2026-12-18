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

public class EntityArmorStandSilentFix extends NamedEntityFix
{
    public EntityArmorStandSilentFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType, "EntityArmorStandSilentFix", References.ENTITY, "ArmorStand");
    }
    
    public Dynamic<?> fixTag(final Dynamic<?> tag) {
        return (tag.get("Silent").asBoolean(false) && !tag.get("Marker").asBoolean(false)) ? tag.remove("Silent") : tag;
    }
    
    @Override
    protected Typed<?> fix(final Typed<?> typed) {
        return (Typed<?>)typed.update((OpticFinder)DSL.remainderFinder(), (Function)this::fixTag);
    }
}
