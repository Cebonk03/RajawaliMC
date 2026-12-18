// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.converters.itemstack;

import java.util.Collection;
import java.util.HashSet;
import java.util.Arrays;
import ca.spottedleaf.dataconverter.minecraft.converters.helpers.RenameHelper;
import ca.spottedleaf.dataconverter.minecraft.util.ComponentUtils;
import net.minecraft.util.Mth;
import ca.spottedleaf.dataconverter.types.TypeUtil;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.minecraft.versions.V3818;
import ca.spottedleaf.dataconverter.util.NamespaceUtil;
import java.util.Iterator;
import ca.spottedleaf.dataconverter.types.MapType;
import java.util.Set;

public final class ConverterItemStackToDataComponents
{
    private static final int TOOLTIP_FLAG_HIDE_ENCHANTMENTS = 1;
    private static final int TOOLTIP_FLAG_HIDE_MODIFIERS = 2;
    private static final int TOOLTIP_FLAG_HIDE_UNBREAKABLE = 4;
    private static final int TOOLTIP_FLAG_HIDE_CAN_DESTROY = 8;
    private static final int TOOLTIP_FLAG_HIDE_CAN_PLACE = 16;
    private static final int TOOLTIP_FLAG_HIDE_ADDITIONAL = 32;
    private static final int TOOLTIP_FLAG_HIDE_DYE = 64;
    private static final int TOOLTIP_FLAG_HIDE_UPGRADES = 128;
    private static final int DEFAULT_LEATHER_COLOUR = 10511680;
    private static final String[] BUCKETED_MOB_TAGS;
    private static final Set<String> BOOLEAN_BLOCK_STATE_PROPERTIES;
    private static final String[] MAP_DECORATION_CONVERSION_TABLE;
    
    private static String convertMapDecorationId(final int type) {
        return (type >= 0 && type < ConverterItemStackToDataComponents.MAP_DECORATION_CONVERSION_TABLE.length) ? ConverterItemStackToDataComponents.MAP_DECORATION_CONVERSION_TABLE[type] : ConverterItemStackToDataComponents.MAP_DECORATION_CONVERSION_TABLE[0];
    }
    
    private static void convertBlockStateProperties(final MapType properties) {
        for (final String key : properties.keys()) {
            final Object value = properties.getGeneric(key);
            if (value instanceof final Number number) {
                if (ConverterItemStackToDataComponents.BOOLEAN_BLOCK_STATE_PROPERTIES.contains(key)) {
                    properties.setString(key, Boolean.toString(number.byteValue() != 0));
                }
                else {
                    properties.setString(key, number.toString());
                }
            }
        }
    }
    
    private static void convertTileEntity(final MapType tileEntity, final TransientItemStack transientItem) {
        final Object lock = tileEntity.getGeneric("Lock");
        if (lock != null) {
            tileEntity.remove("Lock");
            transientItem.componentSetGeneric("minecraft:lock", lock);
        }
        final Object lootTable = tileEntity.getGeneric("LootTable");
        if (lootTable != null) {
            final MapType containerLoot = tileEntity.getTypeUtil().createEmptyMap();
            transientItem.componentSetMap("minecraft:container_loot", containerLoot);
            containerLoot.setGeneric("loot_table", lootTable);
            final long seed = tileEntity.getLong("LootTableSeed", 0L);
            if (seed != 0L) {
                containerLoot.setLong("seed", seed);
            }
            tileEntity.remove("LootTable");
            tileEntity.remove("LootTableSeed");
        }
        final String correctNamespace;
        final String id = correctNamespace = NamespaceUtil.correctNamespace(tileEntity.getString("id", ""));
        switch (correctNamespace) {
            case "minecraft:skull": {
                final Object noteBlockSound = tileEntity.getGeneric("note_block_sound");
                if (noteBlockSound != null) {
                    tileEntity.remove("note_block_sound");
                    transientItem.componentSetGeneric("minecraft:note_block_sound", noteBlockSound);
                    break;
                }
                break;
            }
            case "minecraft:decorated_pot": {
                final Object sherds = tileEntity.getGeneric("sherds");
                if (sherds != null) {
                    tileEntity.remove("sherds");
                    transientItem.componentSetGeneric("minecraft:pot_decorations", sherds);
                }
                final Object item = tileEntity.getGeneric("item");
                if (item != null) {
                    tileEntity.remove("item");
                    final ListType container = tileEntity.getTypeUtil().createEmptyList();
                    transientItem.componentSetList("minecraft:container", container);
                    final MapType wrappedItem = tileEntity.getTypeUtil().createEmptyMap();
                    container.addMap(wrappedItem);
                    wrappedItem.setInt("slot", 0);
                    wrappedItem.setGeneric("item", item);
                    break;
                }
                break;
            }
            case "minecraft:banner": {
                final Object patterns = tileEntity.getGeneric("patterns");
                if (patterns != null) {
                    tileEntity.remove("patterns");
                    transientItem.componentSetGeneric("minecraft:banner_patterns", patterns);
                }
                final Number base = tileEntity.getNumber("Base");
                if (base != null) {
                    tileEntity.remove("Base");
                    transientItem.componentSetString("minecraft:base_color", V3818.getBannerColour(base.intValue()));
                    break;
                }
                break;
            }
            case "minecraft:shulker_box":
            case "minecraft:chest":
            case "minecraft:trapped_chest":
            case "minecraft:furnace":
            case "minecraft:ender_chest":
            case "minecraft:dispenser":
            case "minecraft:dropper":
            case "minecraft:brewing_stand":
            case "minecraft:hopper":
            case "minecraft:barrel":
            case "minecraft:smoker":
            case "minecraft:blast_furnace":
            case "minecraft:campfire":
            case "minecraft:chiseled_bookshelf":
            case "minecraft:crafter": {
                final ListType items = tileEntity.getList("Items", ObjectType.MAP);
                tileEntity.remove("Items");
                if (items != null && items.size() > 0) {
                    transientItem.componentSetList("minecraft:container", items);
                    for (int i = 0, len = items.size(); i < len; ++i) {
                        final MapType item2 = items.getMap(i);
                        final int slot = item2.getByte("Slot", (byte)0) & 0xFF;
                        item2.remove("Slot");
                        final MapType wrappedItem2 = item2.getTypeUtil().createEmptyMap();
                        items.setMap(i, wrappedItem2);
                        wrappedItem2.setInt("slot", slot);
                        wrappedItem2.setMap("item", item2);
                    }
                    break;
                }
                break;
            }
            case "minecraft:beehive": {
                final Object bees = tileEntity.getGeneric("bees");
                if (bees != null) {
                    tileEntity.remove("bees");
                    transientItem.componentSetGeneric("minecraft:bees", bees);
                    break;
                }
                break;
            }
        }
    }
    
