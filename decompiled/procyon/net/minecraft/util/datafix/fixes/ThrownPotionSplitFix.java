// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.Optional;
import java.util.function.Function;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.types.Type;
import com.google.common.base.Suppliers;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import com.mojang.datafixers.schemas.Schema;
import java.util.function.Supplier;

public class ThrownPotionSplitFix extends EntityRenameFix
{
    private final Supplier<ItemIdFinder> itemIdFinder;
    
    public ThrownPotionSplitFix(final Schema outputSchema) {
        super("ThrownPotionSplitFix", outputSchema, true);
        this.itemIdFinder = Suppliers.memoize(() -> {
            final Type<?> choiceType = this.getInputSchema().getChoiceType(References.ENTITY, "minecraft:potion");
            final Type<?> type = ExtraDataFixUtils.patchSubType(choiceType, this.getInputSchema().getType(References.ENTITY), this.getOutputSchema().getType(References.ENTITY));
            final OpticFinder opticFinder = type.findField("Item");
            final OpticFinder<Pair<String, String>> opticFinder2 = DSL.fieldFinder("id", DSL.named(References.ITEM_NAME.typeName(), NamespacedSchema.namespacedString()));
            return new ItemIdFinder(opticFinder, opticFinder2);
        });
    }
    
    @Override
    protected Pair<String, Typed<?>> fix(final String entityName, final Typed<?> typed) {
        if (!entityName.equals("minecraft:potion")) {
            return Pair.of(entityName, typed);
        }
        final String itemId = this.itemIdFinder.get().getItemId(typed);
        return "minecraft:lingering_potion".equals(itemId) ? Pair.of("minecraft:lingering_potion", typed) : Pair.of("minecraft:splash_potion", typed);
    }
    
    record ItemIdFinder(OpticFinder<?> itemFinder, OpticFinder<Pair<String, String>> itemIdFinder) {
        public String getItemId(final Typed<?> data) {
            return data.getOptionalTyped((OpticFinder)this.itemFinder).flatMap(typed -> typed.getOptional((OpticFinder)this.itemIdFinder)).map((Function<? super Object, ?>)Pair::getSecond).map((Function<? super Object, ? extends String>)NamespacedSchema::ensureNamespaced).orElse("");
        }
    }
}
