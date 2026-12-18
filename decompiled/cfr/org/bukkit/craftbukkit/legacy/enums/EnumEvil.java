/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.legacy.enums;

import com.google.common.base.Converter;
import com.google.common.base.Enums;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import java.io.Serializable;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import org.bukkit.Art;
import org.bukkit.Fluid;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.Biome;
import org.bukkit.block.banner.PatternType;
import org.bukkit.craftbukkit.legacy.FieldRename;
import org.bukkit.craftbukkit.legacy.enums.ImposterEnumMap;
import org.bukkit.craftbukkit.legacy.enums.ImposterEnumSet;
import org.bukkit.craftbukkit.legacy.reroute.DoNotReroute;
import org.bukkit.craftbukkit.legacy.reroute.InjectPluginVersion;
import org.bukkit.craftbukkit.legacy.reroute.NotInBukkit;
import org.bukkit.craftbukkit.legacy.reroute.RequireCompatibility;
import org.bukkit.craftbukkit.legacy.reroute.RequirePluginVersion;
import org.bukkit.craftbukkit.legacy.reroute.RerouteArgumentType;
import org.bukkit.craftbukkit.legacy.reroute.RerouteReturnType;
import org.bukkit.craftbukkit.legacy.reroute.RerouteStatic;
import org.bukkit.craftbukkit.util.ApiVersion;
import org.bukkit.craftbukkit.util.ClassTraverser;
import org.bukkit.entity.Cat;
import org.bukkit.entity.Frog;
import org.bukkit.entity.Villager;
import org.bukkit.map.MapCursor;
import org.bukkit.util.OldEnum;

@Deprecated
@NotInBukkit
@RequireCompatibility(value="enum-compatibility-mode")
@RequirePluginVersion(maxInclusive="1.20.6")
public class EnumEvil {
    private static final Map<Class<?>, LegacyRegistryData> REGISTRIES = new HashMap();
    private static transient /* synthetic */ String WoSHDCepra = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static LegacyRegistryData getRegistryData(Class<?> clazz) {
        ClassTraverser it = new ClassTraverser(clazz);
        while (it.hasNext()) {
            LegacyRegistryData registryData = REGISTRIES.get(it.next());
            if (registryData == null) continue;
            return registryData;
        }
        return null;
    }

    @DoNotReroute
    public static Registry<?> getRegistry(Class<?> clazz) {
        LegacyRegistryData registryData = EnumEvil.getRegistryData(clazz);
        if (registryData != null) {
            return registryData.registry();
        }
        return null;
    }

    @RerouteStatic(value="com/google/common/collect/Maps")
    @RerouteReturnType(value="java/util/EnumSet")
    public static ImposterEnumMap newEnumMap(Class<?> objectClass) {
        return new ImposterEnumMap(objectClass);
    }

    @RerouteStatic(value="com/google/common/collect/Maps")
    @RerouteReturnType(value="java/util/EnumSet")
    public static ImposterEnumMap newEnumMap(Map map) {
        return new ImposterEnumMap(map);
    }

    @RerouteStatic(value="com/google/common/collect/Sets")
    public static Collector<?, ?, ?> toImmutableEnumSet() {
        return Collectors.toUnmodifiableSet();
    }

    @RerouteStatic(value="com/google/common/collect/Sets")
    @RerouteReturnType(value="java/util/EnumSet")
    public static ImposterEnumSet newEnumSet(Iterable<?> iterable, Class<?> clazz) {
        ImposterEnumSet set = ImposterEnumSet.noneOf(clazz);
        for (Object some : iterable) {
            set.add(some);
        }
        return set;
    }

    @RerouteStatic(value="com/google/common/collect/Sets")
    public static ImmutableSet<?> immutableEnumSet(Iterable<?> iterable) {
        return ImmutableSet.of(iterable);
    }

    @RerouteStatic(value="com/google/common/collect/Sets")
    public static ImmutableSet<?> immutableEnumSet(@RerouteArgumentType(value="java/lang/Enum") Object first, Object ... rest) {
        return ImmutableSet.of(first, rest);
    }

    @RerouteStatic(value="com/google/common/base/Enums")
    public static Field getField(@RerouteArgumentType(value="java/lang/Enum") Object value) {
        if (value instanceof Enum) {
            Enum eValue = (Enum)value;
            return Enums.getField(eValue);
        }
        try {
            return value.getClass().getField(((OldEnum)value).name());
        }
        catch (NoSuchFieldException impossible) {
            throw new AssertionError((Object)impossible);
        }
    }

    @RerouteStatic(value="com/google/common/base/Enums")
    public static com.google.common.base.Optional getIfPresent(Class clazz, String name, @InjectPluginVersion ApiVersion apiVersion) {
        if (clazz.isEnum()) {
            return Enums.getIfPresent(clazz, name);
        }
        Registry<?> registry = EnumEvil.getRegistry(clazz);
        if (registry == null) {
            return com.google.common.base.Optional.absent();
        }
        name = FieldRename.rename(apiVersion, clazz.getName().replace('.', '/'), name);
        return com.google.common.base.Optional.fromNullable(registry.get(NamespacedKey.fromString(name.toLowerCase(Locale.ROOT))));
    }

    @RerouteStatic(value="com/google/common/base/Enums")
    public static Converter stringConverter(Class clazz, @InjectPluginVersion ApiVersion apiVersion) {
        if (clazz.isEnum()) {
            return Enums.stringConverter(clazz);
        }
        return new StringConverter(apiVersion, clazz);
    }

