// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.types.Type;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;

public class NamedEntityConvertUncheckedFix extends NamedEntityFix
{
    public NamedEntityConvertUncheckedFix(final Schema outputSchema, final String name, final DSL.TypeReference type, final String entityName) {
        super(outputSchema, true, name, type, entityName);
    }
    
    @Override
    protected Typed<?> fix(final Typed<?> typed) {
        final Type<?> choiceType = this.getOutputSchema().getChoiceType(super.type, super.entityName);
        return ExtraDataFixUtils.cast(choiceType, typed);
    }
}
