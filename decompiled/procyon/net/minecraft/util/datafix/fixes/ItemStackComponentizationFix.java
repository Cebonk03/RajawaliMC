// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.DynamicOps;
import java.util.function.UnaryOperator;
import com.mojang.datafixers.TypeRewriteRule;
import java.util.ArrayList;
import net.minecraft.util.Mth;
import java.util.Iterator;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import com.mojang.serialization.OptionalDynamic;
import java.util.function.Predicate;
import net.minecraft.util.datafix.LegacyComponentDataFixUtils;
import com.mojang.datafixers.DataFixUtils;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import com.mojang.datafixers.util.Pair;
import java.util.function.Function;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.schemas.Schema;
import com.google.common.base.Splitter;
import java.util.List;
import java.util.Set;
import com.mojang.datafixers.DataFix;

public class ItemStackComponentizationFix extends DataFix
{
    private static final int HIDE_ENCHANTMENTS = 1;
    private static final int HIDE_MODIFIERS = 2;
    private static final int HIDE_UNBREAKABLE = 4;
    private static final int HIDE_CAN_DESTROY = 8;
    private static final int HIDE_CAN_PLACE = 16;
    private static final int HIDE_ADDITIONAL = 32;
    private static final int HIDE_DYE = 64;
    private static final int HIDE_UPGRADES = 128;
    private static final Set<String> POTION_HOLDER_IDS;
    private static final Set<String> BUCKETED_MOB_IDS;
    private static final List<String> BUCKETED_MOB_TAGS;
    private static final Set<String> BOOLEAN_BLOCK_STATE_PROPERTIES;
    private static final Splitter PROPERTY_SPLITTER;
    
    public ItemStackComponentizationFix(final Schema outputSchema) {
        super(outputSchema, true);
    }
    
