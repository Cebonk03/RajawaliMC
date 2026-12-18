// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import com.mojang.datafixers.OpticFinder;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.TaggedChoice;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.Map;
import com.mojang.datafixers.DataFix;

public class StatsRenameFix extends DataFix
{
    private final String name;
    private final Map<String, String> renames;
    
    public StatsRenameFix(final Schema outputSchema, final String name, final Map<String, String> renames) {
        super(outputSchema, false);
        this.name = name;
        this.renames = renames;
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        return TypeRewriteRule.seq(this.createStatRule(), this.createCriteriaRule());
    }
    
    private TypeRewriteRule createCriteriaRule() {
        final Type<?> type = this.getOutputSchema().getType(References.OBJECTIVE);
        final Type<?> type2 = this.getInputSchema().getType(References.OBJECTIVE);
        final OpticFinder<?> opticFinder = type2.findField("CriteriaType");
        final TaggedChoice.TaggedChoiceType<?> taggedChoiceType = opticFinder.type().findChoiceType("type", -1).orElseThrow(() -> new IllegalStateException("Can't find choice type for criteria"));
        final Type<?> type3 = taggedChoiceType.types().get("minecraft:custom");
        if (type3 == null) {
            throw new IllegalStateException("Failed to find custom criterion type variant");
        }
        final OpticFinder<?> opticFinder2 = DSL.namedChoice("minecraft:custom", type3);
        final OpticFinder<String> opticFinder3 = DSL.fieldFinder("id", NamespacedSchema.namespacedString());
        return this.fixTypeEverywhereTyped(this.name, type2, type, typed -> typed.updateTyped(opticFinder, typed1 -> typed1.updateTyped(opticFinder1, typed2 -> typed2.update(opticFinder2, string -> this.renames.getOrDefault(string, string)))));
    }
    
    private TypeRewriteRule createStatRule() {
        final Type<?> type = this.getOutputSchema().getType(References.STATS);
        final Type<?> type2 = this.getInputSchema().getType(References.STATS);
        final OpticFinder<?> opticFinder = type2.findField("stats");
        final OpticFinder<?> opticFinder2 = opticFinder.type().findField("minecraft:custom");
        final OpticFinder<String> opticFinder3 = NamespacedSchema.namespacedString().finder();
        return this.fixTypeEverywhereTyped(this.name, type2, type, typed -> typed.updateTyped(opticFinder, typed1 -> typed1.updateTyped(opticFinder1, typed2 -> typed2.update(opticFinder2, string -> this.renames.getOrDefault(string, string)))));
    }
}
