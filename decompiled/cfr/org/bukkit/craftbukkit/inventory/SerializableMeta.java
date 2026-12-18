/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.inventory;

import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableMap;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.bukkit.block.Banner;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.configuration.serialization.SerializableAs;
import org.bukkit.craftbukkit.inventory.CraftMetaArmor;
import org.bukkit.craftbukkit.inventory.CraftMetaArmorStand;
import org.bukkit.craftbukkit.inventory.CraftMetaAxolotlBucket;
import org.bukkit.craftbukkit.inventory.CraftMetaBanner;
import org.bukkit.craftbukkit.inventory.CraftMetaBlockState;
import org.bukkit.craftbukkit.inventory.CraftMetaBook;
import org.bukkit.craftbukkit.inventory.CraftMetaBookSigned;
import org.bukkit.craftbukkit.inventory.CraftMetaBundle;
import org.bukkit.craftbukkit.inventory.CraftMetaCharge;
import org.bukkit.craftbukkit.inventory.CraftMetaColorableArmor;
import org.bukkit.craftbukkit.inventory.CraftMetaCompass;
import org.bukkit.craftbukkit.inventory.CraftMetaCrossbow;
import org.bukkit.craftbukkit.inventory.CraftMetaEnchantedBook;
import org.bukkit.craftbukkit.inventory.CraftMetaEntityTag;
import org.bukkit.craftbukkit.inventory.CraftMetaFirework;
import org.bukkit.craftbukkit.inventory.CraftMetaItem;
import org.bukkit.craftbukkit.inventory.CraftMetaKnowledgeBook;
import org.bukkit.craftbukkit.inventory.CraftMetaLeatherArmor;
import org.bukkit.craftbukkit.inventory.CraftMetaMap;
import org.bukkit.craftbukkit.inventory.CraftMetaMusicInstrument;
import org.bukkit.craftbukkit.inventory.CraftMetaOminousBottle;
import org.bukkit.craftbukkit.inventory.CraftMetaPotion;
import org.bukkit.craftbukkit.inventory.CraftMetaShield;
import org.bukkit.craftbukkit.inventory.CraftMetaSkull;
import org.bukkit.craftbukkit.inventory.CraftMetaSpawnEgg;
import org.bukkit.craftbukkit.inventory.CraftMetaSuspiciousStew;
import org.bukkit.craftbukkit.inventory.CraftMetaTropicalFishBucket;
import org.bukkit.inventory.meta.ItemMeta;

