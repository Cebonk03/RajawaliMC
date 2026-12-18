// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.legacy.enums;

import java.io.Serializable;
import org.bukkit.block.banner.PatternType;
import org.bukkit.map.MapCursor;
import org.bukkit.entity.Cat;
import org.bukkit.entity.Frog;
import org.bukkit.Sound;
import org.bukkit.entity.Villager;
import org.bukkit.Fluid;
import org.bukkit.block.Biome;
import org.bukkit.attribute.Attribute;
import java.util.function.Function;
import org.bukkit.Art;
import java.util.HashMap;
import java.lang.constant.ClassDesc;
import java.util.List;
import java.lang.reflect.Array;
import com.google.common.collect.Lists;
import com.google.common.base.Converter;
import org.bukkit.NamespacedKey;
import java.util.Locale;
import org.bukkit.craftbukkit.legacy.FieldRename;
import com.google.common.base.Optional;
import org.bukkit.craftbukkit.legacy.reroute.InjectPluginVersion;
import org.bukkit.craftbukkit.util.ApiVersion;
import org.bukkit.util.OldEnum;
import com.google.common.base.Enums;
import java.lang.reflect.Field;
import org.bukkit.craftbukkit.legacy.reroute.RerouteArgumentType;
import com.google.common.collect.ImmutableSet;
import java.util.Iterator;
import java.util.stream.Collectors;
import java.util.stream.Collector;
import org.bukkit.craftbukkit.legacy.reroute.RerouteReturnType;
import org.bukkit.craftbukkit.legacy.reroute.RerouteStatic;
import org.bukkit.craftbukkit.legacy.reroute.DoNotReroute;
import org.bukkit.Registry;
import org.bukkit.craftbukkit.util.ClassTraverser;
import java.util.Map;
import org.bukkit.craftbukkit.legacy.reroute.RequirePluginVersion;
import org.bukkit.craftbukkit.legacy.reroute.RequireCompatibility;
import org.bukkit.craftbukkit.legacy.reroute.NotInBukkit;

@Deprecated
@NotInBukkit
@RequireCompatibility("enum-compatibility-mode")
@RequirePluginVersion(maxInclusive = "1.20.6")
public class EnumEvil
{
    private static final Map<Class<?>, LegacyRegistryData> REGISTRIES;
    
    public static LegacyRegistryData getRegistryData(final Class<?> clazz) {
        final ClassTraverser it = new ClassTraverser(clazz);
        while (it.hasNext()) {
            final LegacyRegistryData registryData = EnumEvil.REGISTRIES.get(it.next());
            if (registryData != null) {
                return registryData;
            }
        }
        return null;
    }
    
    @DoNotReroute
    public static Registry<?> getRegistry(final Class<?> clazz) {
        final LegacyRegistryData registryData = getRegistryData(clazz);
        if (registryData != null) {
            return registryData.registry();
        }
        return null;
    }
    
    @RerouteStatic("com/google/common/collect/Maps")
    @RerouteReturnType("java/util/EnumSet")
    public static ImposterEnumMap newEnumMap(final Class<?> objectClass) {
        return new ImposterEnumMap(objectClass);
    }
    
    @RerouteStatic("com/google/common/collect/Maps")
    @RerouteReturnType("java/util/EnumSet")
    public static ImposterEnumMap newEnumMap(final Map map) {
        return new ImposterEnumMap(map);
    }
    
    @RerouteStatic("com/google/common/collect/Sets")
    public static Collector<?, ?, ?> toImmutableEnumSet() {
        return Collectors.toUnmodifiableSet();
    }
    
    @RerouteStatic("com/google/common/collect/Sets")
    @RerouteReturnType("java/util/EnumSet")
    public static ImposterEnumSet newEnumSet(final Iterable<?> iterable, final Class<?> clazz) {
        final ImposterEnumSet set = ImposterEnumSet.noneOf(clazz);
        for (final Object some : iterable) {
            set.add(some);
        }
        return set;
    }
    
