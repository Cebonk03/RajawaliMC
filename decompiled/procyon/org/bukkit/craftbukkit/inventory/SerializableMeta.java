// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import com.google.common.collect.UnmodifiableIterator;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.NoSuchElementException;
import java.lang.reflect.InvocationTargetException;
import net.minecraft.core.component.DataComponentType;
import org.bukkit.block.Banner;
import com.google.common.base.Preconditions;
import org.bukkit.inventory.meta.ItemMeta;
import java.util.Map;
import java.lang.reflect.Constructor;
import com.google.common.collect.ImmutableMap;
import org.bukkit.configuration.serialization.SerializableAs;
import org.bukkit.configuration.serialization.ConfigurationSerializable;

@SerializableAs("ItemMeta")
public final class SerializableMeta implements ConfigurationSerializable
{
    static final String TYPE_FIELD = "meta-type";
    static final ImmutableMap<Class<? extends CraftMetaItem>, String> classMap;
    static final ImmutableMap<String, Constructor<? extends CraftMetaItem>> constructorMap;
    
    private SerializableMeta() {
    }
    
    public static ItemMeta deserialize(final Map<String, Object> map) throws Throwable {
        Preconditions.checkArgument(map != null, (Object)"Cannot deserialize null map");
        final String type = getString(map, "meta-type", false);
        final Constructor<? extends CraftMetaItem> constructor = SerializableMeta.constructorMap.get(type);
        if (constructor == null) {
            throw new IllegalArgumentException(type + " is not a valid meta-type");
        }
        try {
            CraftMetaItem meta = (CraftMetaItem)constructor.newInstance(map);
            if (meta instanceof final CraftMetaBlockState state) {
                if (state.hasBlockState() && state.getBlockState() instanceof Banner) {
                    meta = new CraftMetaShield(meta);
                    meta.unhandledTags.clear(CraftMetaShield.BASE_COLOR.TYPE);
                }
            }
            return meta;
        }
        catch (final InstantiationException | IllegalAccessException e) {
            throw new AssertionError((Object)e);
        }
        catch (final InvocationTargetException e2) {
            throw e2.getCause();
        }
    }
    
    @Override
    public Map<String, Object> serialize() {
        throw new AssertionError();
    }
    
    public static String getString(final Map<?, ?> map, final Object field, final boolean nullable) {
        return getObject(String.class, map, field, nullable);
    }
    
    public static boolean getBoolean(final Map<?, ?> map, final Object field) {
        final Boolean value = getObject(Boolean.class, map, field, true);
        return value != null && value;
    }
    
    public static int getInteger(final Map<?, ?> map, final Object field) {
        final Integer value = getObject(Integer.class, map, field, true);
        return (value != null) ? value : 0;
    }
    
    public static <T> T getObject(final Class<T> clazz, final Map<?, ?> map, final Object field, final boolean nullable) {
        final Object object = map.get(field);
        if (clazz.isInstance(object)) {
            return clazz.cast(object);
        }
        if ((clazz == Float.class || clazz == Double.class) && Number.class.isInstance(object)) {
            final Number number = Number.class.cast(object);
            if (clazz == Float.class) {
                return clazz.cast(number.floatValue());
            }
            return clazz.cast(number.doubleValue());
        }
        else {
            if (object != null) {
                throw new IllegalArgumentException(String.valueOf(field) + "(" + String.valueOf(object) + ") is not a valid " + String.valueOf(clazz));
            }
            if (!nullable) {
                throw new NoSuchElementException(String.valueOf(map) + " does not contain " + String.valueOf(field));
            }
            return null;
        }
    }
    
    public static <T> Optional<T> getObjectOptionally(final Class<T> clazz, final Map<?, ?> map, final Object field, final boolean nullable) {
        return Optional.ofNullable((T)getObject((Class<T>)clazz, map, field, nullable));
    }
    
