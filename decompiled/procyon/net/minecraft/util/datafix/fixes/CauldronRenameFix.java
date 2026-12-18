// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import java.util.function.Function;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import java.util.Optional;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class CauldronRenameFix extends DataFix
{
    public CauldronRenameFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }
    
    private static Dynamic<?> fix(final Dynamic<?> dynamic) {
        final Optional<String> optional = dynamic.get("Name").asString().result();
        if (optional.equals(Optional.of("minecraft:cauldron"))) {
            final Dynamic<?> dynamic2 = dynamic.get("Properties").orElseEmptyMap();
            return dynamic2.get("level").asString("0").equals("0") ? dynamic.remove("Properties") : dynamic.set("Name", dynamic.createString("minecraft:water_cauldron"));
        }
        return dynamic;
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped("cauldron_rename_fix", this.getInputSchema().getType(References.BLOCK_STATE), typed -> typed.update((OpticFinder)DSL.remainderFinder(), (Function)CauldronRenameFix::fix));
    }
}