    private static void fixItemStack(final ItemStackData itemStackData, final Dynamic<?> tag) {
        final int _int = itemStackData.removeTag("HideFlags").asInt(0);
        itemStackData.moveTagToComponent("Damage", "minecraft:damage", tag.createInt(0));
        itemStackData.moveTagToComponent("RepairCost", "minecraft:repair_cost", tag.createInt(0));
        itemStackData.moveTagToComponent("CustomModelData", "minecraft:custom_model_data");
        Dynamic<?> dynamic2 = null;
        itemStackData.removeTag("BlockStateTag").result().ifPresent(dynamic2 -> itemStackData.setComponent("minecraft:block_state", fixBlockStateTag(dynamic2)));
        itemStackData.moveTagToComponent("EntityTag", "minecraft:entity_data");
        itemStackData.fixSubTag("BlockEntityTag", false, dynamic2 -> {
            final String string = NamespacedSchema.ensureNamespaced(dynamic2.get("id").asString(""));
            dynamic2 = fixBlockEntityTag(itemStackData, (Dynamic<Object>)dynamic2, string);
            final Dynamic<?> dynamic3 = dynamic2.remove("id");
            return dynamic3.equals(dynamic2.emptyMap()) ? dynamic3 : dynamic2;
        });
        itemStackData.moveTagToComponent("BlockEntityTag", "minecraft:block_entity_data");
        if (itemStackData.removeTag("Unbreakable").asBoolean(false)) {
            Dynamic<?> dynamic = tag.emptyMap();
            if ((_int & 0x4) != 0x0) {
                dynamic = dynamic.set("show_in_tooltip", tag.createBoolean(false));
            }
            itemStackData.setComponent("minecraft:unbreakable", dynamic);
        }
        fixEnchantments(itemStackData, tag, "Enchantments", "minecraft:enchantments", (_int & 0x1) != 0x0);
        if (itemStackData.is("minecraft:enchanted_book")) {
            fixEnchantments(itemStackData, tag, "StoredEnchantments", "minecraft:stored_enchantments", (_int & 0x20) != 0x0);
        }
        itemStackData.fixSubTag("display", false, dynamic2 -> fixDisplay(itemStackData, dynamic2, _int));
        fixAdventureModeChecks(itemStackData, tag, _int);
        fixAttributeModifiers(itemStackData, tag, _int);
        final Optional<? extends Dynamic<?>> optional = itemStackData.removeTag("Trim").result();
        if (optional.isPresent()) {
            dynamic2 = (Dynamic)optional.get();
            if ((_int & 0x80) != 0x0) {
                dynamic2 = dynamic2.set("show_in_tooltip", dynamic2.createBoolean(false));
            }
            itemStackData.setComponent("minecraft:trim", dynamic2);
        }
        if ((_int & 0x20) != 0x0) {
            itemStackData.setComponent("minecraft:hide_additional_tooltip", tag.emptyMap());
        }
        if (itemStackData.is("minecraft:crossbow")) {
            itemStackData.removeTag("Charged");
            itemStackData.moveTagToComponent("ChargedProjectiles", "minecraft:charged_projectiles", tag.createList(Stream.empty()));
        }
        if (itemStackData.is("minecraft:bundle")) {
            itemStackData.moveTagToComponent("Items", "minecraft:bundle_contents", tag.createList(Stream.empty()));
        }
        if (itemStackData.is("minecraft:filled_map")) {
            itemStackData.moveTagToComponent("map", "minecraft:map_id");
            final Map<? extends Dynamic<?>, ? extends Dynamic<?>> map = itemStackData.removeTag("Decorations").asStream().map((Function<? super Dynamic<Object>, ?>)ItemStackComponentizationFix::fixMapDecoration).collect((Collector<? super Object, ?, Map<? extends Dynamic<?>, ? extends Dynamic<?>>>)Collectors.toMap((Function<? super Object, ? extends Dynamic<?>>)Pair::getFirst, (Function<? super Object, ?>)Pair::getSecond, (dynamic2, dynamic3) -> dynamic2));
            if (!map.isEmpty()) {
                itemStackData.setComponent("minecraft:map_decorations", tag.createMap(map));
            }
        }
        if (itemStackData.is(ItemStackComponentizationFix.POTION_HOLDER_IDS)) {
            fixPotionContents(itemStackData, tag);
        }
        if (itemStackData.is("minecraft:writable_book")) {
            fixWritableBook(itemStackData, tag);
        }
        if (itemStackData.is("minecraft:written_book")) {
            fixWrittenBook(itemStackData, tag);
        }
        if (itemStackData.is("minecraft:suspicious_stew")) {
            itemStackData.moveTagToComponent("effects", "minecraft:suspicious_stew_effects");
        }
        if (itemStackData.is("minecraft:debug_stick")) {
            itemStackData.moveTagToComponent("DebugProperty", "minecraft:debug_stick_state");
        }
        if (itemStackData.is(ItemStackComponentizationFix.BUCKETED_MOB_IDS)) {
            fixBucketedMobData(itemStackData, tag);
        }
        if (itemStackData.is("minecraft:goat_horn")) {
            itemStackData.moveTagToComponent("instrument", "minecraft:instrument");
        }
        if (itemStackData.is("minecraft:knowledge_book")) {
            itemStackData.moveTagToComponent("Recipes", "minecraft:recipes");
        }
        if (itemStackData.is("minecraft:compass")) {
            fixLodestoneTracker(itemStackData, tag);
        }
        if (itemStackData.is("minecraft:firework_rocket")) {
            fixFireworkRocket(itemStackData);
        }
        if (itemStackData.is("minecraft:firework_star")) {
            fixFireworkStar(itemStackData);
        }
        if (itemStackData.is("minecraft:player_head")) {
            itemStackData.removeTag("SkullOwner").result().ifPresent(dynamic2 -> itemStackData.setComponent("minecraft:profile", fixProfile(dynamic2)));
        }
    }
    
    private static Dynamic<?> fixBlockStateTag(final Dynamic<?> tag) {
        final Optional<Object> map = tag.asMapOpt().result().map(stream -> stream.collect(Collectors.toMap((Function<? super Object, ?>)Pair::getFirst, pair -> {
            final String string = pair.getFirst().asString("");
            final Dynamic<?> dynamic = pair.getSecond();
            if (ItemStackComponentizationFix.BOOLEAN_BLOCK_STATE_PROPERTIES.contains(string)) {
                final Optional<Boolean> optional = dynamic.asBoolean().result();
                if (optional.isPresent()) {
                    return dynamic.createString(String.valueOf(optional.get()));
                }
            }
            final Optional<Number> optional2 = dynamic.asNumber().result();
            return (Dynamic<Object>)(optional2.isPresent() ? dynamic.createString(optional2.get().toString()) : dynamic);
        })));
        Objects.requireNonNull(tag);
        return DataFixUtils.orElse((Optional<? extends Dynamic<?>>)map.map((Function<? super Object, ?>)tag::createMap), tag);
    }
    
