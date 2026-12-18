// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;

public class WriteAndReadFix extends DataFix
{
    private final String name;
    private final DSL.TypeReference type;
    
    public WriteAndReadFix(final Schema outputSchema, final String name, final DSL.TypeReference type) {
        super(outputSchema, true);
        this.name = name;
        this.type = type;
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        return this.writeAndRead(this.name, this.getInputSchema().getType(this.type), this.getOutputSchema().getType(this.type));
    }
}