    private static void convertEnchantments(final TransientItemStack transientItem, final TypeUtil<?> type, final String tagKey, final String componentKey, final boolean hideToolTip) {
        final ListType enchantments = transientItem.tagRemoveList(tagKey, ObjectType.MAP);
        if (enchantments == null || enchantments.size() == 0) {
            if (hideToolTip) {
                final MapType newEnchants = type.createEmptyMap();
                transientItem.componentSetMap(componentKey, newEnchants);
                newEnchants.setMap("levels", type.createEmptyMap());
                newEnchants.setBoolean("show_in_tooltip", false);
            }
        }
        else {
            final MapType newEnchantments = type.createEmptyMap();
            for (int i = 0, len = enchantments.size(); i < len; ++i) {
                final MapType enchantment = enchantments.getMap(i);
                final String id = enchantment.getString("id");
                final Number level = enchantment.getNumber("lvl");
                if (id != null) {
                    if (level != null) {
                        final int clampedLvl = Mth.clamp(level.intValue(), 0, 255);
                        if (clampedLvl > 0) {
                            newEnchantments.setInt(id, clampedLvl);
                        }
                    }
                }
            }
            if (!newEnchantments.isEmpty() || hideToolTip) {
                final MapType newEnchants2 = type.createEmptyMap();
                transientItem.componentSetMap(componentKey, newEnchants2);
                newEnchants2.setMap("levels", newEnchantments);
                if (hideToolTip) {
                    newEnchants2.setBoolean("show_in_tooltip", false);
                }
            }
        }
        if (enchantments != null && enchantments.size() == 0) {
            transientItem.componentSetBoolean("minecraft:enchantment_glint_override", true);
        }
    }
    
    private static void convertDisplay(final TransientItemStack transientItem, final TypeUtil<?> type, final int flags) {
        final MapType display = transientItem.tag.getMap("display");
        if (display != null) {
            final String name = display.getString("Name");
            display.remove("Name");
            if (name != null && ComponentUtils.isValidJson(name)) {
                transientItem.componentSetGeneric("minecraft:custom_name", name);
            }
            final ListType lore = display.getList("Lore", ObjectType.STRING);
            display.remove("Lore");
            if (lore != null) {
                final ListType validLore = type.createEmptyList();
                for (int i = 0, len = lore.size(); i < len; ++i) {
                    final String loreEntry = lore.getString(i);
                    if (ComponentUtils.isValidJson(loreEntry)) {
                        validLore.addString(loreEntry);
                    }
                }
                transientItem.componentSetGeneric("minecraft:lore", validLore);
            }
        }
        final Number color = (display == null) ? null : display.getNumber("color");
        final boolean hideDye = (flags & 0x40) != 0x0;
        if (hideDye || color != null) {
            if (color != null) {
                display.remove("color");
            }
            final MapType dyedColor = type.createEmptyMap();
            transientItem.componentSetMap("minecraft:dyed_color", dyedColor);
            dyedColor.setInt("rgb", (color == null) ? 10511680 : color.intValue());
            if (hideDye) {
                dyedColor.setBoolean("show_in_tooltip", false);
            }
        }
        final Object locName = (display == null) ? null : display.getGeneric("LocName");
        if (locName != null) {
            display.remove("LocName");
            if (locName instanceof final String locNameString) {
                transientItem.componentSetString("minecraft:item_name", ComponentUtils.createTranslatableComponent(locNameString));
            }
        }
        if (display != null && "minecraft:filled_map".equals(transientItem.id)) {
            final Object mapColor = display.getGeneric("MapColor");
            if (mapColor != null) {
                display.remove("MapColor");
                transientItem.componentSetGeneric("minecraft:map_color", mapColor);
            }
        }
        if (display != null && display.isEmpty()) {
            transientItem.tagRemoveMap("display");
        }
    }
    