    private static Dynamic<?> fixDisplay(final ItemStackData itemStackData, Dynamic<?> tag, final int hideFlags) {
        tag.get("Name").result().filter(LegacyComponentDataFixUtils::isStrictlyValidJson).ifPresent(dynamic1 -> itemStackData.setComponent("minecraft:custom_name", dynamic1));
        final OptionalDynamic<?> optionalDynamic = tag.get("Lore");
        if (optionalDynamic.result().isPresent()) {
            itemStackData.setComponent("minecraft:lore", tag.createList(tag.get("Lore").asStream().filter(LegacyComponentDataFixUtils::isStrictlyValidJson)));
        }
        final Optional<Integer> optional = tag.get("color").asNumber().result().map((Function<? super Number, ? extends Integer>)Number::intValue);
        final boolean flag = (hideFlags & 0x40) != 0x0;
        if (optional.isPresent() || flag) {
            Dynamic<?> dynamic = tag.emptyMap().set("rgb", tag.createInt(optional.orElse(10511680)));
            if (flag) {
                dynamic = dynamic.set("show_in_tooltip", tag.createBoolean(false));
            }
            itemStackData.setComponent("minecraft:dyed_color", dynamic);
        }
        final Optional<String> optional2 = tag.get("LocName").asString().result();
        if (optional2.isPresent()) {
            itemStackData.setComponent("minecraft:item_name", LegacyComponentDataFixUtils.createTranslatableComponent(tag.getOps(), optional2.get()));
        }
        if (itemStackData.is("minecraft:filled_map")) {
            itemStackData.setComponent("minecraft:map_color", tag.get("MapColor"));
            tag = tag.remove("MapColor");
        }
        return tag.remove("Name").remove("Lore").remove("color").remove("LocName");
    }
    
    private static <T> Dynamic<T> fixBlockEntityTag(final ItemStackData itemStackData, Dynamic<T> tag, final String entityId) {
        itemStackData.setComponent("minecraft:lock", tag.get("Lock"));
        tag = tag.remove("Lock");
        final Optional<Dynamic<T>> optional = tag.get("LootTable").result();
        if (optional.isPresent()) {
            Dynamic<T> dynamic = tag.emptyMap().set("loot_table", optional.get());
            final long _long = tag.get("LootTableSeed").asLong(0L);
            if (_long != 0L) {
                dynamic = dynamic.set("seed", tag.createLong(_long));
            }
            itemStackData.setComponent("minecraft:container_loot", dynamic);
            tag = tag.remove("LootTable").remove("LootTableSeed");
        }
        return switch (entityId) {
            case "minecraft:skull" -> {
                itemStackData.setComponent("minecraft:note_block_sound", tag.get("note_block_sound"));
                yield tag.remove("note_block_sound");
            }
            case "minecraft:decorated_pot" -> {
                itemStackData.setComponent("minecraft:pot_decorations", tag.get("sherds"));
                final Optional<Dynamic<T>> optional2 = tag.get("item").result();
                if (optional2.isPresent()) {
                    itemStackData.setComponent("minecraft:container", tag.createList(Stream.of(tag.emptyMap().set("slot", tag.createInt(0)).set("item", optional2.get()))));
                }
                yield tag.remove("sherds").remove("item");
            }
            case "minecraft:banner" -> {
                itemStackData.setComponent("minecraft:banner_patterns", tag.get("patterns"));
                final Optional<Number> optional3 = tag.get("Base").asNumber().result();
                if (optional3.isPresent()) {
                    itemStackData.setComponent("minecraft:base_color", tag.createString(ExtraDataFixUtils.dyeColorIdToName(optional3.get().intValue())));
                }
                yield tag.remove("patterns").remove("Base");
            }
            case "minecraft:shulker_box",  "minecraft:chest",  
                 "minecraft:trapped_chest",  "minecraft:furnace",  
                 "minecraft:ender_chest",  "minecraft:dispenser",  
                 "minecraft:dropper",  "minecraft:brewing_stand",  
                 "minecraft:hopper",  "minecraft:barrel",  
                 "minecraft:smoker",  "minecraft:blast_furnace",  
                 "minecraft:campfire",  "minecraft:chiseled_bookshelf",  
                 "minecraft:crafter" -> {
                final List<Dynamic<T>> list = (List<Dynamic<T>>)tag.get("Items").asList(dynamic1 -> dynamic1.emptyMap().set("slot", dynamic1.createInt(dynamic1.get("Slot").asByte((byte)0) & 0xFF)).set("item", dynamic1.remove("Slot")));
                if (!list.isEmpty()) {
                    itemStackData.setComponent("minecraft:container", tag.createList(list.stream()));
                }
                yield tag.remove("Items");
            }
            case "minecraft:beehive" -> {
                itemStackData.setComponent("minecraft:bees", tag.get("bees"));
                yield tag.remove("bees");
            }
            default -> tag;
        };
    }
    
