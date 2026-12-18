// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import com.mojang.datafixers.OpticFinder;
import java.util.function.Function;
import net.minecraft.util.datafix.LegacyComponentDataFixUtils;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;

public class ScoreboardDisplayNameFix extends DataFix
{
    private final String name;
    private final DSL.TypeReference type;
    
    public ScoreboardDisplayNameFix(final Schema outputSchema, final String name, final DSL.TypeReference type) {
        super(outputSchema, false);
        this.name = name;
        this.type = type;
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(this.type);
        final OpticFinder<?> opticFinder = type.findField("DisplayName");
        final OpticFinder<Pair<String, String>> opticFinder2 = DSL.typeFinder(this.getInputSchema().getType(References.TEXT_COMPONENT));
        return this.fixTypeEverywhereTyped(this.name, type, typed -> typed.updateTyped(opticFinder, typed1 -> typed1.update(opticFinder1, pair -> pair.mapSecond(LegacyComponentDataFixUtils::createTextComponentJson))));
    }
}