    public static MapType convertBlockStatePredicate(final String value, final TypeUtil<?> type) {
        final int propertyStart = value.indexOf(91);
        final int nbtStart = value.indexOf(123);
        int blockNameEnd = value.length();
        if (propertyStart != -1) {
            blockNameEnd = propertyStart;
        }
        if (nbtStart != -1) {
            blockNameEnd = Math.min(blockNameEnd, nbtStart);
        }
        final MapType ret = type.createEmptyMap();
        final String blockName = value.substring(0, blockNameEnd);
        ret.setString("blocks", blockName.trim());
        if (propertyStart != -1) {
            final int propertyEnd = value.indexOf(93, propertyStart + 1);
            if (propertyEnd != -1) {
                final MapType state = type.createEmptyMap();
                ret.setMap("state", state);
                for (final String property : value.substring(propertyStart + 1, propertyEnd).split(",")) {
                    final int separatorIdx = property.indexOf(61);
                    if (separatorIdx != -1) {
                        final String propertyKey = property.substring(0, separatorIdx).trim();
                        final String propertyValue = property.substring(separatorIdx + 1);
                        state.setString(propertyKey, propertyValue);
                    }
                }
            }
        }
        if (nbtStart != -1) {
            final int nbtEnd = value.indexOf(125, nbtStart + 1);
            if (nbtEnd != -1) {
                ret.setString("nbt", value.substring(nbtStart, nbtEnd + 1));
            }
        }
        return ret;
    }
    
    private static void convertBlockStatePredicates(final TransientItemStack item, final TypeUtil<?> type, final String tagKey, final String componentKey, final boolean hideInTooltip) {
        final ListType blocks = item.tagRemoveListUnchecked(tagKey);
        if (blocks == null) {
            return;
        }
        final MapType blockPredicates = type.createEmptyMap();
        item.componentSetMap(componentKey, blockPredicates);
        if (hideInTooltip) {
            blockPredicates.setBoolean("show_in_tooltip", false);
        }
        final ListType predicates = type.createEmptyList();
        blockPredicates.setList("predicates", predicates);
        for (int i = 0, len = blocks.size(); i < len; ++i) {
            final Object block = blocks.getGeneric(i);
            if (block instanceof final String blockString) {
                final MapType predicate = convertBlockStatePredicate(blockString, type);
                predicates.addMap(predicate);
            }
            else {
                predicates.addGeneric(block);
            }
        }
    }
    
    private static void convertAdventureMode(final TransientItemStack item, final TypeUtil<?> type, final int flags) {
        convertBlockStatePredicates(item, type, "CanDestroy", "minecraft:can_break", (flags & 0x8) != 0x0);
        convertBlockStatePredicates(item, type, "CanPlaceOn", "minecraft:can_place_on", (flags & 0x10) != 0x0);
    }
    
    private static void copy(final MapType src, final String srcKey, final MapType dst, final String dstKey) {
        if (src == null || dst == null) {
            return;
        }
        final Object srcValue = src.getGeneric(srcKey);
        if (srcValue != null) {
            dst.setGeneric(dstKey, srcValue);
        }
    }
    
    private static MapType convertAttribute(final Object inputGeneric, final TypeUtil<?> type) {
        MapType mapType;
        if (inputGeneric instanceof final MapType mapType2) {
            final MapType casted = mapType = mapType2;
        }
        else {
            mapType = null;
        }
        final MapType input = mapType;
        final MapType ret = type.createEmptyMap();
        ret.setString("name", "");
        ret.setDouble("amount", 0.0);
        ret.setString("operation", "add_value");
        copy(input, "AttributeName", ret, "type");
        copy(input, "Slot", ret, "slot");
        copy(input, "UUID", ret, "uuid");
        copy(input, "Name", ret, "name");
        copy(input, "Amount", ret, "amount");
        if (input != null && input.hasKey("Operation")) {
            String operation = null;
            switch (input.getInt("Operation", 0)) {
                case 1: {
                    operation = "add_multiplied_base";
                    break;
                }
                case 2: {
                    operation = "add_multiplied_total";
                    break;
                }
                default: {
                    operation = "add_value";
                    break;
                }
            }
            ret.setString("operation", operation);
        }
        return ret;
    }
    
    private static void convertAttributes(final TransientItemStack item, final TypeUtil<?> type, final int flags) {
        final ListType attributes = item.tagRemoveListUnchecked("AttributeModifiers");
        final ListType newAttributes = type.createEmptyList();
        if (attributes != null) {
            for (int i = 0, len = attributes.size(); i < len; ++i) {
                newAttributes.addMap(convertAttribute(attributes.getGeneric(i), type));
            }
        }
        if (newAttributes.size() > 0) {
            final MapType newModifiers = type.createEmptyMap();
            item.componentSetMap("minecraft:attribute_modifiers", newModifiers);
            newModifiers.setList("modifiers", newAttributes);
            final boolean hideModifiers = (flags & 0x2) != 0x0;
            if (hideModifiers) {
                newModifiers.setBoolean("show_in_tooltip", false);
            }
        }
    }
    
