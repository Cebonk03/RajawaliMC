// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.OpticFinder;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.function.Function;
import com.mojang.datafixers.DataFix;

public class AdvancementsRenameFix extends DataFix
{
    private final String name;
    private final Function<String, String> renamer;
    
    public AdvancementsRenameFix(final Schema outputSchema, final boolean changesType, final String name, final Function<String, String> renamer) {
        super(outputSchema, changesType);
        this.name = name;
        this.renamer = renamer;
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped(this.name, this.getInputSchema().getType(References.ADVANCEMENTS), typed -> typed.update((OpticFinder)DSL.remainderFinder(), dynamic -> dynamic.updateMapValues(pair -> {
            final String string = pair.getFirst().asString("");
            return pair.mapFirst(dynamic1 -> dynamic.createString(this.renamer.apply(string)));
        })));
    }
}
