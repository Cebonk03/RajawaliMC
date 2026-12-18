// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import net.minecraft.util.Util;
import com.mojang.serialization.Dynamic;
import java.util.Map;
import java.util.Optional;
import net.minecraft.util.datafix.LegacyComponentDataFixUtils;
import java.util.function.Function;
import com.mojang.datafixers.types.templates.TaggedChoice;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class BannerEntityCustomNameToOverrideComponentFix extends DataFix
{
    public BannerEntityCustomNameToOverrideComponentFix(final Schema outputSchema) {
        super(outputSchema, false);
    }
    
    public TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.BLOCK_ENTITY);
        final TaggedChoice.TaggedChoiceType<?> taggedChoiceType = this.getInputSchema().findChoiceType(References.BLOCK_ENTITY);
        final OpticFinder<?> opticFinder = type.findField("CustomName");
        final OpticFinder<Pair<String, String>> opticFinder2 = DSL.typeFinder(this.getInputSchema().getType(References.TEXT_COMPONENT));
        return this.fixTypeEverywhereTyped("Banner entity custom_name to item_name component fix", type, typed -> {
            final Object first = ((Pair)typed.get((OpticFinder)taggedChoiceType.finder())).getFirst();
            return first.equals("minecraft:banner") ? this.fix((Typed<?>)typed, opticFinder1, opticFinder) : typed;
        });
    }
    
    private Typed<?> fix(final Typed<?> data, final OpticFinder<Pair<String, String>> textComponentTypeOptic, final OpticFinder<?> customNameOptic) {
        final Optional<String> optional = data.getOptionalTyped((OpticFinder)customNameOptic).flatMap(typed -> typed.getOptional(textComponentTypeOptic).map(Pair::getSecond));
        final boolean isPresent = optional.flatMap((Function<? super String, ? extends Optional<?>>)LegacyComponentDataFixUtils::extractTranslationString).filter(string -> string.equals("block.minecraft.ominous_banner")).isPresent();
        return isPresent ? Util.writeAndReadTypedOrThrow(data, (Type<Object>)data.getType(), dynamic -> {
            final Dynamic<?> dynamic2 = dynamic.createMap(Map.of(dynamic.createString("minecraft:item_name"), dynamic.createString(optional.get()), dynamic.createString("minecraft:hide_additional_tooltip"), dynamic.emptyMap()));
            return dynamic.set("components", dynamic2).remove("CustomName");
        }) : data;
    }
}