    private static void fixEnchantments(final ItemStackData itemStackData, final Dynamic<?> tag, final String key, final String component, final boolean hideEnchantments) {
        final OptionalDynamic<?> optionalDynamic = itemStackData.removeTag(key);
        Dynamic<?> dynamic2 = null;
        final List<Pair<String, Integer>> list = optionalDynamic.asList((Function<Dynamic<?>, Object>)Function.identity()).stream().flatMap(dynamic2 -> parseEnchantment(dynamic2).stream()).filter(pair1 -> pair1.getSecond() > 0).toList();
        if (!list.isEmpty() || hideEnchantments) {
            Dynamic<?> dynamic = tag.emptyMap();
            dynamic2 = tag.emptyMap();
            for (final Pair<String, Integer> pair : list) {
                dynamic2 = dynamic2.set(pair.getFirst(), tag.createInt(pair.getSecond()));
            }
            dynamic = dynamic.set("levels", dynamic2);
            if (hideEnchantments) {
                dynamic = dynamic.set("show_in_tooltip", tag.createBoolean(false));
            }
            itemStackData.setComponent(component, dynamic);
        }
        if (optionalDynamic.result().isPresent() && list.isEmpty()) {
            itemStackData.setComponent("minecraft:enchantment_glint_override", tag.createBoolean(true));
        }
    }
    
    private static Optional<Pair<String, Integer>> parseEnchantment(final Dynamic<?> enchantmentTag) {
        return enchantmentTag.get("id").asString().apply2stable((string, number) -> Pair.of(string, Mth.clamp(number.intValue(), 0, 255)), enchantmentTag.get("lvl").asNumber()).result();
    }
    
    private static void fixAdventureModeChecks(final ItemStackData itemStackData, final Dynamic<?> tag, final int hideFlags) {
        fixBlockStatePredicates(itemStackData, tag, "CanDestroy", "minecraft:can_break", (hideFlags & 0x8) != 0x0);
        fixBlockStatePredicates(itemStackData, tag, "CanPlaceOn", "minecraft:can_place_on", (hideFlags & 0x10) != 0x0);
    }
    
    private static void fixBlockStatePredicates(final ItemStackData itemStackData, final Dynamic<?> tag, final String key, final String component, final boolean hide) {
        final Optional<? extends Dynamic<?>> optional = itemStackData.removeTag(key).result();
        if (!optional.isEmpty()) {
            Dynamic<?> dynamic = tag.emptyMap().set("predicates", tag.createList(((Dynamic)optional.get()).asStream().map(dynamic1 -> DataFixUtils.orElse(dynamic1.asString().map(string -> fixBlockStatePredicate(dynamic1, string)).result(), dynamic1))));
            if (hide) {
                dynamic = dynamic.set("show_in_tooltip", tag.createBoolean(false));
            }
            itemStackData.setComponent(component, dynamic);
        }
    }
    
    private static Dynamic<?> fixBlockStatePredicate(final Dynamic<?> tag, final String blockId) {
        final int index = blockId.indexOf(91);
        final int index2 = blockId.indexOf(123);
        int len = blockId.length();
        if (index != -1) {
            len = index;
        }
        if (index2 != -1) {
            len = Math.min(len, index2);
        }
        final String sub = blockId.substring(0, len);
        Dynamic<?> dynamic = tag.emptyMap().set("blocks", tag.createString(sub.trim()));
        final int index3 = blockId.indexOf(93);
        if (index != -1 && index3 != -1) {
            Dynamic<?> dynamic2 = tag.emptyMap();
            for (final String string : ItemStackComponentizationFix.PROPERTY_SPLITTER.split(blockId.substring(index + 1, index3))) {
                final int index4 = string.indexOf(61);
                if (index4 != -1) {
                    final String trimmed = string.substring(0, index4).trim();
                    final String trimmed2 = string.substring(index4 + 1).trim();
                    dynamic2 = dynamic2.set(trimmed, tag.createString(trimmed2));
                }
            }
            dynamic = dynamic.set("state", dynamic2);
        }
        final int index5 = blockId.indexOf(125);
        if (index2 != -1 && index5 != -1) {
            dynamic = dynamic.set("nbt", tag.createString(blockId.substring(index2, index5 + 1)));
        }
        return dynamic;
    }
    