    private static void convertMap(final TransientItemStack item, final TypeUtil<?> type) {
        item.tagMigrateToComponent("map", "minecraft:map_id");
        final ListType decorations = item.tagRemoveListUnchecked("Decorations");
        if (decorations != null) {
            final MapType newDecorations = type.createEmptyMap();
            for (int i = 0, len = decorations.size(); i < len; ++i) {
                final Object decorationGeneric = decorations.getGeneric(i);
                MapType mapType;
                if (decorationGeneric instanceof final MapType mapType2) {
                    final MapType casted = mapType = mapType2;
                }
                else {
                    mapType = null;
                }
                final MapType decoration = mapType;
                final String id = (decoration == null) ? "" : decoration.getString("id", "");
                if (!newDecorations.hasKey(id)) {
                    final int typeId = (decoration == null) ? 0 : decoration.getInt("type", 0);
                    final double x = (decoration == null) ? 0.0 : decoration.getDouble("x", 0.0);
                    final double z = (decoration == null) ? 0.0 : decoration.getDouble("z", 0.0);
                    final float rot = (decoration == null) ? 0.0f : ((float)decoration.getDouble("rot", 0.0));
                    final MapType newDecoration = type.createEmptyMap();
                    newDecorations.setMap(id, newDecoration);
                    newDecoration.setString("type", convertMapDecorationId(typeId));
                    newDecoration.setDouble("x", x);
                    newDecoration.setDouble("z", z);
                    newDecoration.setFloat("rotation", rot);
                }
            }
            if (!newDecorations.isEmpty()) {
                item.componentSetMap("minecraft:map_decorations", newDecorations);
            }
        }
    }
    
    private static void convertPotion(final TransientItemStack item, final TypeUtil<?> type) {
        final MapType potionContents = type.createEmptyMap();
        final String potion = item.tagRemoveString("Potion");
        if (potion != null && !"minecraft:empty".equals(potion)) {
            potionContents.setString("potion", potion);
        }
        item.migrateTagTo("CustomPotionColor", potionContents, "custom_color");
        item.migrateTagTo("custom_potion_effects", potionContents, "custom_effects");
        if (!potionContents.isEmpty()) {
            item.componentSetMap("minecraft:potion_contents", potionContents);
        }
    }
    
    private static MapType makeFilteredText(final String raw, final String filtered, final TypeUtil<?> type) {
        final MapType ret = type.createEmptyMap();
        ret.setString("raw", raw);
        if (filtered != null) {
            ret.setString("filtered", filtered);
        }
        return ret;
    }
    
    private static ListType convertBookPages(final TransientItemStack item, final TypeUtil<?> type) {
        final ListType oldPages = item.tagRemoveListUnchecked("pages");
        final MapType filteredPages = item.tagRemoveMap("filtered_pages");
        if (oldPages == null || oldPages.size() == 0) {
            return null;
        }
        final ListType ret = type.createEmptyList();
        for (int i = 0, len = oldPages.size(); i < len; ++i) {
            final Object generic = oldPages.getGeneric(i);
            String s;
            if (generic instanceof final String s2) {
                final String str = s = s2;
            }
            else {
                s = "";
            }
            final String page = s;
            final String filtered = (filteredPages == null) ? null : filteredPages.getString(Integer.toString(i));
            ret.addMap(makeFilteredText(page, filtered, type));
        }
        return ret;
    }
    
    private static void convertWritableBook(final TransientItemStack item, final TypeUtil<?> type) {
        final ListType pages = convertBookPages(item, type);
        if (pages != null) {
            final MapType bookContent = type.createEmptyMap();
            item.componentSetMap("minecraft:writable_book_content", bookContent);
            bookContent.setList("pages", pages);
        }
    }
    
    private static void convertWrittenBook(final TransientItemStack item, final TypeUtil<?> type) {
        final ListType pages = convertBookPages(item, type);
        final MapType bookContent = type.createEmptyMap();
        item.componentSetMap("minecraft:written_book_content", bookContent);
        if (pages != null) {
            bookContent.setList("pages", pages);
        }
        final String title = item.tagRemoveString("title", "");
        final String filteredTitle = item.tagRemoveString("filtered_title");
        bookContent.setMap("title", makeFilteredText(title, filteredTitle, type));
        bookContent.setString("author", item.tagRemoveString("author", ""));
        item.migrateTagTo("resolved", bookContent, "resolved");
        item.migrateTagTo("generation", bookContent, "generation");
    }
    
    private static void convertMobBucket(final TransientItemStack item, final TypeUtil<?> type) {
        final MapType bucketEntityData = type.createEmptyMap();
        for (final String oldKey : ConverterItemStackToDataComponents.BUCKETED_MOB_TAGS) {
            item.migrateTagTo(oldKey, bucketEntityData, oldKey);
        }
        if (!bucketEntityData.isEmpty()) {
            item.componentSetMap("minecraft:bucket_entity_data", bucketEntityData);
        }
    }
    
    private static void convertCompass(final TransientItemStack item, final TypeUtil<?> type) {
        final Object lodestonePos = item.tagRemoveGeneric("LodestonePos");
        final Object lodestoneDim = item.tagRemoveGeneric("LodestoneDimension");
        if (lodestonePos == null && lodestoneDim == null) {
            return;
        }
        final MapType lodestoneTracker = type.createEmptyMap();
        item.componentSetMap("minecraft:lodestone_tracker", lodestoneTracker);
        if (lodestonePos != null && lodestoneDim != null) {
            final MapType target = type.createEmptyMap();
            lodestoneTracker.setMap("target", target);
            target.setGeneric("pos", lodestonePos);
            target.setGeneric("dimension", lodestoneDim);
        }
        final boolean tracked = item.tagRemoveBoolean("LodestoneTracked", true);
        if (!tracked) {
            lodestoneTracker.setBoolean("tracked", false);
        }
    }
    
