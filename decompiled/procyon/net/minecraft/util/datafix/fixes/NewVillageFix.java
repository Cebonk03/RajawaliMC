// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import java.util.Optional;
import com.mojang.datafixers.types.Type;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.serialization.Dynamic;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.Objects;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.types.templates.CompoundList;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class NewVillageFix extends DataFix
{
    public NewVillageFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final CompoundList.CompoundListType<String, ?> compoundListType = DSL.compoundList(DSL.string(), this.getInputSchema().getType(References.STRUCTURE_FEATURE));
        final OpticFinder<? extends List<? extends Pair<String, ?>>> opticFinder = compoundListType.finder();
        return this.cap(compoundListType);
    }
    
    private <SF> TypeRewriteRule cap(final CompoundList.CompoundListType<String, SF> type) {
        final Type<?> type2 = this.getInputSchema().getType(References.CHUNK);
        final Type<?> type3 = this.getInputSchema().getType(References.STRUCTURE_FEATURE);
        final OpticFinder<?> opticFinder = type2.findField("Level");
        final OpticFinder<?> opticFinder2 = opticFinder.type().findField("Structures");
        final OpticFinder<?> opticFinder3 = opticFinder2.type().findField("Starts");
        final OpticFinder<List<Pair<String, SF>>> opticFinder4 = (OpticFinder<List<Pair<String, SF>>>)type.finder();
        return TypeRewriteRule.seq(this.fixTypeEverywhereTyped("NewVillageFix", type2, typed -> typed.updateTyped(opticFinder, typed1 -> typed1.updateTyped(opticFinder1, typed2 -> typed2.updateTyped(opticFinder2, typed3 -> typed3.update(opticFinder3, list -> list.stream().filter(pair -> !Objects.equals(pair.getFirst(), "Village")).map(pair -> pair.mapFirst(string -> string.equals("New_Village") ? "Village" : string)).collect(Collectors.toList()))).update((OpticFinder)DSL.remainderFinder(), dynamic -> dynamic.update("References", dynamic1 -> {
            final Optional<? extends Dynamic<?>> optional = dynamic1.get("New_Village").result();
            return DataFixUtils.orElse(optional.map(dynamic2 -> dynamic1.remove("New_Village").set("Village", dynamic2)), dynamic1).remove("Village");
        }))))), this.fixTypeEverywhereTyped("NewVillageStartFix", type3, typed -> typed.update((OpticFinder)DSL.remainderFinder(), dynamic -> dynamic.update("id", dynamic1 -> Objects.equals(NamespacedSchema.ensureNamespaced(dynamic1.asString("")), "minecraft:new_village") ? dynamic1.createString("minecraft:village") : dynamic1))));
    }
}