    private static void fixAttributeModifiers(final ItemStackData itemStackData, final Dynamic<?> tag, final int hideFlags) {
        final OptionalDynamic<?> optionalDynamic = itemStackData.removeTag("AttributeModifiers");
        if (!optionalDynamic.result().isEmpty()) {
            final boolean flag = (hideFlags & 0x2) != 0x0;
            final List<? extends Dynamic<?>> list = optionalDynamic.asList((Function<Dynamic<?>, ? extends Dynamic<?>>)ItemStackComponentizationFix::fixAttributeModifier);
            Dynamic<?> dynamic = tag.emptyMap().set("modifiers", tag.createList(list.stream()));
            if (flag) {
                dynamic = dynamic.set("show_in_tooltip", tag.createBoolean(false));
            }
            itemStackData.setComponent("minecraft:attribute_modifiers", dynamic);
        }
    }
    
    private static Dynamic<?> fixAttributeModifier(final Dynamic<?> tag) {
        Dynamic<?> dynamic = tag.emptyMap().set("name", tag.createString("")).set("amount", tag.createDouble(0.0)).set("operation", tag.createString("add_value"));
        dynamic = Dynamic.copyField(tag, "AttributeName", dynamic, "type");
        dynamic = Dynamic.copyField(tag, "Slot", dynamic, "slot");
        dynamic = Dynamic.copyField(tag, "UUID", dynamic, "uuid");
        dynamic = Dynamic.copyField(tag, "Name", dynamic, "name");
        dynamic = Dynamic.copyField(tag, "Amount", dynamic, "amount");
        return Dynamic.copyAndFixField(tag, "Operation", dynamic, "operation", dynamic1 -> {
            switch (dynamic1.asInt(0)) {
                case 1: {
                    break;
                }
                case 2: {
                    break;
                }
                default: {
                    break;
                }
            }
            final String value;
            return dynamic1.createString(value);
        });
    }
    
    private static Pair<Dynamic<?>, Dynamic<?>> fixMapDecoration(final Dynamic<?> tag) {
        final Dynamic<?> dynamic = DataFixUtils.orElseGet((Optional<? extends Dynamic<?>>)tag.get("id").result(), () -> tag.createString(""));
        final Dynamic<?> dynamic2 = tag.emptyMap().set("type", tag.createString(fixMapDecorationType(tag.get("type").asInt(0)))).set("x", tag.createDouble(tag.get("x").asDouble(0.0))).set("z", tag.createDouble(tag.get("z").asDouble(0.0))).set("rotation", tag.createFloat((float)tag.get("rot").asDouble(0.0)));
        return Pair.of(dynamic, dynamic2);
    }
    
    private static String fixMapDecorationType(final int decorationType) {
        return switch (decorationType) {
            case 1 -> "frame";
            case 2 -> "red_marker";
            case 3 -> "blue_marker";
            case 4 -> "target_x";
            case 5 -> "target_point";
            case 6 -> "player_off_map";
            case 7 -> "player_off_limits";
            case 8 -> "mansion";
            case 9 -> "monument";
            case 10 -> "banner_white";
            case 11 -> "banner_orange";
            case 12 -> "banner_magenta";
            case 13 -> "banner_light_blue";
            case 14 -> "banner_yellow";
            case 15 -> "banner_lime";
            case 16 -> "banner_pink";
            case 17 -> "banner_gray";
            case 18 -> "banner_light_gray";
            case 19 -> "banner_cyan";
            case 20 -> "banner_purple";
            case 21 -> "banner_blue";
            case 22 -> "banner_brown";
            case 23 -> "banner_green";
            case 24 -> "banner_red";
            case 25 -> "banner_black";
            case 26 -> "red_x";
            case 27 -> "village_desert";
            case 28 -> "village_plains";
            case 29 -> "village_savanna";
            case 30 -> "village_snowy";
            case 31 -> "village_taiga";
            case 32 -> "jungle_temple";
            case 33 -> "swamp_hut";
            default -> "player";
        };
    }
    
    private static void fixPotionContents(final ItemStackData itemStackData, final Dynamic<?> tag) {
        Dynamic<?> dynamic = tag.emptyMap();
        final Optional<String> optional = itemStackData.removeTag("Potion").asString().result().filter(string -> !string.equals("minecraft:empty"));
        if (optional.isPresent()) {
            dynamic = dynamic.set("potion", tag.createString(optional.get()));
        }
        dynamic = itemStackData.moveTagInto("CustomPotionColor", dynamic, "custom_color");
        dynamic = itemStackData.moveTagInto("custom_potion_effects", dynamic, "custom_effects");
        if (!dynamic.equals(tag.emptyMap())) {
            itemStackData.setComponent("minecraft:potion_contents", dynamic);
        }
    }
    