    private static void convertFireworkExplosion(final Object inputGeneric) {
        if (!(inputGeneric instanceof MapType)) {
            return;
        }
        final MapType input = (MapType)inputGeneric;
        RenameHelper.renameSingle(input, "Colors", "colors");
        RenameHelper.renameSingle(input, "FadeColors", "fade_colors");
        RenameHelper.renameSingle(input, "Trail", "has_trail");
        RenameHelper.renameSingle(input, "Flicker", "has_twinkle");
        final int type = input.getInt("Type", 0);
        input.remove("Type");
        String newType = null;
        switch (type) {
            case 1: {
                newType = "large_ball";
                break;
            }
            case 2: {
                newType = "star";
                break;
            }
            case 3: {
                newType = "creeper";
                break;
            }
            case 4: {
                newType = "burst";
                break;
            }
            default: {
                newType = "small_ball";
                break;
            }
        }
        input.setString("shape", newType);
    }
    
    private static void convertFireworkRocket(final TransientItemStack item, final TypeUtil<?> type) {
        final Object fireworksGeneric = item.tag.getGeneric("Fireworks");
        if (fireworksGeneric == null) {
            return;
        }
        if (!(fireworksGeneric instanceof MapType)) {
            final MapType newFireworks = type.createEmptyMap();
            item.componentSetMap("minecraft:fireworks", newFireworks);
            newFireworks.setList("explosions", type.createEmptyList());
            newFireworks.setByte("flight_duration", (byte)0);
            return;
        }
        final MapType fireworks = (MapType)fireworksGeneric;
        final MapType newFireworks2 = type.createEmptyMap();
        item.componentSetMap("minecraft:fireworks", newFireworks2);
        final int flight = fireworks.getInt("Flight", 0);
        newFireworks2.setByte("flight_duration", (byte)flight);
        final ListType explosions = fireworks.getListUnchecked("Explosions", type.createEmptyList());
        newFireworks2.setList("explosions", explosions);
        for (int i = 0, len = explosions.size(); i < len; ++i) {
            convertFireworkExplosion(explosions.getGeneric(i));
        }
        fireworks.remove("Explosions");
        fireworks.remove("Flight");
        if (fireworks.isEmpty()) {
            item.tag.remove("Fireworks");
        }
    }
    
    private static Object copyGeneric(final Object value, final TypeUtil<?> type) {
        if (value == null || value instanceof Number || value instanceof String) {
            return value;
        }
        if (value instanceof final MapType mapType) {
            return mapType.copy();
        }
        if (value instanceof final ListType listType) {
            return listType.copy();
        }
        final ListType dummy = type.createEmptyList();
        dummy.addGeneric(value);
        return dummy.copy().getGeneric(0);
    }
    
    private static void convertFireworkStar(final TransientItemStack item, final TypeUtil<?> type) {
        final Object explosionGeneric = item.tag.getGeneric("Explosion");
        if (explosionGeneric == null) {
            return;
        }
        if (!(explosionGeneric instanceof MapType)) {
            item.componentSetGeneric("minecraft:firework_explosion", copyGeneric(explosionGeneric, type));
            return;
        }
        final MapType explosion = (MapType)explosionGeneric;
        final MapType explosionCopy = explosion.copy();
        item.componentSetGeneric("minecraft:firework_explosion", explosionCopy);
        convertFireworkExplosion(explosionCopy);
        explosion.remove("Type");
        explosion.remove("Colors");
        explosion.remove("FadeColors");
        explosion.remove("Trail");
        explosion.remove("Flicker");
        if (explosion.isEmpty()) {
            item.tag.remove("Explosion");
        }
    }
    
    private static boolean isValidPlayerName(final String name) {
        if (name.length() > 16) {
            return false;
        }
        for (int i = 0, len = name.length(); i < len; ++i) {
            final char character = name.charAt(i);
            if (character <= ' ' || character >= '\u007f') {
                return false;
            }
        }
        return true;
    }
    
    private static ListType convertProperties(final MapType properties, final TypeUtil<?> type) {
        final ListType ret = type.createEmptyList();
        for (final String propertyKey : properties.keys()) {
            final ListType propertyValues = properties.getListUnchecked(propertyKey);
            if (propertyValues == null) {
                continue;
            }
            for (int i = 0, len = propertyValues.size(); i < len; ++i) {
                final Object generic = propertyValues.getGeneric(i);
                MapType mapType;
                if (generic instanceof final MapType mapType2) {
                    final MapType casted = mapType = mapType2;
                }
                else {
                    mapType = null;
                }
                final MapType property = mapType;
                final String value = (property == null) ? "" : property.getString("Value", "");
                final String signature = (property == null) ? null : property.getString("Signature");
                final MapType newProperty = type.createEmptyMap();
                ret.addMap(newProperty);
                newProperty.setString("name", propertyKey);
                newProperty.setString("value", value);
                if (signature != null) {
                    newProperty.setString("signature", signature);
                }
            }
        }
        return ret;
    }
    
