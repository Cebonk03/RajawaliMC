// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.serialization.Dynamic;
import com.mojang.serialization.OptionalDynamic;
import net.minecraft.util.Util;
import net.minecraft.util.datafix.LegacyComponentDataFixUtils;
import java.util.function.Predicate;
import java.util.Objects;
import com.mojang.datafixers.Typed;
import java.util.Optional;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.types.Type;
import java.util.function.Function;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.DSL;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.Set;
import com.mojang.datafixers.DataFix;

public class ItemStackCustomNameToOverrideComponentFix extends DataFix
{
    private static final Set<String> MAP_NAMES;
    
    public ItemStackCustomNameToOverrideComponentFix(final Schema outputSchema) {
        super(outputSchema, false);
    }
    
    public final TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.ITEM_STACK);
        final OpticFinder<Pair<String, String>> opticFinder = DSL.fieldFinder("id", DSL.named(References.ITEM_NAME.typeName(), NamespacedSchema.namespacedString()));
        final OpticFinder<?> opticFinder2 = type.findField("components");
        return this.fixTypeEverywhereTyped("ItemStack custom_name to item_name component fix", type, typed -> {
            final Optional<Pair<String, String>> optional = typed.getOptional(opticFinder);
            final Optional<String> optional2 = optional.map((Function<? super Pair<String, String>, ? extends String>)Pair::getSecond);
            if (optional2.filter(string -> string.equals("minecraft:white_banner")).isPresent()) {
                return typed.updateTyped(opticFinder1, (Function)ItemStackCustomNameToOverrideComponentFix::fixBanner);
            }
            else {
                return optional2.filter(string -> string.equals("minecraft:filled_map")).isPresent() ? typed.updateTyped(opticFinder1, (Function)ItemStackCustomNameToOverrideComponentFix::fixMap) : typed;
            }
        });
    }
    
    private static <T> Typed<T> fixMap(final Typed<T> data) {
        final Set<String> map_NAMES = ItemStackCustomNameToOverrideComponentFix.MAP_NAMES;
        Objects.requireNonNull(map_NAMES);
        return fixCustomName(data, (Predicate<String>)map_NAMES::contains);
    }
    
    private static <T> Typed<T> fixBanner(final Typed<T> data) {
        return fixCustomName(data, name -> name.equals("block.minecraft.ominous_banner"));
    }
    
    private static <T> Typed<T> fixCustomName(final Typed<T> data, final Predicate<String> namePredicate) {
        return Util.writeAndReadTypedOrThrow(data, (Type<T>)data.getType(), dynamic -> {
            final OptionalDynamic<?> optionalDynamic = dynamic.get("minecraft:custom_name");
            final Optional<String> optional = optionalDynamic.asString().result().flatMap((Function<? super String, ? extends Optional<? extends String>>)LegacyComponentDataFixUtils::extractTranslationString).filter(namePredicate);
            return optional.isPresent() ? dynamic.renameField("minecraft:custom_name", "minecraft:item_name") : dynamic;
        });
    }
    
    static {
        MAP_NAMES = Set.of(new String[] { "filled_map.buried_treasure", "filled_map.explorer_jungle", "filled_map.explorer_swamp", "filled_map.mansion", "filled_map.monument", "filled_map.trial_chambers", "filled_map.village_desert", "filled_map.village_plains", "filled_map.village_savanna", "filled_map.village_snowy", "filled_map.village_taiga" });
    }
}
