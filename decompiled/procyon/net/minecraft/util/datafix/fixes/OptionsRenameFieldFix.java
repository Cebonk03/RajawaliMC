// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class OptionsRenameFieldFix extends DataFix
{
    private final String fixName;
    private final String fieldFrom;
    private final String fieldTo;
    
    public OptionsRenameFieldFix(final Schema outputSchema, final boolean changesType, final String fixName, final String fieldFrom, final String fieldTo) {
        super(outputSchema, changesType);
        this.fixName = fixName;
        this.fieldFrom = fieldFrom;
        this.fieldTo = fieldTo;
    }
    
    public TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped(this.fixName, this.getInputSchema().getType(References.OPTIONS), typed -> typed.update((OpticFinder)DSL.remainderFinder(), dynamic -> dynamic.renameField(this.fieldFrom, this.fieldTo)));
    }
}
