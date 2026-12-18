// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.serialization.OptionalDynamic;
import net.minecraft.util.Util;
import java.util.Optional;
import com.mojang.datafixers.DataFixUtils;
import java.util.function.UnaryOperator;
import com.mojang.serialization.DynamicLike;
import java.util.Iterator;
import java.util.Map;
import java.util.stream.Stream;
import java.util.function.Function;
import com.mojang.serialization.Dynamic;
import java.util.Objects;
import java.util.Set;
import com.mojang.datafixers.DSL;
import java.util.HashSet;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.List;
import com.mojang.datafixers.DataFix;

public class TooltipDisplayComponentFix extends DataFix
{
    private static final List<String> CONVERTED_ADDITIONAL_TOOLTIP_TYPES;
    
    public TooltipDisplayComponentFix(final Schema outputSchema) {
        super(outputSchema, true);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.DATA_COMPONENTS);
        final Type<?> type2 = this.getOutputSchema().getType(References.DATA_COMPONENTS);
        final OpticFinder<?> opticFinder = type.findField("minecraft:can_place_on");
        final OpticFinder<?> opticFinder2 = type.findField("minecraft:can_break");
        final Type<?> type3 = type2.findFieldType("minecraft:can_place_on");
        final Type<?> type4 = type2.findFieldType("minecraft:can_break");
        return this.fixTypeEverywhereTyped("TooltipDisplayComponentFix", type, type2, data -> fix((Typed<?>)data, opticFinder, opticFinder1, type2, type3));
    }
    
    private static Typed<?> fix(Typed<?> data, final OpticFinder<?> canPlaceOnOptic, final OpticFinder<?> canBreakOptic, final Type<?> canPlaceOnType, final Type<?> canBreakType) {
        final Set<String> set = new HashSet<String>();
        data = fixAdventureModePredicate(data, canPlaceOnOptic, canPlaceOnType, "minecraft:can_place_on", set);
        data = fixAdventureModePredicate(data, canBreakOptic, canBreakType, "minecraft:can_break", set);
        return (Typed<?>)data.update((OpticFinder)DSL.remainderFinder(), dynamic -> {
            dynamic = fixSimpleComponent(dynamic, "minecraft:trim", set);
            dynamic = fixSimpleComponent(dynamic, "minecraft:unbreakable", set);
            dynamic = fixComponentAndUnwrap(dynamic, "minecraft:dyed_color", "rgb", set);
            dynamic = fixComponentAndUnwrap(dynamic, "minecraft:attribute_modifiers", "modifiers", set);
            dynamic = fixComponentAndUnwrap(dynamic, "minecraft:enchantments", "levels", set);
            dynamic = fixComponentAndUnwrap(dynamic, "minecraft:stored_enchantments", "levels", set);
            dynamic = fixComponentAndUnwrap(dynamic, "minecraft:jukebox_playable", "song", set);
            final boolean isPresent = dynamic.get("minecraft:hide_tooltip").result().isPresent();
            dynamic = dynamic.remove("minecraft:hide_tooltip");
            final boolean isPresent2 = dynamic.get("minecraft:hide_additional_tooltip").result().isPresent();
            dynamic = dynamic.remove("minecraft:hide_additional_tooltip");
            if (isPresent2) {
                TooltipDisplayComponentFix.CONVERTED_ADDITIONAL_TOOLTIP_TYPES.iterator();
                final Iterator iterator;
                while (iterator.hasNext()) {
                    final String string = iterator.next();
                    if (dynamic.get(string).result().isPresent()) {
                        set.add(string);
                    }
                }
            }
            Dynamic<?> set2;
            if (set.isEmpty() && !isPresent) {
                set2 = dynamic;
            }
            else {
                dynamic.createString("hide_tooltip");
                dynamic.createBoolean(isPresent);
                dynamic.createString("hidden_components");
                set.stream();
                final DynamicLike obj;
                Objects.requireNonNull(obj);
                final Dynamic<Object> dynamic2;
                final String key;
                final DynamicLike<Object> dynamicLike;
                final Dynamic<?> k1;
                final Dynamic<?> v1;
                final Dynamic<?> k2;
                final DynamicLike<Object> dynamicLike2;
                final Stream stream;
                set2 = dynamic2.set(key, dynamicLike.createMap(Map.of(k1, v1, k2, dynamicLike2.createList(stream.map(obj::createString)))));
            }
            return set2;
        });
    }
    
    private static Dynamic<?> fixSimpleComponent(final Dynamic<?> data, final String name, final Set<String> processedComponents) {
        return fixRemainderComponent(data, name, processedComponents, UnaryOperator.identity());
    }
    
    private static Dynamic<?> fixComponentAndUnwrap(final Dynamic<?> data, final String name, final String innerFieldName, final Set<String> processedComponents) {
        return fixRemainderComponent(data, name, processedComponents, dynamic -> DataFixUtils.orElse(dynamic.get(innerFieldName).result(), dynamic));
    }
    
    private static Dynamic<?> fixRemainderComponent(final Dynamic<?> data, final String name, final Set<String> processedComponents, final UnaryOperator<Dynamic<?>> unwrapper) {
        return data.update(name, dynamic -> {
            final boolean _boolean = dynamic.get("show_in_tooltip").asBoolean(true);
            if (!_boolean) {
                processedComponents.add(name);
            }
            return (Object)unwrapper.apply(dynamic.remove("show_in_tooltip"));
        });
    }
    
    private static Typed<?> fixAdventureModePredicate(final Typed<?> data, final OpticFinder<?> optic, final Type<?> type, final String name, final Set<String> processedComponents) {
        return (Typed<?>)data.updateTyped((OpticFinder)optic, (Type)type, typed -> Util.writeAndReadTypedOrThrow((com.mojang.datafixers.Typed<Object>)typed, (Type<Object>)type, dynamic -> {
            final OptionalDynamic<?> optionalDynamic = dynamic.get("predicates");
            if (optionalDynamic.result().isEmpty()) {
                return dynamic;
            }
            else {
                final boolean _boolean = dynamic.get("show_in_tooltip").asBoolean(true);
                if (!_boolean) {
                    processedComponents.add(name);
                }
                return (Dynamic)optionalDynamic.result().get();
            }
        }));
    }
    
    static {
        CONVERTED_ADDITIONAL_TOOLTIP_TYPES = List.of(new String[] { "minecraft:banner_patterns", "minecraft:bees", "minecraft:block_entity_data", "minecraft:block_state", "minecraft:bundle_contents", "minecraft:charged_projectiles", "minecraft:container", "minecraft:container_loot", "minecraft:firework_explosion", "minecraft:fireworks", "minecraft:instrument", "minecraft:map_id", "minecraft:painting/variant", "minecraft:pot_decorations", "minecraft:potion_contents", "minecraft:tropical_fish/pattern", "minecraft:written_book_content" });
    }
}
