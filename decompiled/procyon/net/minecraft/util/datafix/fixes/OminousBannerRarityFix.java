// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.Optional;
import com.mojang.serialization.Dynamic;
import net.minecraft.util.datafix.LegacyComponentDataFixUtils;
import com.mojang.datafixers.types.templates.TaggedChoice;
import java.util.function.Function;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.DSL;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class OminousBannerRarityFix extends DataFix
{
    public OminousBannerRarityFix(final Schema outputSchema) {
        super(outputSchema, false);
    }
    
    public TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.BLOCK_ENTITY);
        final Type<?> type2 = this.getInputSchema().getType(References.ITEM_STACK);
        final TaggedChoice.TaggedChoiceType<?> taggedChoiceType = this.getInputSchema().findChoiceType(References.BLOCK_ENTITY);
        final OpticFinder<Pair<String, String>> opticFinder = DSL.fieldFinder("id", DSL.named(References.ITEM_NAME.typeName(), NamespacedSchema.namespacedString()));
        final OpticFinder<?> opticFinder2 = type.findField("components");
        final OpticFinder<?> opticFinder3 = type2.findField("components");
        final OpticFinder<?> opticFinder4 = opticFinder2.type().findField("minecraft:item_name");
        final OpticFinder<Pair<String, String>> opticFinder5 = DSL.typeFinder(this.getInputSchema().getType(References.TEXT_COMPONENT));
        return TypeRewriteRule.seq(this.fixTypeEverywhereTyped("Ominous Banner block entity common rarity to uncommon rarity fix", type, typed -> {
            final Object first = ((Pair)typed.get((OpticFinder)taggedChoiceType.finder())).getFirst();
            return first.equals("minecraft:banner") ? this.fix((Typed<?>)typed, opticFinder1, opticFinder3, opticFinder4) : typed;
        }), this.fixTypeEverywhereTyped("Ominous Banner item stack common rarity to uncommon rarity fix", type2, typed -> {
            final String string = typed.getOptional(opticFinder).map(Pair::getSecond).orElse("");
            return string.equals("minecraft:white_banner") ? this.fix((Typed<?>)typed, opticFinder2, opticFinder3, opticFinder4) : typed;
        }));
    }
    
    private Typed<?> fix(final Typed<?> data, final OpticFinder<?> componentField, final OpticFinder<?> itemNameField, final OpticFinder<Pair<String, String>> textComponentField) {
        return (Typed<?>)data.updateTyped((OpticFinder)componentField, typed -> {
            final boolean isPresent = typed.getOptionalTyped(itemNameField).flatMap(typed1 -> typed1.getOptional(textComponentField)).map(Pair::getSecond).flatMap(LegacyComponentDataFixUtils::extractTranslationString).filter(string -> string.equals("block.minecraft.ominous_banner")).isPresent();
            return isPresent ? typed.updateTyped(itemNameField, typed1 -> typed1.set(textComponentField, (Object)Pair.of(References.TEXT_COMPONENT.typeName(), LegacyComponentDataFixUtils.createTranslatableComponentJson("block.minecraft.ominous_banner")))).update((OpticFinder)DSL.remainderFinder(), dynamic -> dynamic.set("minecraft:rarity", dynamic.createString("uncommon"))) : typed;
        });
    }
}
