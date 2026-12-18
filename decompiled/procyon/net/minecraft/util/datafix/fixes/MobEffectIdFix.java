// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import net.minecraft.util.Util;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import com.mojang.datafixers.util.Pair;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import java.util.stream.Stream;
import java.util.function.Function;
import java.util.Objects;
import java.util.Optional;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.schemas.Schema;
import java.util.Set;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import com.mojang.datafixers.DataFix;

public class MobEffectIdFix extends DataFix
{
    private static final Int2ObjectMap<String> ID_MAP;
    private static final Set<String> MOB_EFFECT_INSTANCE_CARRIER_ITEMS;
    
    public MobEffectIdFix(final Schema outputSchema) {
        super(outputSchema, false);
    }
    
    private static <T> Optional<Dynamic<T>> getAndConvertMobEffectId(final Dynamic<T> dynamic, final String key) {
        final Optional<Object> map = dynamic.get(key).asNumber().result().map(number -> MobEffectIdFix.ID_MAP.get(number.intValue()));
        Objects.requireNonNull(dynamic);
        return (Optional<Dynamic<T>>)map.map((Function<? super Object, ?>)dynamic::createString);
    }
    
    private static <T> Dynamic<T> updateMobEffectIdField(final Dynamic<T> oldDynamic, final String oldName, final Dynamic<T> newDynamic, final String newName) {
        final Optional<Dynamic<T>> andConvertMobEffectId = getAndConvertMobEffectId(oldDynamic, oldName);
        return newDynamic.replaceField(oldName, newName, andConvertMobEffectId);
    }
    
    private static <T> Dynamic<T> updateMobEffectIdField(final Dynamic<T> dynamic, final String oldName, final String newName) {
        return updateMobEffectIdField(dynamic, oldName, dynamic, newName);
    }
    
    private static <T> Dynamic<T> updateMobEffectInstance(Dynamic<T> dynamic) {
        dynamic = updateMobEffectIdField(dynamic, "Id", "id");
        dynamic = dynamic.renameField("Ambient", "ambient");
        dynamic = dynamic.renameField("Amplifier", "amplifier");
        dynamic = dynamic.renameField("Duration", "duration");
        dynamic = dynamic.renameField("ShowParticles", "show_particles");
        dynamic = dynamic.renameField("ShowIcon", "show_icon");
        final Optional<Dynamic<T>> optional = dynamic.get("HiddenEffect").result().map((Function<? super Dynamic<T>, ? extends Dynamic<T>>)MobEffectIdFix::updateMobEffectInstance);
        return dynamic.replaceField("HiddenEffect", "hidden_effect", optional);
    }
    
    private static <T> Dynamic<T> updateMobEffectInstanceList(final Dynamic<T> tag, final String oldName, final String newName) {
        final Optional<Dynamic<T>> optional = tag.get(oldName).asStreamOpt().result().map(stream -> tag.createList(stream.map(MobEffectIdFix::updateMobEffectInstance)));
        return tag.replaceField(oldName, newName, optional);
    }
    
    private static <T> Dynamic<T> updateSuspiciousStewEntry(final Dynamic<T> oldDynamic, Dynamic<T> newDynamic) {
        newDynamic = updateMobEffectIdField(oldDynamic, "EffectId", newDynamic, "id");
        final Optional<Dynamic<T>> optional = oldDynamic.get("EffectDuration").result();
        return newDynamic.replaceField("EffectDuration", "duration", optional);
    }
    
    private static <T> Dynamic<T> updateSuspiciousStewEntry(final Dynamic<T> suspiciousStewEntry) {
        return updateSuspiciousStewEntry(suspiciousStewEntry, suspiciousStewEntry);
    }
    
    private Typed<?> updateNamedChoice(final Typed<?> typed, final DSL.TypeReference reference, final String id, final Function<Dynamic<?>, Dynamic<?>> fixer) {
        final Type<?> choiceType = this.getInputSchema().getChoiceType(reference, id);
        final Type<?> choiceType2 = this.getOutputSchema().getChoiceType(reference, id);
        return (Typed<?>)typed.updateTyped((OpticFinder)DSL.namedChoice(id, choiceType), (Type)choiceType2, typed1 -> typed1.update((OpticFinder)DSL.remainderFinder(), fixer));
    }
    
    private TypeRewriteRule blockEntityFixer() {
        final Type<?> type = this.getInputSchema().getType(References.BLOCK_ENTITY);
        return this.fixTypeEverywhereTyped("BlockEntityMobEffectIdFix", type, typed -> this.updateNamedChoice((Typed<?>)typed, References.BLOCK_ENTITY, "minecraft:beacon", dynamic -> {
            dynamic = updateMobEffectIdField(dynamic, "Primary", "primary_effect");
            return updateMobEffectIdField(dynamic, "Secondary", "secondary_effect");
        }));
    }
    
    private static <T> Dynamic<T> fixMooshroomTag(Dynamic<T> mooshroomTag) {
        final Dynamic<T> dynamic = mooshroomTag.emptyMap();
        final Dynamic<T> dynamic2 = updateSuspiciousStewEntry(mooshroomTag, dynamic);
        if (!dynamic2.equals(dynamic)) {
            mooshroomTag = mooshroomTag.set("stew_effects", mooshroomTag.createList(Stream.of(dynamic2)));
        }
        return mooshroomTag.remove("EffectId").remove("EffectDuration");
    }
    
    private static <T> Dynamic<T> fixArrowTag(final Dynamic<T> arrowTag) {
        return updateMobEffectInstanceList(arrowTag, "CustomPotionEffects", "custom_potion_effects");
    }
    