@SerializableAs(value="ItemMeta")
public final class SerializableMeta
implements ConfigurationSerializable {
    static final String TYPE_FIELD = "meta-type";
    static final ImmutableMap<Class<? extends CraftMetaItem>, String> classMap = ImmutableMap.builder().put(CraftMetaArmor.class, "ARMOR").put(CraftMetaArmorStand.class, "ARMOR_STAND").put(CraftMetaBanner.class, "BANNER").put(CraftMetaBlockState.class, "TILE_ENTITY").put(CraftMetaBook.class, "BOOK").put(CraftMetaBookSigned.class, "BOOK_SIGNED").put(CraftMetaSkull.class, "SKULL").put(CraftMetaLeatherArmor.class, "LEATHER_ARMOR").put(CraftMetaColorableArmor.class, "COLORABLE_ARMOR").put(CraftMetaMap.class, "MAP").put(CraftMetaPotion.class, "POTION").put(CraftMetaShield.class, "SHIELD").put(CraftMetaSpawnEgg.class, "SPAWN_EGG").put(CraftMetaEnchantedBook.class, "ENCHANTED").put(CraftMetaFirework.class, "FIREWORK").put(CraftMetaCharge.class, "FIREWORK_EFFECT").put(CraftMetaKnowledgeBook.class, "KNOWLEDGE_BOOK").put(CraftMetaTropicalFishBucket.class, "TROPICAL_FISH_BUCKET").put(CraftMetaAxolotlBucket.class, "AXOLOTL_BUCKET").put(CraftMetaCrossbow.class, "CROSSBOW").put(CraftMetaSuspiciousStew.class, "SUSPICIOUS_STEW").put(CraftMetaEntityTag.class, "ENTITY_TAG").put(CraftMetaCompass.class, "COMPASS").put(CraftMetaBundle.class, "BUNDLE").put(CraftMetaMusicInstrument.class, "MUSIC_INSTRUMENT").put(CraftMetaOminousBottle.class, "OMINOUS_BOTTLE").put(CraftMetaItem.class, "UNSPECIFIC").build();
    static final ImmutableMap<String, Constructor<? extends CraftMetaItem>> constructorMap;
    private static transient /* synthetic */ String oCHPlcmHGW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SerializableMeta() {
    }

    public static ItemMeta deserialize(Map<String, Object> map) throws Throwable {
        Preconditions.checkArgument(map != null, "Cannot deserialize null map");
        String type = SerializableMeta.getString(map, TYPE_FIELD, false);
        Constructor<? extends CraftMetaItem> constructor = constructorMap.get(type);
        if (constructor == null) {
            throw new IllegalArgumentException(type + " is not a valid meta-type");
        }
        try {
            CraftMetaBlockState state;
            CraftMetaItem meta = constructor.newInstance(map);
            if (meta instanceof CraftMetaBlockState && (state = (CraftMetaBlockState)meta).hasBlockState() && state.getBlockState() instanceof Banner) {
                meta = new CraftMetaShield(meta);
                meta.unhandledTags.clear(CraftMetaShield.BASE_COLOR.TYPE);
            }
            return meta;
        }
        catch (IllegalAccessException | InstantiationException e) {
            throw new AssertionError((Object)e);
        }
        catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }

    @Override
    public Map<String, Object> serialize() {
        throw new AssertionError();
    }

    public static String getString(Map<?, ?> map, Object field, boolean nullable) {
        return SerializableMeta.getObject(String.class, map, field, nullable);
    }

    public static boolean getBoolean(Map<?, ?> map, Object field) {
        Boolean value = SerializableMeta.getObject(Boolean.class, map, field, true);
        return value != null && value != false;
    }

    public static int getInteger(Map<?, ?> map, Object field) {
        Integer value = SerializableMeta.getObject(Integer.class, map, field, true);
        return value != null ? value : 0;
    }

    public static <T> T getObject(Class<T> clazz, Map<?, ?> map, Object field, boolean nullable) {
        Object object = map.get(field);
        if (clazz.isInstance(object)) {
            return clazz.cast(object);
        }
        if ((clazz == Float.class || clazz == Double.class) && Number.class.isInstance(object)) {
            Number number = (Number)Number.class.cast(object);
            if (clazz == Float.class) {
                return clazz.cast(Float.valueOf(number.floatValue()));
            }
            return clazz.cast(number.doubleValue());
        }
        if (object == null) {
            if (!nullable) {
                throw new NoSuchElementException(String.valueOf(map) + " does not contain " + String.valueOf(field));
            }
            return null;
        }
        throw new IllegalArgumentException(String.valueOf(field) + "(" + String.valueOf(object) + ") is not a valid " + String.valueOf(clazz));
    }

    public static <T> Optional<T> getObjectOptionally(Class<T> clazz, Map<?, ?> map, Object field, boolean nullable) {
        return Optional.ofNullable(SerializableMeta.getObject(clazz, map, field, nullable));
    }

    public static <T> List<T> getList(Class<T> clazz, Map<?, ?> map, Object field) {
        ArrayList<Object> result = new ArrayList<Object>();
        List list = SerializableMeta.getObject(List.class, map, field, true);
        if (list == null || list.isEmpty()) {
            return result;
        }
        for (Object object : list) {
            Object cast = null;
            if (clazz.isInstance(object)) {
                cast = clazz.cast(object);
            }
            if ((clazz == Float.class || clazz == Double.class) && Number.class.isInstance(object)) {
                Number number = (Number)Number.class.cast(object);
                cast = clazz == Float.class ? (Object)clazz.cast(Float.valueOf(number.floatValue())) : (Object)clazz.cast(number.doubleValue());
            }
            if (cast == null) continue;
            result.add(cast);
        }
        return result;
    }

    static {
        ImmutableMap.Builder classConstructorBuilder = ImmutableMap.builder();
        for (Map.Entry mapping : classMap.entrySet()) {
            try {
                classConstructorBuilder.put((String)mapping.getValue(), ((Class)mapping.getKey()).getDeclaredConstructor(Map.class));
            }
            catch (NoSuchMethodException e) {
                throw new AssertionError((Object)e);
            }
        }
        constructorMap = classConstructorBuilder.build();
    }
}