    @RerouteStatic("com/google/common/collect/Sets")
    public static ImmutableSet<?> immutableEnumSet(final Iterable<?> iterable) {
        return ImmutableSet.of((Object)iterable);
    }
    
    @RerouteStatic("com/google/common/collect/Sets")
    public static ImmutableSet<?> immutableEnumSet(@RerouteArgumentType("java/lang/Enum") final Object first, @RerouteArgumentType("[java/lang/Enum") final Object... rest) {
        return ImmutableSet.of(first, rest);
    }
    
    @RerouteStatic("com/google/common/base/Enums")
    public static Field getField(@RerouteArgumentType("java/lang/Enum") final Object value) {
        if (value instanceof final Enum eValue) {
            return Enums.getField(eValue);
        }
        try {
            return value.getClass().getField(((OldEnum)value).name());
        }
        catch (final NoSuchFieldException impossible) {
            throw new AssertionError((Object)impossible);
        }
    }
    
    @RerouteStatic("com/google/common/base/Enums")
    public static Optional getIfPresent(final Class clazz, String name, @InjectPluginVersion final ApiVersion apiVersion) {
        if (clazz.isEnum()) {
            return Enums.getIfPresent(clazz, name);
        }
        final Registry registry = getRegistry(clazz);
        if (registry == null) {
            return Optional.absent();
        }
        name = FieldRename.rename(apiVersion, clazz.getName().replace('.', '/'), name);
        return Optional.fromNullable(registry.get(NamespacedKey.fromString(name.toLowerCase(Locale.ROOT))));
    }
    
    @RerouteStatic("com/google/common/base/Enums")
    public static Converter stringConverter(final Class clazz, @InjectPluginVersion final ApiVersion apiVersion) {
        if (clazz.isEnum()) {
            return Enums.stringConverter(clazz);
        }
        return new StringConverter(apiVersion, clazz);
    }
    
    public static Object[] getEnumConstants(final Class<?> clazz) {
        if (clazz.isEnum()) {
            return (Object[])clazz.getEnumConstants();
        }
        final Registry<?> registry = getRegistry(clazz);
        if (registry == null) {
            return (Object[])clazz.getEnumConstants();
        }
        final List<?> values = Lists.newArrayList((Iterable<?>)registry);
        final Object array = Array.newInstance(clazz, values.size());
        for (int i = 0; i < values.size(); ++i) {
            Array.set(array, i, values.get(i));
        }
        return (Object[])array;
    }
    
    public static String name(@RerouteArgumentType("java/lang/Enum") final Object object) {
        if (object instanceof final OldEnum oldEnum) {
            return oldEnum.name();
        }
        return ((Enum)object).name();
    }
    
    public static int compareTo(@RerouteArgumentType("java/lang/Enum") final Object object, @RerouteArgumentType("java/lang/Enum") final Object other) {
        if (object instanceof final OldEnum oldEnum) {
            return oldEnum.compareTo((OldEnum)other);
        }
        return ((Enum)object).compareTo((Enum)other);
    }
    
    public static Class<?> getDeclaringClass(@RerouteArgumentType("java/lang/Enum") final Object object) {
        final Class<?> clazz = object.getClass();
        final Class<?> zuper = clazz.getSuperclass();
        return (zuper == Enum.class) ? clazz : zuper;
    }
    
    public static java.util.Optional<Enum.EnumDesc> describeConstable(@RerouteArgumentType("java/lang/Enum") final Object object) {
        return (java.util.Optional<Enum.EnumDesc>)getDeclaringClass(object).describeConstable().map(c -> Enum.EnumDesc.of(c, name(object)));
    }
    
