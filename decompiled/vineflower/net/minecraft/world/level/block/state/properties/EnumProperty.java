package net.minecraft.world.level.block.state.properties;

import ca.spottedleaf.moonrise.patches.blockstate_propertyaccess.PropertyAccess;
import com.google.common.collect.ImmutableMap;
import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.minecraft.util.StringRepresentable;

public final class EnumProperty<T extends Enum<T> & StringRepresentable> extends Property<T> implements PropertyAccess<T> {
   private final List<T> values;
   private final Map<String, T> names;
   private final int[] ordinalToIndex;
   private int[] idLookupTable;

   public final int moonrise$getIdFor(T value) {
      Class<T> target = this.getValueClass();
      return value.getClass() != target && value.getDeclaringClass() != target ? -1 : this.idLookupTable[value.ordinal()];
   }

   private void init() {
      Collection<T> values = this.getPossibleValues();
      Class<T> clazz = this.getValueClass();
      int id = 0;
      this.idLookupTable = new int[((Enum[])clazz.getEnumConstants()).length];
      Arrays.fill(this.idLookupTable, -1);
      T[] byId = (T[])((Enum[])Array.newInstance(clazz, values.size()));

      for (T value : values) {
         int valueId = id++;
         this.idLookupTable[value.ordinal()] = valueId;
         byId[valueId] = value;
      }

      this.moonrise$setById(byId);
   }

   private EnumProperty(String name, Class<T> clazz, List<T> values) {
      super(name, clazz);
      if (values.isEmpty()) {
         throw new IllegalArgumentException("Trying to make empty EnumProperty '" + name + "'");
      }

      this.values = List.copyOf(values);
      T[] enums = clazz.getEnumConstants();
      this.ordinalToIndex = new int[enums.length];

      for (T _enum : enums) {
         this.ordinalToIndex[_enum.ordinal()] = values.indexOf(_enum);
      }

      ImmutableMap.Builder<String, T> builder = ImmutableMap.builder();

      for (T _enum1 : values) {
         String serializedName = _enum1.getSerializedName();
         builder.put(serializedName, _enum1);
      }

      this.names = builder.buildOrThrow();
      this.init();
   }

   @Override
   public List<T> getPossibleValues() {
      return this.values;
   }

   @Override
   public Optional<T> getValue(String value) {
      return Optional.ofNullable(this.names.get(value));
   }

   public String getName(T value) {
      return value.getSerializedName();
   }

   public int getInternalIndex(T value) {
      return this.ordinalToIndex[value.ordinal()];
   }

   public boolean equals_unused(Object other) {
      return this == other || other instanceof EnumProperty<?> enumProperty && super.equals(other) && this.values.equals(enumProperty.values);
   }

   @Override
   public int generateHashCode() {
      int i = super.generateHashCode();
      return 31 * i + this.values.hashCode();
   }

   public static <T extends Enum<T> & StringRepresentable> EnumProperty<T> create(String name, Class<T> clazz) {
      return create(name, clazz, type -> true);
   }

   public static <T extends Enum<T> & StringRepresentable> EnumProperty<T> create(String name, Class<T> clazz, Predicate<T> filter) {
      return create(name, clazz, Arrays.<T>stream(clazz.getEnumConstants()).filter(filter).collect(Collectors.toList()));
   }

   @SafeVarargs
   public static <T extends Enum<T> & StringRepresentable> EnumProperty<T> create(String name, Class<T> clazz, T... values) {
      return create(name, clazz, List.of(values));
   }

   public static <T extends Enum<T> & StringRepresentable> EnumProperty<T> create(String name, Class<T> clazz, List<T> values) {
      return new EnumProperty<>(name, clazz, values);
   }
}