    private static <T> Dynamic<T> fixAreaEffectCloudTag(final Dynamic<T> areaEffectCloudTag) {
        return updateMobEffectInstanceList(areaEffectCloudTag, "Effects", "effects");
    }
    
    private static Dynamic<?> updateLivingEntityTag(final Dynamic<?> livingEntityTag) {
        return updateMobEffectInstanceList(livingEntityTag, "ActiveEffects", "active_effects");
    }
    
    private TypeRewriteRule entityFixer() {
        final Type<?> type = this.getInputSchema().getType(References.ENTITY);
        return this.fixTypeEverywhereTyped("EntityMobEffectIdFix", type, typed -> {
            typed = this.updateNamedChoice((Typed<?>)typed, References.ENTITY, "minecraft:mooshroom", MobEffectIdFix::fixMooshroomTag);
            typed = this.updateNamedChoice((Typed<?>)typed, References.ENTITY, "minecraft:arrow", MobEffectIdFix::fixArrowTag);
            typed = this.updateNamedChoice((Typed<?>)typed, References.ENTITY, "minecraft:area_effect_cloud", MobEffectIdFix::fixAreaEffectCloudTag);
            return typed.update((OpticFinder)DSL.remainderFinder(), (Function)MobEffectIdFix::updateLivingEntityTag);
        });
    }
    
    private TypeRewriteRule playerFixer() {
        final Type<?> type = this.getInputSchema().getType(References.PLAYER);
        return this.fixTypeEverywhereTyped("PlayerMobEffectIdFix", type, typed -> typed.update((OpticFinder)DSL.remainderFinder(), (Function)MobEffectIdFix::updateLivingEntityTag));
    }
    
    private static <T> Dynamic<T> fixSuspiciousStewTag(final Dynamic<T> suspiciousStewTag) {
        final Optional<Dynamic<T>> optional = suspiciousStewTag.get("Effects").asStreamOpt().result().map(stream -> suspiciousStewTag.createList(stream.map(MobEffectIdFix::updateSuspiciousStewEntry)));
        return suspiciousStewTag.replaceField("Effects", "effects", optional);
    }
    
    private TypeRewriteRule itemStackFixer() {
        final OpticFinder<Pair<String, String>> opticFinder = DSL.fieldFinder("id", DSL.named(References.ITEM_NAME.typeName(), NamespacedSchema.namespacedString()));
        final Type<?> type = this.getInputSchema().getType(References.ITEM_STACK);
        final OpticFinder<?> opticFinder2 = type.findField("tag");
        return this.fixTypeEverywhereTyped("ItemStackMobEffectIdFix", type, typed -> {
            final Optional<Pair<String, String>> optional = typed.getOptional(opticFinder);
            if (optional.isPresent()) {
                final String string = (String)optional.get().getSecond();
                if (string.equals("minecraft:suspicious_stew")) {
                    return typed.updateTyped(opticFinder1, typed1 -> typed1.update((OpticFinder)DSL.remainderFinder(), (Function)MobEffectIdFix::fixSuspiciousStewTag));
                }
                else if (MobEffectIdFix.MOB_EFFECT_INSTANCE_CARRIER_ITEMS.contains(string)) {
                    return typed.updateTyped(opticFinder1, typed1 -> typed1.update((OpticFinder)DSL.remainderFinder(), dynamic -> updateMobEffectInstanceList((Dynamic<Object>)dynamic, "CustomPotionEffects", "custom_potion_effects")));
                }
            }
            return typed;
        });
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        return TypeRewriteRule.seq(this.blockEntityFixer(), new TypeRewriteRule[] { this.entityFixer(), this.playerFixer(), this.itemStackFixer() });
    }
    
    static {
        ID_MAP = Util.make(new Int2ObjectOpenHashMap(), map -> {
            map.put(1, "minecraft:speed");
            map.put(2, "minecraft:slowness");
            map.put(3, "minecraft:haste");
            map.put(4, "minecraft:mining_fatigue");
            map.put(5, "minecraft:strength");
            map.put(6, "minecraft:instant_health");
            map.put(7, "minecraft:instant_damage");
            map.put(8, "minecraft:jump_boost");
            map.put(9, "minecraft:nausea");
            map.put(10, "minecraft:regeneration");
            map.put(11, "minecraft:resistance");
            map.put(12, "minecraft:fire_resistance");
            map.put(13, "minecraft:water_breathing");
            map.put(14, "minecraft:invisibility");
            map.put(15, "minecraft:blindness");
            map.put(16, "minecraft:night_vision");
            map.put(17, "minecraft:hunger");
            map.put(18, "minecraft:weakness");
            map.put(19, "minecraft:poison");
            map.put(20, "minecraft:wither");
            map.put(21, "minecraft:health_boost");
            map.put(22, "minecraft:absorption");
            map.put(23, "minecraft:saturation");
            map.put(24, "minecraft:glowing");
            map.put(25, "minecraft:levitation");
            map.put(26, "minecraft:luck");
            map.put(27, "minecraft:unluck");
            map.put(28, "minecraft:slow_falling");
            map.put(29, "minecraft:conduit_power");
            map.put(30, "minecraft:dolphins_grace");
            map.put(31, "minecraft:bad_omen");
            map.put(32, "minecraft:hero_of_the_village");
            map.put(33, "minecraft:darkness");
            return;
        });
        MOB_EFFECT_INSTANCE_CARRIER_ITEMS = Set.of("minecraft:potion", "minecraft:splash_potion", "minecraft:lingering_potion", "minecraft:tipped_arrow");
    }
}
