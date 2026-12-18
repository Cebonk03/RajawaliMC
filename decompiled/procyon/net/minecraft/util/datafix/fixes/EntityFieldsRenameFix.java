// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.function.Function;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import java.util.Iterator;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.schemas.Schema;
import java.util.Map;

public class EntityFieldsRenameFix extends NamedEntityFix
{
    private final Map<String, String> renames;
    
    public EntityFieldsRenameFix(final Schema outputSchema, final String name, final String entityName, final Map<String, String> renames) {
        super(outputSchema, false, name, References.ENTITY, entityName);
        this.renames = renames;
    }
    
    public Dynamic<?> fixTag(Dynamic<?> tag) {
        for (final Map.Entry<String, String> entry : this.renames.entrySet()) {
            tag = tag.renameField(entry.getKey(), entry.getValue());
        }
        return tag;
    }
    
    @Override
    protected Typed<?> fix(final Typed<?> typed) {
        return (Typed<?>)typed.update((OpticFinder)DSL.remainderFinder(), (Function)this::fixTag);
    }
}