    public static Object[] getEnumConstants(Class<?> clazz) {
        if (clazz.isEnum()) {
            return clazz.getEnumConstants();
        }
        Registry<?> registry = EnumEvil.getRegistry(clazz);
        if (registry == null) {
            return clazz.getEnumConstants();
        }
        ArrayList<?> values = Lists.newArrayList(registry);
        Object array = Array.newInstance(clazz, values.size());
        for (int i = 0; i < values.size(); ++i) {
            Array.set(array, i, values.get(i));
        }
        return (Object[])array;
    }

    public static String name(@RerouteArgumentType(value="java/lang/Enum") Object object) {
        if (object instanceof OldEnum) {
            return ((OldEnum)object).name();
        }
        return ((Enum)object).name();
    }

    public static int compareTo(@RerouteArgumentType(value="java/lang/Enum") Object object, @RerouteArgumentType(value="java/lang/Enum") Object other) {
        if (object instanceof OldEnum) {
            return ((OldEnum)object).compareTo((OldEnum)other);
        }
        return ((Enum)object).compareTo((Enum)other);
    }

    public static Class<?> getDeclaringClass(@RerouteArgumentType(value="java/lang/Enum") Object object) {
        Class<?> clazz = object.getClass();
        Class<?> zuper = clazz.getSuperclass();
        return zuper == Enum.class ? clazz : zuper;
    }

    public static Optional<Enum.EnumDesc> describeConstable(@RerouteArgumentType(value="java/lang/Enum") Object object) {
        return EnumEvil.getDeclaringClass(object).describeConstable().map(c -> Enum.EnumDesc.of(c, EnumEvil.name(object)));
    }

    @RerouteStatic(value="java/lang/Enum")
    @RerouteReturnType(value="java/lang/Enum")
    public static Object valueOf(Class enumClass, String name, @InjectPluginVersion ApiVersion apiVersion) {
        name = FieldRename.rename(apiVersion, enumClass.getName().replace('.', '/'), name);
        LegacyRegistryData registryData = EnumEvil.getRegistryData(enumClass);
        if (registryData != null) {
            return registryData.function().apply(name);
        }
        return Enum.valueOf(enumClass, name);
    }

    public static String toString(@RerouteArgumentType(value="java/lang/Enum") Object object) {
        return object.toString();
    }

    public static int ordinal(@RerouteArgumentType(value="java/lang/Enum") Object object) {
        if (object instanceof OldEnum) {
            return ((OldEnum)object).ordinal();
        }
        return ((Enum)object).ordinal();
    }

    static {
        REGISTRIES.put(Art.class, new LegacyRegistryData(Registry.ART, Art::valueOf));
        REGISTRIES.put(Attribute.class, new LegacyRegistryData(Registry.ATTRIBUTE, Attribute::valueOf));
        REGISTRIES.put(Biome.class, new LegacyRegistryData(Registry.BIOME, Biome::valueOf));
        REGISTRIES.put(Fluid.class, new LegacyRegistryData(Registry.FLUID, Fluid::valueOf));
        REGISTRIES.put(Villager.Type.class, new LegacyRegistryData(Registry.VILLAGER_TYPE, Villager.Type::valueOf));
        REGISTRIES.put(Villager.Profession.class, new LegacyRegistryData(Registry.VILLAGER_PROFESSION, Villager.Profession::valueOf));
        REGISTRIES.put(Sound.class, new LegacyRegistryData(Registry.SOUNDS, Sound::valueOf));
        REGISTRIES.put(Frog.Variant.class, new LegacyRegistryData(Registry.FROG_VARIANT, Frog.Variant::valueOf));
        REGISTRIES.put(Cat.Type.class, new LegacyRegistryData(Registry.CAT_VARIANT, Cat.Type::valueOf));
        REGISTRIES.put(MapCursor.Type.class, new LegacyRegistryData(Registry.MAP_DECORATION_TYPE, MapCursor.Type::valueOf));
        REGISTRIES.put(PatternType.class, new LegacyRegistryData(Registry.BANNER_PATTERN, PatternType::valueOf));
    }

    public record LegacyRegistryData(Registry<?> registry, Function<String, ?> function) {
        private static transient /* synthetic */ String igTkCUdwRB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }

    private static final class StringConverter<T extends OldEnum<T>>
    extends Converter<String, T>
    implements Serializable {
        private final ApiVersion apiVersion;
        private final Class<T> clazz;
        private transient LegacyRegistryData registryData;
        private static final long serialVersionUID = 0L;
        private static transient /* synthetic */ String TzSmEDYOYZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        StringConverter(ApiVersion apiVersion, Class<T> clazz) {
            this.apiVersion = apiVersion;
            this.clazz = clazz;
        }

        @Override
        protected T doForward(String value) {
            if (this.registryData == null) {
                this.registryData = EnumEvil.getRegistryData(this.clazz);
            }
            value = FieldRename.rename(this.apiVersion, this.clazz.getName().replace('.', '/'), value);
            return (T)((OldEnum)this.registryData.function().apply(value));
        }

        @Override
        protected String doBackward(T enumValue) {
            return enumValue.name();
        }

        @Override
        public boolean equals(Object object) {
            if (object instanceof StringConverter) {
                StringConverter that = (StringConverter)object;
                return this.clazz.equals(that.clazz);
            }
            return false;
        }

        public int hashCode() {
            return this.clazz.hashCode();
        }

        public String toString() {
            return "Enums.stringConverter(" + this.clazz.getName() + ".class)";
        }
    }
}

