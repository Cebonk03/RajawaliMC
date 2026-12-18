// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class DecoratedPotFieldRenameFix extends DataFix
{
    private static final String DECORATED_POT_ID = "minecraft:decorated_pot";
    
    public DecoratedPotFieldRenameFix(final Schema outputSchema) {
        super(outputSchema, true);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Type<?> choiceType = this.getInputSchema().getChoiceType(References.BLOCK_ENTITY, "minecraft:decorated_pot");
        final Type<?> choiceType2 = this.getOutputSchema().getChoiceType(References.BLOCK_ENTITY, "minecraft:decorated_pot");
        return this.convertUnchecked("DecoratedPotFieldRenameFix", choiceType, choiceType2);
    }
}