    private static void fixWritableBook(final ItemStackData itemStackData, final Dynamic<?> tag) {
        final Dynamic<?> dynamic = fixBookPages(itemStackData, tag);
        if (dynamic != null) {
            itemStackData.setComponent("minecraft:writable_book_content", tag.emptyMap().set("pages", dynamic));
        }
    }
    
    private static void fixWrittenBook(final ItemStackData itemStackData, final Dynamic<?> tag) {
        final Dynamic<?> dynamic = fixBookPages(itemStackData, tag);
        final String string = itemStackData.removeTag("title").asString("");
        final Optional<String> optional = itemStackData.removeTag("filtered_title").asString().result();
        Dynamic<?> dynamic2 = tag.emptyMap();
        dynamic2 = dynamic2.set("title", createFilteredText(tag, string, optional));
        dynamic2 = itemStackData.moveTagInto("author", dynamic2, "author");
        dynamic2 = itemStackData.moveTagInto("resolved", dynamic2, "resolved");
        dynamic2 = itemStackData.moveTagInto("generation", dynamic2, "generation");
        if (dynamic != null) {
            dynamic2 = dynamic2.set("pages", dynamic);
        }
        itemStackData.setComponent("minecraft:written_book_content", dynamic2);
    }
    
    private static Dynamic<?> fixBookPages(final ItemStackData itemStackData, final Dynamic<?> tag) {
        final List<String> list = itemStackData.removeTag("pages").asList(dynamic -> dynamic.asString(""));
        final Map<String, String> map = itemStackData.removeTag("filtered_pages").asMap(dynamic -> dynamic.asString("0"), dynamic -> dynamic.asString(""));
        if (list.isEmpty()) {
            return null;
        }
        final List<Dynamic<?>> list2 = new ArrayList<Dynamic<?>>(list.size());
        for (int i = 0; i < list.size(); ++i) {
            final String string = list.get(i);
            final String string2 = map.get(String.valueOf(i));
            list2.add(createFilteredText(tag, string, Optional.ofNullable(string2)));
        }
        return tag.createList(list2.stream());
    }
    
    private static Dynamic<?> createFilteredText(final Dynamic<?> tag, final String unfilteredText, final Optional<String> filteredText) {
        Dynamic<?> dynamic = tag.emptyMap().set("raw", tag.createString(unfilteredText));
        if (filteredText.isPresent()) {
            dynamic = dynamic.set("filtered", tag.createString(filteredText.get()));
        }
        return dynamic;
    }
    
    private static void fixBucketedMobData(final ItemStackData itemStackData, final Dynamic<?> tag) {
        Dynamic<?> dynamic = tag.emptyMap();
        for (final String string : ItemStackComponentizationFix.BUCKETED_MOB_TAGS) {
            dynamic = itemStackData.moveTagInto(string, dynamic, string);
        }
        if (!dynamic.equals(tag.emptyMap())) {
            itemStackData.setComponent("minecraft:bucket_entity_data", dynamic);
        }
    }
    
    private static void fixLodestoneTracker(final ItemStackData itemStackData, final Dynamic<?> tag) {
        final Optional<? extends Dynamic<?>> optional = itemStackData.removeTag("LodestonePos").result();
        final Optional<? extends Dynamic<?>> optional2 = itemStackData.removeTag("LodestoneDimension").result();
        if (!optional.isEmpty() || !optional2.isEmpty()) {
            final boolean _boolean = itemStackData.removeTag("LodestoneTracked").asBoolean(true);
            Dynamic<?> dynamic = tag.emptyMap();
            if (optional.isPresent() && optional2.isPresent()) {
                dynamic = dynamic.set("target", tag.emptyMap().set("pos", (Dynamic<?>)optional.get()).set("dimension", (Dynamic<?>)optional2.get()));
            }
            if (!_boolean) {
                dynamic = dynamic.set("tracked", tag.createBoolean(false));
            }
            itemStackData.setComponent("minecraft:lodestone_tracker", dynamic);
        }
    }
    
    private static void fixFireworkStar(final ItemStackData itemStackData) {
        itemStackData.fixSubTag("Explosion", true, dynamic -> {
            itemStackData.setComponent("minecraft:firework_explosion", fixFireworkExplosion(dynamic));
            return dynamic.remove("Type").remove("Colors").remove("FadeColors").remove("Trail").remove("Flicker");
        });
    }
    
