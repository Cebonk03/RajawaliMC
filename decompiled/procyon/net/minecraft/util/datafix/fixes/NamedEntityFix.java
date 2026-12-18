// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import com.mojang.datafixers.OpticFinder;
import java.util.function.Function;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;

public abstract class NamedEntityFix extends DataFix
{
    private final String name;
    protected final String entityName;
    protected final DSL.TypeReference type;
    
    public NamedEntityFix(final Schema outputSchema, final boolean changesType, final String name, final DSL.TypeReference type, final String entityName) {
        super(outputSchema, changesType);
        this.name = name;
        this.type = type;
        this.entityName = entityName;
    }
    
    public TypeRewriteRule makeRule() {
        final OpticFinder<?> opticFinder = DSL.namedChoice(this.entityName, this.getInputSchema().getChoiceType(this.type, this.entityName));
        return this.fixTypeEverywhereTyped(this.name, this.getInputSchema().getType(this.type), this.getOutputSchema().getType(this.type), typed -> typed.updateTyped(opticFinder, (Type)this.getOutputSchema().getChoiceType(this.type, this.entityName), (Function)this::fix));
    }
    
    protected abstract Typed<?> fix(final Typed<?> p0);
}