    public static MapType convertProfile(final Object inputGeneric, final TypeUtil<?> type) {
        final MapType ret = type.createEmptyMap();
        if (!(inputGeneric instanceof String)) {
            MapType mapType;
            if (inputGeneric instanceof final MapType mapType2) {
                final MapType casted = mapType = mapType2;
            }
            else {
                mapType = null;
            }
            final MapType input = mapType;
            final String name = (input == null) ? "" : input.getString("Name", "");
            if (isValidPlayerName(name)) {
                ret.setString("name", name);
            }
            final Object id = (input == null) ? null : input.getGeneric("Id");
            if (id != null) {
                ret.setGeneric("id", id);
            }
            final MapType properties = (input == null) ? null : input.getMap("Properties");
            if (properties != null && !properties.isEmpty()) {
                ret.setList("properties", convertProperties(properties, type));
            }
            return ret;
        }
        final String name2 = (String)inputGeneric;
        if (!isValidPlayerName(name2)) {
            return ret;
        }
        ret.setString("name", name2);
        return ret;
    }
    
    private static void convertSukll(final TransientItemStack item, final TypeUtil<?> type) {
        final Object skullOwnerGeneric = item.tagRemoveGeneric("SkullOwner");
        if (skullOwnerGeneric == null) {
            return;
        }
        item.componentSetMap("minecraft:profile", convertProfile(skullOwnerGeneric, type));
    }
    
    public static MapType convertItem(final MapType input) {
        if (!input.hasKey("id", ObjectType.STRING) || !input.hasKey("Count", ObjectType.NUMBER)) {
            return input.copy();
        }
        final TypeUtil<?> type = input.getTypeUtil();
        final TransientItemStack item = new TransientItemStack(input);
        item.tagMigrateToComponent("Damage", "minecraft:damage", 0);
        item.tagMigrateToComponent("RepairCost", "minecraft:repair_cost", 0);
        item.tagMigrateToComponent("CustomModelData", "minecraft:custom_model_data");
        final MapType blockStateProperties = item.tagRemoveMap("BlockStateTag");
        if (blockStateProperties != null) {
            item.componentSetMap("minecraft:block_state", blockStateProperties);
            convertBlockStateProperties(blockStateProperties);
        }
        item.tagMigrateToComponent("EntityTag", "minecraft:entity_data");
        final MapType tileEntityTag = item.tagRemoveMap("BlockEntityTag");
        if (tileEntityTag != null) {
            convertTileEntity(tileEntityTag, item);
            if (tileEntityTag.size() > 1 || (tileEntityTag.size() == 1 && !tileEntityTag.hasKey("id"))) {
                item.componentSetMap("minecraft:block_entity_data", tileEntityTag);
            }
        }
        final int flags = item.tagRemoveInt("HideFlags", 0);
        if (item.tagRemoveInt("Unbreakable", 0) != 0) {
            final MapType unbreakable = type.createEmptyMap();
            item.componentSetMap("minecraft:unbreakable", unbreakable);
            if ((flags & 0x4) != 0x0) {
                unbreakable.setBoolean("show_in_tooltip", false);
            }
        }
        convertEnchantments(item, type, "Enchantments", "minecraft:enchantments", (flags & 0x1) != 0x0);
        convertDisplay(item, type, flags);
        convertAdventureMode(item, type, flags);
        convertAttributes(item, type, flags);
        final Object trim = item.tagRemoveGeneric("Trim");
        if (trim != null) {
            if ((flags & 0x80) != 0x0 && trim instanceof MapType) {
                ((MapType)trim).setBoolean("show_in_tooltip", false);
            }
            item.componentSetGeneric("minecraft:trim", trim);
        }
        if ((flags & 0x20) != 0x0) {
            item.componentSetMap("minecraft:hide_additional_tooltip", type.createEmptyMap());
        }
        final String id = item.id;
        switch (id) {
            case "minecraft:enchanted_book": {
                convertEnchantments(item, type, "StoredEnchantments", "minecraft:stored_enchantments", (flags & 0x20) != 0x0);
                break;
            }
            case "minecraft:crossbow": {
                item.tagRemoveGeneric("Charged");
                item.tagMigrateNonEmptyListToComponent("ChargedProjectiles", "minecraft:charged_projectiles");
                break;
            }
            case "minecraft:bundle": {
                item.tagMigrateNonEmptyListToComponent("Items", "minecraft:bundle_contents");
                break;
            }
            case "minecraft:filled_map": {
                convertMap(item, type);
                break;
            }
            case "minecraft:potion":
            case "minecraft:splash_potion":
            case "minecraft:lingering_potion":
            case "minecraft:tipped_arrow": {
                convertPotion(item, type);
                break;
            }
            case "minecraft:writable_book": {
                convertWritableBook(item, type);
                break;
            }
            case "minecraft:written_book": {
                convertWrittenBook(item, type);
                break;
            }
            case "minecraft:suspicious_stew": {
                item.tagMigrateToComponent("effects", "minecraft:suspicious_stew_effects");
                break;
            }
            case "minecraft:debug_stick": {
                item.tagMigrateToComponent("DebugProperty", "minecraft:debug_stick_state");
                break;
            }
            case "minecraft:pufferfish_bucket":
            case "minecraft:salmon_bucket":
            case "minecraft:cod_bucket":
            case "minecraft:tropical_fish_bucket":
            case "minecraft:axolotl_bucket":
            case "minecraft:tadpole_bucket": {
                convertMobBucket(item, type);
                break;
            }
            case "minecraft:goat_horn": {
                item.tagMigrateToComponent("instrument", "minecraft:instrument");
                break;
            }
            case "minecraft:knowledge_book": {
                item.tagMigrateToComponent("Recipes", "minecraft:recipes");
                break;
            }
            case "minecraft:compass": {
                convertCompass(item, type);
                break;
            }
            case "minecraft:firework_rocket": {
                convertFireworkRocket(item, type);
                break;
            }
            case "minecraft:firework_star": {
                convertFireworkStar(item, type);
                break;
            }
            case "minecraft:player_head": {
                convertSukll(item, type);
                break;
            }
        }
        return item.serialize();
    }
    