    @RerouteStatic("java/lang/Enum")
    @RerouteReturnType("java/lang/Enum")
    public static Object valueOf(final Class enumClass, String name, @InjectPluginVersion final ApiVersion apiVersion) {
        name = FieldRename.rename(apiVersion, enumClass.getName().replace('.', '/'), name);
        final LegacyRegistryData registryData = getRegistryData(enumClass);
        if (registryData != null) {
            return registryData.function().apply(name);
        }
        return Enum.valueOf((Class<Object>)enumClass, name);
    }
    
    public static String toString(@RerouteArgumentType("java/lang/Enum") final Object object) {
        return object.toString();
    }
    
    public static int ordinal(@RerouteArgumentType("java/lang/Enum") final Object object) {
        if (object instanceof final OldEnum oldEnum) {
            return oldEnum.ordinal();
        }
        return ((Enum)object).ordinal();
    }
    
    static {
        (REGISTRIES = new HashMap<Class<?>, LegacyRegistryData>()).put(Art.class, new LegacyRegistryData(Registry.ART, Art::valueOf));
        EnumEvil.REGISTRIES.put(Attribute.class, new LegacyRegistryData(Registry.ATTRIBUTE, Attribute::valueOf));
        EnumEvil.REGISTRIES.put(Biome.class, new LegacyRegistryData(Registry.BIOME, Biome::valueOf));
        EnumEvil.REGISTRIES.put(Fluid.class, new LegacyRegistryData(Registry.FLUID, Fluid::valueOf));
        EnumEvil.REGISTRIES.put(Villager.Type.class, new LegacyRegistryData(Registry.VILLAGER_TYPE, Villager.Type::valueOf));
        EnumEvil.REGISTRIES.put(Villager.Profession.class, new LegacyRegistryData(Registry.VILLAGER_PROFESSION, Villager.Profession::valueOf));
        EnumEvil.REGISTRIES.put(Sound.class, new LegacyRegistryData(Registry.SOUNDS, Sound::valueOf));
        EnumEvil.REGISTRIES.put(Frog.Variant.class, new LegacyRegistryData(Registry.FROG_VARIANT, Frog.Variant::valueOf));
        EnumEvil.REGISTRIES.put(Cat.Type.class, new LegacyRegistryData(Registry.CAT_VARIANT, Cat.Type::valueOf));
        EnumEvil.REGISTRIES.put(MapCursor.Type.class, new LegacyRegistryData(Registry.MAP_DECORATION_TYPE, MapCursor.Type::valueOf));
        EnumEvil.REGISTRIES.put(PatternType.class, new LegacyRegistryData(Registry.BANNER_PATTERN, PatternType::valueOf));
    }
    
    record LegacyRegistryData(Registry<?> registry, Function<String, ?> function) {}
    
    private static final class StringConverter<T extends OldEnum<T>> extends Converter<String, T> implements Serializable
    {
        private final ApiVersion apiVersion;
        private final Class<T> clazz;
        private transient LegacyRegistryData registryData;
        private static final long serialVersionUID = 0L;
        
        StringConverter(final ApiVersion apiVersion, final Class<T> clazz) {
            this.apiVersion = apiVersion;
            this.clazz = clazz;
        }
        
        @Override
        protected T doForward(String value) {
            if (this.registryData == null) {
                this.registryData = EnumEvil.getRegistryData(this.clazz);
            }
            value = FieldRename.rename(this.apiVersion, this.clazz.getName().replace('.', '/'), value);
            return (T)this.registryData.function().apply(value);
        }
        
        @Override
        protected String doBackward(final T enumValue) {
            return enumValue.name();
        }
        
        @Override
        public boolean equals(final Object object) {
            if (object instanceof StringConverter) {
                final StringConverter<?> that = (StringConverter<?>)object;
                return this.clazz.equals(that.clazz);
            }
            return false;
        }
        
        @Override
        public int hashCode() {
            return this.clazz.hashCode();
        }
        
        @Override
        public String toString() {
            return "Enums.stringConverter(" + this.clazz.getName() + ".class)";
        }
    }
}