    private static void fixFireworkRocket(final ItemStackData itemStackData) {
        itemStackData.fixSubTag("Fireworks", true, dynamic -> {
            final Stream stream = dynamic.get("Explosions").asStream().map(ItemStackComponentizationFix::fixFireworkExplosion);
            final int _int = dynamic.get("Flight").asInt(0);
            itemStackData.setComponent("minecraft:fireworks", dynamic.emptyMap().set("explosions", dynamic.createList(stream)).set("flight_duration", dynamic.createByte((byte)_int)));
            return dynamic.remove("Explosions").remove("Flight");
        });
    }
    
    private static Dynamic<?> fixFireworkExplosion(Dynamic<?> tag) {
        final Dynamic<?> dynamic = tag;
        final String key = "shape";
        final Dynamic<?> dynamic2 = tag;
        tag = dynamic.set(key, dynamic2.createString(switch (tag.get("Type").asInt(0)) {
            case 1 -> "large_ball";
            case 2 -> "star";
            case 3 -> "creeper";
            case 4 -> "burst";
            default -> "small_ball";
        })).remove("Type");
        tag = tag.renameField("Colors", "colors");
        tag = tag.renameField("FadeColors", "fade_colors");
        tag = tag.renameField("Trail", "has_trail");
        return tag.renameField("Flicker", "has_twinkle");
    }
    
    public static Dynamic<?> fixProfile(final Dynamic<?> tag) {
        final Optional<String> optional = tag.asString().result();
        if (optional.isPresent()) {
            return isValidPlayerName(optional.get()) ? tag.emptyMap().set("name", tag.createString(optional.get())) : tag.emptyMap();
        }
        final String string = tag.get("Name").asString("");
        final Optional<? extends Dynamic<?>> optional2 = tag.get("Id").result();
        final Dynamic<?> dynamic = fixProfileProperties(tag.get("Properties"));
        Dynamic<?> dynamic2 = tag.emptyMap();
        if (isValidPlayerName(string)) {
            dynamic2 = dynamic2.set("name", tag.createString(string));
        }
        if (optional2.isPresent()) {
            dynamic2 = dynamic2.set("id", (Dynamic<?>)optional2.get());
        }
        if (dynamic != null) {
            dynamic2 = dynamic2.set("properties", dynamic);
        }
        return dynamic2;
    }
    
    private static boolean isValidPlayerName(final String name) {
        return name.length() <= 16 && name.chars().filter(i -> i <= 32 || i >= 127).findAny().isEmpty();
    }
    
    private static Dynamic<?> fixProfileProperties(final OptionalDynamic<?> tag) {
        final Map<String, List<Pair<String, Optional<String>>>> map = (Map<String, List<Pair<String, Optional<String>>>>)tag.asMap(dynamic -> dynamic.asString(""), dynamic -> dynamic.asList(dynamic1 -> {
            final String string = dynamic1.get("Value").asString("");
            final Optional<String> optional = dynamic1.get("Signature").asString().result();
            return Pair.of(string, optional);
        }));
        return map.isEmpty() ? null : tag.createList(map.entrySet().stream().flatMap(entry -> entry.getValue().stream().map(pair -> {
            final Dynamic<?> dynamic4 = tag.emptyMap().set("name", tag.createString(entry.getKey())).set("value", tag.createString(pair.getFirst()));
            final Optional<String> optional2 = pair.getSecond();
            return optional2.isPresent() ? dynamic4.set("signature", tag.createString(optional2.get())) : dynamic4;
        })));
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        return this.writeFixAndRead("ItemStack componentization", this.getInputSchema().getType(References.ITEM_STACK), this.getOutputSchema().getType(References.ITEM_STACK), dynamic -> {
            final Optional<? extends Dynamic> optional = ItemStackData.read(dynamic).map(itemStackData -> {
                fixItemStack(itemStackData, itemStackData.tag);
                return itemStackData.write();
            });
            return (Dynamic)DataFixUtils.orElse(optional, dynamic);
        });
    }
    
    static {
        POTION_HOLDER_IDS = Set.of("minecraft:potion", "minecraft:splash_potion", "minecraft:lingering_potion", "minecraft:tipped_arrow");
        BUCKETED_MOB_IDS = Set.of("minecraft:pufferfish_bucket", "minecraft:salmon_bucket", "minecraft:cod_bucket", "minecraft:tropical_fish_bucket", "minecraft:axolotl_bucket", "minecraft:tadpole_bucket");
        BUCKETED_MOB_TAGS = List.of("NoAI", "Silent", "NoGravity", "Glowing", "Invulnerable", "Health", "Age", "Variant", "HuntingCooldown", "BucketVariantTag");
        BOOLEAN_BLOCK_STATE_PROPERTIES = Set.of(new String[] { "attached", "bottom", "conditional", "disarmed", "drag", "enabled", "extended", "eye", "falling", "hanging", "has_bottle_0", "has_bottle_1", "has_bottle_2", "has_record", "has_book", "inverted", "in_wall", "lit", "locked", "occupied", "open", "persistent", "powered", "short", "signal_fire", "snowy", "triggered", "unstable", "waterlogged", "berries", "bloom", "shrieking", "can_summon", "up", "down", "north", "east", "south", "west", "slot_0_occupied", "slot_1_occupied", "slot_2_occupied", "slot_3_occupied", "slot_4_occupied", "slot_5_occupied", "cracked", "crafting" });
        PROPERTY_SPLITTER = Splitter.on(',');
    }
    