    private ConverterItemStackToDataComponents() {
    }
    
    static {
        BUCKETED_MOB_TAGS = new String[] { "NoAI", "Silent", "NoGravity", "Glowing", "Invulnerable", "Health", "Age", "Variant", "HuntingCooldown", "BucketVariantTag" };
        BOOLEAN_BLOCK_STATE_PROPERTIES = new HashSet<String>(Arrays.asList("attached", "bottom", "conditional", "disarmed", "drag", "enabled", "extended", "eye", "falling", "hanging", "has_bottle_0", "has_bottle_1", "has_bottle_2", "has_record", "has_book", "inverted", "in_wall", "lit", "locked", "occupied", "open", "persistent", "powered", "short", "signal_fire", "snowy", "triggered", "unstable", "waterlogged", "berries", "bloom", "shrieking", "can_summon", "up", "down", "north", "east", "south", "west", "slot_0_occupied", "slot_1_occupied", "slot_2_occupied", "slot_3_occupied", "slot_4_occupied", "slot_5_occupied", "cracked", "crafting"));
        (MAP_DECORATION_CONVERSION_TABLE = new String[34])[0] = "player";
        ConverterItemStackToDataComponents.MAP_DECORATION_CONVERSION_TABLE[1] = "frame";
        ConverterItemStackToDataComponents.MAP_DECORATION_CONVERSION_TABLE[2] = "red_marker";
        ConverterItemStackToDataComponents.MAP_DECORATION_CONVERSION_TABLE[3] = "blue_marker";
        ConverterItemStackToDataComponents.MAP_DECORATION_CONVERSION_TABLE[4] = "target_x";
        ConverterItemStackToDataComponents.MAP_DECORATION_CONVERSION_TABLE[5] = "target_point";
        ConverterItemStackToDataComponents.MAP_DECORATION_CONVERSION_TABLE[6] = "player_off_map";
        ConverterItemStackToDataComponents.MAP_DECORATION_CONVERSION_TABLE[7] = "player_off_limits";
        ConverterItemStackToDataComponents.MAP_DECORATION_CONVERSION_TABLE[8] = "mansion";
        ConverterItemStackToDataComponents.MAP_DECORATION_CONVERSION_TABLE[9] = "monument";
        ConverterItemStackToDataComponents.MAP_DECORATION_CONVERSION_TABLE[10] = "banner_white";
        ConverterItemStackToDataComponents.MAP_DECORATION_CONVERSION_TABLE[11] = "banner_orange";
        ConverterItemStackToDataComponents.MAP_DECORATION_CONVERSION_TABLE[12] = "banner_magenta";
        ConverterItemStackToDataComponents.MAP_DECORATION_CONVERSION_TABLE[13] = "banner_light_blue";
        ConverterItemStackToDataComponents.MAP_DECORATION_CONVERSION_TABLE[14] = "banner_yellow";
        ConverterItemStackToDataComponents.MAP_DECORATION_CONVERSION_TABLE[15] = "banner_lime";
        ConverterItemStackToDataComponents.MAP_DECORATION_CONVERSION_TABLE[16] = "banner_pink";
        ConverterItemStackToDataComponents.MAP_DECORATION_CONVERSION_TABLE[17] = "banner_gray";
        ConverterItemStackToDataComponents.MAP_DECORATION_CONVERSION_TABLE[18] = "banner_light_gray";
        ConverterItemStackToDataComponents.MAP_DECORATION_CONVERSION_TABLE[19] = "banner_cyan";
        ConverterItemStackToDataComponents.MAP_DECORATION_CONVERSION_TABLE[20] = "banner_purple";
        ConverterItemStackToDataComponents.MAP_DECORATION_CONVERSION_TABLE[21] = "banner_blue";
        ConverterItemStackToDataComponents.MAP_DECORATION_CONVERSION_TABLE[22] = "banner_brown";
        ConverterItemStackToDataComponents.MAP_DECORATION_CONVERSION_TABLE[23] = "banner_green";
        ConverterItemStackToDataComponents.MAP_DECORATION_CONVERSION_TABLE[24] = "banner_red";
        ConverterItemStackToDataComponents.MAP_DECORATION_CONVERSION_TABLE[25] = "banner_black";
        ConverterItemStackToDataComponents.MAP_DECORATION_CONVERSION_TABLE[26] = "red_x";
        ConverterItemStackToDataComponents.MAP_DECORATION_CONVERSION_TABLE[27] = "village_desert";
        ConverterItemStackToDataComponents.MAP_DECORATION_CONVERSION_TABLE[28] = "village_plains";
        ConverterItemStackToDataComponents.MAP_DECORATION_CONVERSION_TABLE[29] = "village_savanna";
        ConverterItemStackToDataComponents.MAP_DECORATION_CONVERSION_TABLE[30] = "village_snowy";
        ConverterItemStackToDataComponents.MAP_DECORATION_CONVERSION_TABLE[31] = "village_taiga";
        ConverterItemStackToDataComponents.MAP_DECORATION_CONVERSION_TABLE[32] = "jungle_temple";
        ConverterItemStackToDataComponents.MAP_DECORATION_CONVERSION_TABLE[33] = "swamp_hut";
    }
    