    public static <T> List<T> getList(final Class<T> clazz, final Map<?, ?> map, final Object field) {
        final List<T> result = new ArrayList<T>();
        final List<?> list = getObject(List.class, map, field, true);
        if (list == null || list.isEmpty()) {
            return result;
        }
        for (final Object object : list) {
            T cast = null;
            if (clazz.isInstance(object)) {
                cast = clazz.cast(object);
            }
            if ((clazz == Float.class || clazz == Double.class) && Number.class.isInstance(object)) {
                final Number number = Number.class.cast(object);
                if (clazz == Float.class) {
                    cast = clazz.cast(number.floatValue());
                }
                else {
                    cast = clazz.cast(number.doubleValue());
                }
            }
            if (cast != null) {
                result.add(cast);
            }
        }
        return result;
    }
    
    static {
        classMap = ImmutableMap.builder().put(CraftMetaArmor.class, "ARMOR").put((Class<CraftMetaArmor>)CraftMetaArmorStand.class, "ARMOR_STAND").put((Class<CraftMetaArmor>)CraftMetaBanner.class, "BANNER").put((Class<CraftMetaArmor>)CraftMetaBlockState.class, "TILE_ENTITY").put((Class<CraftMetaArmor>)CraftMetaBook.class, "BOOK").put((Class<CraftMetaArmor>)CraftMetaBookSigned.class, "BOOK_SIGNED").put((Class<CraftMetaArmor>)CraftMetaSkull.class, "SKULL").put((Class<CraftMetaArmor>)CraftMetaLeatherArmor.class, "LEATHER_ARMOR").put((Class<CraftMetaArmor>)CraftMetaColorableArmor.class, "COLORABLE_ARMOR").put((Class<CraftMetaArmor>)CraftMetaMap.class, "MAP").put((Class<CraftMetaArmor>)CraftMetaPotion.class, "POTION").put((Class<CraftMetaArmor>)CraftMetaShield.class, "SHIELD").put((Class<CraftMetaArmor>)CraftMetaSpawnEgg.class, "SPAWN_EGG").put((Class<CraftMetaArmor>)CraftMetaEnchantedBook.class, "ENCHANTED").put((Class<CraftMetaArmor>)CraftMetaFirework.class, "FIREWORK").put((Class<CraftMetaArmor>)CraftMetaCharge.class, "FIREWORK_EFFECT").put((Class<CraftMetaArmor>)CraftMetaKnowledgeBook.class, "KNOWLEDGE_BOOK").put((Class<CraftMetaArmor>)CraftMetaTropicalFishBucket.class, "TROPICAL_FISH_BUCKET").put((Class<CraftMetaArmor>)CraftMetaAxolotlBucket.class, "AXOLOTL_BUCKET").put((Class<CraftMetaArmor>)CraftMetaCrossbow.class, "CROSSBOW").put((Class<CraftMetaArmor>)CraftMetaSuspiciousStew.class, "SUSPICIOUS_STEW").put((Class<CraftMetaArmor>)CraftMetaEntityTag.class, "ENTITY_TAG").put((Class<CraftMetaArmor>)CraftMetaCompass.class, "COMPASS").put((Class<CraftMetaArmor>)CraftMetaBundle.class, "BUNDLE").put((Class<CraftMetaArmor>)CraftMetaMusicInstrument.class, "MUSIC_INSTRUMENT").put((Class<CraftMetaArmor>)CraftMetaOminousBottle.class, "OMINOUS_BOTTLE").put((Class<CraftMetaArmor>)CraftMetaItem.class, "UNSPECIFIC").build();
        final ImmutableMap.Builder<String, Constructor<? extends CraftMetaItem>> classConstructorBuilder = ImmutableMap.builder();
        for (final Map.Entry<Class<? extends CraftMetaItem>, String> mapping : SerializableMeta.classMap.entrySet()) {
            try {
                classConstructorBuilder.put(mapping.getValue(), mapping.getKey().getDeclaredConstructor(Map.class));
            }
            catch (final NoSuchMethodException e) {
                throw new AssertionError((Object)e);
            }
        }
        constructorMap = classConstructorBuilder.build();
    }
}
