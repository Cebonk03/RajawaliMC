// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.OpticFinder;
import java.util.Optional;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import java.util.Map;

public class VariantRenameFix extends NamedEntityFix
{
    private final Map<String, String> renames;
    
    public VariantRenameFix(final Schema outputSchema, final String name, final DSL.TypeReference type, final String entityName, final Map<String, String> renames) {
        super(outputSchema, false, name, type, entityName);
        this.renames = renames;
    }
    
    @Override
    protected Typed<?> fix(final Typed<?> typed) {
        return (Typed<?>)typed.update((OpticFinder)DSL.remainderFinder(), dynamic -> dynamic.update("variant", dynamic1 -> DataFixUtils.orElse(dynamic1.asString().map(string -> dynamic1.createString(this.renames.getOrDefault(string, string))).result(), dynamic1)));
    }
}