    private static final class TransientItemStack
    {
        private final String id;
        private final int count;
        private final MapType components;
        private final MapType tag;
        private final MapType root;
        
        public TransientItemStack(final MapType root) {
            this.id = root.getString("id");
            this.count = root.getInt("Count");
            final TypeUtil<?> type = root.getTypeUtil();
            this.components = type.createEmptyMap();
            final MapType rootCopy = root.copy();
            final MapType tag = rootCopy.getMap("tag");
            rootCopy.remove("id");
            rootCopy.remove("Count");
            rootCopy.remove("tag");
            this.tag = ((tag == null) ? type.createEmptyMap() : tag);
            this.root = rootCopy;
        }
        
        public void migrateTagTo(final String tagKey, final MapType dst, final String dstKey) {
            final Object value = this.tag.getGeneric(tagKey);
            if (value != null) {
                this.tag.remove(tagKey);
                dst.setGeneric(dstKey, value);
            }
        }
        
        public String tagRemoveString(final String key) {
            final String ret = this.tag.getString(key);
            this.tag.remove(key);
            return ret;
        }
        
        public String tagRemoveString(final String key, final String dfl) {
            final String ret = this.tag.getString(key, dfl);
            this.tag.remove(key);
            return ret;
        }
        
        public ListType tagRemoveListUnchecked(final String key) {
            final ListType ret = this.tag.getListUnchecked(key);
            this.tag.remove(key);
            return ret;
        }
        
        public ListType tagRemoveList(final String key, final ObjectType listType) {
            final ListType ret = this.tag.getList(key, listType);
            this.tag.remove(key);
            return ret;
        }
        
        public MapType tagRemoveMap(final String key) {
            final MapType ret = this.tag.getMap(key);
            this.tag.remove(key);
            return ret;
        }
        
        public boolean tagRemoveBoolean(final String key, final boolean dfl) {
            final boolean ret = this.tag.getBoolean(key, dfl);
            this.tag.remove(key);
            return ret;
        }
        
        public int tagRemoveInt(final String key, final int dfl) {
            final int ret = this.tag.getInt(key, dfl);
            this.tag.remove(key);
            return ret;
        }
        
        public Object tagRemoveGeneric(final String key) {
            final Object ret = this.tag.getGeneric(key);
            if (ret != null) {
                this.tag.remove(key);
                return ret;
            }
            return ret;
        }
        
        public void tagMigrateToComponent(final String tagKey, final String componentKey) {
            final Object value = this.tag.getGeneric(tagKey);
            if (value != null) {
                this.tag.remove(tagKey);
                this.components.setGeneric(componentKey, value);
            }
        }
        
        public void tagMigrateNonEmptyListToComponent(final String tagKey, final String componentKey) {
            final Object value = this.tag.getGeneric(tagKey);
            if (value != null) {
                this.tag.remove(tagKey);
                if (value instanceof final ListType list) {
                    if (list.size() <= 0) {
                        return;
                    }
                }
                this.components.setGeneric(componentKey, value);
            }
        }
        
        public void tagMigrateToComponent(final String tagKey, final String componentKey, final int defaultComponent) {
            final int value = this.tag.getInt(tagKey, defaultComponent);
            this.tag.remove(tagKey);
            if (value != defaultComponent) {
                this.components.setGeneric(componentKey, value);
            }
        }
        
        public void componentSetBoolean(final String key, final boolean value) {
            this.components.setBoolean(key, value);
        }
        
        public void componentSetString(final String key, final String value) {
            this.components.setString(key, value);
        }
        
        public void componentSetList(final String key, final ListType value) {
            this.components.setList(key, value);
        }
        
        public void componentSetMap(final String key, final MapType value) {
            this.components.setMap(key, value);
        }
        
        public void componentSetGeneric(final String key, final Object value) {
            this.components.setGeneric(key, value);
        }
        
        public MapType serialize() {
            final MapType ret = this.components.getTypeUtil().createEmptyMap();
            ret.setString("id", this.id);
            ret.setInt("count", this.count);
            if (!this.tag.isEmpty()) {
                this.components.setMap("minecraft:custom_data", this.tag);
            }
            if (!this.components.isEmpty()) {
                ret.setMap("components", this.components);
            }
            if (!this.root.isEmpty()) {
                for (final String key : this.root.keys()) {
                    if (ret.hasKey(key)) {
                        continue;
                    }
                    ret.setGeneric(key, this.root.getGeneric(key));
                }
            }
            return ret;
        }
    }
}