    static class ItemStackData
    {
        private final String item;
        private final int count;
        private Dynamic<?> components;
        private final Dynamic<?> remainder;
        Dynamic<?> tag;
        
        private ItemStackData(final String item, final int count, final Dynamic<?> tag) {
            this.item = NamespacedSchema.ensureNamespaced(item);
            this.count = count;
            this.components = tag.emptyMap();
            this.tag = tag.get("tag").orElseEmptyMap();
            this.remainder = tag.remove("tag");
        }
        
        public static Optional<ItemStackData> read(final Dynamic<?> tag) {
            return tag.get("id").asString().apply2stable((string, number) -> new ItemStackData(string, number.intValue(), tag.remove("id").remove("Count")), tag.get("Count").asNumber()).result();
        }
        
        public OptionalDynamic<?> removeTag(final String key) {
            final OptionalDynamic<?> optionalDynamic = this.tag.get(key);
            this.tag = this.tag.remove(key);
            return optionalDynamic;
        }
        
        public void setComponent(final String component, final Dynamic<?> value) {
            this.components = this.components.set(component, value);
        }
        
        public void setComponent(final String component, final OptionalDynamic<?> value) {
            value.result().ifPresent(dynamic -> this.components = this.components.set(component, dynamic));
        }
        
        public Dynamic<?> moveTagInto(final String oldKey, final Dynamic<?> tag, final String newKey) {
            final Optional<? extends Dynamic<?>> optional = this.removeTag(oldKey).result();
            return optional.isPresent() ? tag.set(newKey, (Dynamic<?>)optional.get()) : tag;
        }
        
        public void moveTagToComponent(final String key, final String component, final Dynamic<?> tag) {
            final Optional<? extends Dynamic<?>> optional = this.removeTag(key).result();
            if (optional.isPresent() && !((Dynamic)optional.get()).equals(tag)) {
                this.setComponent(component, (Dynamic<?>)optional.get());
            }
        }
        
        public void moveTagToComponent(final String key, final String component) {
            this.removeTag(key).result().ifPresent(dynamic -> this.setComponent(component, dynamic));
        }
        
        public void fixSubTag(final String key, final boolean skipIfEmpty, final UnaryOperator<Dynamic<?>> fixer) {
            final OptionalDynamic<?> optionalDynamic = this.tag.get(key);
            if (!skipIfEmpty || !optionalDynamic.result().isEmpty()) {
                Dynamic<?> dynamic = optionalDynamic.orElseEmptyMap();
                dynamic = fixer.apply(dynamic);
                if (dynamic.equals(dynamic.emptyMap())) {
                    this.tag = this.tag.remove(key);
                }
                else {
                    this.tag = this.tag.set(key, dynamic);
                }
            }
        }
        
        public Dynamic<?> write() {
            Dynamic<?> dynamic = this.tag.emptyMap().set("id", this.tag.createString(this.item)).set("count", this.tag.createInt(this.count));
            if (!this.tag.equals(this.tag.emptyMap())) {
                this.components = this.components.set("minecraft:custom_data", this.tag);
            }
            if (!this.components.equals(this.tag.emptyMap())) {
                dynamic = dynamic.set("components", this.components);
            }
            return mergeRemainder(dynamic, this.remainder);
        }
        
        private static <T> Dynamic<T> mergeRemainder(final Dynamic<T> tag, final Dynamic<?> remainder) {
            final DynamicOps<T> ops = tag.getOps();
            return ops.getMap(tag.getValue()).flatMap(mapLike -> ops.mergeToMap(remainder.convert(ops).getValue(), mapLike)).map(object -> new Dynamic(ops, object)).result().orElse(tag);
        }
        
        public boolean is(final String item) {
            return this.item.equals(item);
        }
        
        public boolean is(final Set<String> items) {
            return items.contains(this.item);
        }
        
        public boolean hasComponent(final String component) {
            return this.components.get(component).result().isPresent();
        }
    }
}
