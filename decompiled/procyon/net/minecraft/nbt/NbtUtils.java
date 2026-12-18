// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.nbt;

import java.lang.invoke.CallSite;
import java.lang.reflect.UndeclaredThrowableException;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.SwitchBootstraps;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles;
import java.util.AbstractList;
import com.mojang.logging.LogUtils;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.ValueOutput;
import com.mojang.serialization.Dynamic;
import net.minecraft.SharedConstants;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import com.google.common.collect.ImmutableMap;
import java.util.stream.Stream;
import com.google.common.collect.Comparators;
import java.util.stream.Collector;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.network.chat.Component;
import java.util.List;
import com.google.common.base.Strings;
import java.util.Collections;
import com.google.common.collect.Lists;
import java.util.Locale;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.Blocks;
import java.util.Optional;
import java.util.function.Function;
import java.util.Objects;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.HolderGetter;
import com.google.common.annotations.VisibleForTesting;
import java.util.Iterator;
import java.util.Map;
import org.slf4j.Logger;
import com.google.common.base.Splitter;
import net.minecraft.world.level.block.Block;
import net.minecraft.resources.ResourceKey;
import com.mojang.serialization.Codec;
import java.util.Comparator;

public final class NbtUtils
{
    private static final Comparator<ListTag> YXZ_LISTTAG_INT_COMPARATOR;
    private static final Comparator<ListTag> YXZ_LISTTAG_DOUBLE_COMPARATOR;
    private static final Codec<ResourceKey<Block>> BLOCK_NAME_CODEC;
    public static final String SNBT_DATA_TAG = "data";
    private static final char PROPERTIES_START = '{';
    private static final char PROPERTIES_END = '}';
    private static final String ELEMENT_SEPARATOR = ",";
    private static final char KEY_VALUE_SEPARATOR = ':';
    private static final Splitter COMMA_SPLITTER;
    private static final Splitter COLON_SPLITTER;
    private static final Logger LOGGER;
    private static final int INDENT = 2;
    private static final int NOT_FOUND = -1;
    
    private NbtUtils() {
    }
    
    @VisibleForTesting
    public static boolean compareNbt(final Tag tag, final Tag other, final boolean compareListTag) {
        if (tag == other) {
            return true;
        }
        if (tag == null) {
            return true;
        }
        if (other == null) {
            return false;
        }
        if (!tag.getClass().equals(other.getClass())) {
            return false;
        }
        if (!(tag instanceof CompoundTag)) {
            if (tag instanceof final ListTag listTag) {
                if (compareListTag) {
                    final ListTag listTag2 = (ListTag)other;
                    if (listTag.isEmpty()) {
                        return listTag2.isEmpty();
                    }
                    if (listTag2.size() < listTag.size()) {
                        return false;
                    }
                    for (final Tag tag2 : listTag) {
                        boolean flag = false;
                        for (final Tag tag3 : listTag2) {
                            if (compareNbt(tag2, tag3, compareListTag)) {
                                flag = true;
                                break;
                            }
                        }
                        if (!flag) {
                            return false;
                        }
                    }
                    return true;
                }
            }
            return tag.equals(other);
        }
        final CompoundTag compoundTag = (CompoundTag)tag;
        final CompoundTag compoundTag2 = (CompoundTag)other;
        if (compoundTag2.size() < compoundTag.size()) {
            return false;
        }
        for (final Map.Entry<String, Tag> entry : compoundTag.entrySet()) {
            final Tag tag4 = entry.getValue();
            if (!compareNbt(tag4, compoundTag2.get(entry.getKey()), compareListTag)) {
                return false;
            }
        }
        return true;
    }
    
    public static BlockState readBlockState(final HolderGetter<Block> blockGetter, final CompoundTag tag) {
        final Optional<ResourceKey<Block>> read = tag.read("Name", NbtUtils.BLOCK_NAME_CODEC);
        Objects.requireNonNull(blockGetter);
        final Optional<? extends Holder<Block>> optional = (Optional<? extends Holder<Block>>)read.flatMap((Function<? super ResourceKey<Block>, ? extends Optional<?>>)blockGetter::get);
        if (optional.isEmpty()) {
            return Blocks.AIR.defaultBlockState();
        }
        final Block block = ((Holder)optional.get()).value();
        BlockState blockState = block.defaultBlockState();
        final Optional<CompoundTag> compound = tag.getCompound("Properties");
        if (compound.isPresent()) {
            final StateDefinition<Block, BlockState> stateDefinition = block.getStateDefinition();
            for (final String string : compound.get().keySet()) {
                final Property<?> property = stateDefinition.getProperty(string);
                if (property != null) {
                    blockState = setValueHelper(blockState, property, string, compound.get(), tag);
                }
            }
        }
        return blockState;
    }
    
    private static <S extends StateHolder<?, S>, T extends Comparable<T>> S setValueHelper(final S stateHolder, final Property<T> property, final String propertyName, final CompoundTag propertiesTag, final CompoundTag blockStateTag) {
        final Optional<String> string = propertiesTag.getString(propertyName);
        Objects.requireNonNull(property);
        final Optional<T> optional = (Optional<T>)string.flatMap((Function<? super String, ? extends Optional<?>>)property::getValue);
        if (optional.isPresent()) {
            return ((StateHolder<O, S>)stateHolder).setValue(property, optional.get());
        }
        NbtUtils.LOGGER.warn("Unable to read property: {} with value: {} for blockstate: {}", propertyName, propertiesTag.get(propertyName), blockStateTag);
        return stateHolder;
    }
    
    public static CompoundTag writeBlockState(final BlockState state) {
        final CompoundTag compoundTag = new CompoundTag();
        compoundTag.putString("Name", BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString());
        final Map<Property<?>, Comparable<?>> values = state.getValues();
        if (!values.isEmpty()) {
            final CompoundTag compoundTag2 = new CompoundTag();
            for (final Map.Entry<Property<?>, Comparable<?>> entry : values.entrySet()) {
                final Property<?> property = entry.getKey();
                compoundTag2.putString(property.getName(), getName(property, entry.getValue()));
            }
            compoundTag.put("Properties", compoundTag2);
        }
        return compoundTag;
    }
    
    public static CompoundTag writeFluidState(final FluidState state) {
        final CompoundTag compoundTag = new CompoundTag();
        compoundTag.putString("Name", BuiltInRegistries.FLUID.getKey(state.getType()).toString());
        final Map<Property<?>, Comparable<?>> values = state.getValues();
        if (!values.isEmpty()) {
            final CompoundTag compoundTag2 = new CompoundTag();
            for (final Map.Entry<Property<?>, Comparable<?>> entry : values.entrySet()) {
                final Property<?> property = entry.getKey();
                compoundTag2.putString(property.getName(), getName(property, entry.getValue()));
            }
            compoundTag.put("Properties", compoundTag2);
        }
        return compoundTag;
    }
    
    private static <T extends Comparable<T>> String getName(final Property<T> property, final Comparable<?> value) {
        return property.getName((T)value);
    }
    
    public static String prettyPrint(final Tag tag) {
        return prettyPrint(tag, false);
    }
    
    public static String prettyPrint(final Tag tag, final boolean prettyPrintArray) {
        return prettyPrint(new StringBuilder(), tag, 0, prettyPrintArray).toString();
    }
    
    public static StringBuilder prettyPrint(final StringBuilder stringBuilder, final Tag tag, final int indentLevel, final boolean prettyPrintArray) {
        Objects.requireNonNull(tag);
        StringBuilder append = null;
        switch (/* invokedynamic(!) */ProcyonInvokeDynamicHelper_60.invoke(tag, false)) {
            case 0: {
                final PrimitiveTag primitiveTag = (PrimitiveTag)tag;
                append = stringBuilder.append(primitiveTag);
                break;
            }
            case 1: {
                final EndTag endTag = (EndTag)tag;
                append = stringBuilder;
                break;
            }
            case 2: {
                final ByteArrayTag byteArrayTag = (ByteArrayTag)tag;
                final byte[] asByteArray = byteArrayTag.getAsByteArray();
                final int i = asByteArray.length;
                indent(indentLevel, stringBuilder).append("byte[").append(i).append("] {\n");
                if (prettyPrintArray) {
                    indent(indentLevel + 1, stringBuilder);
                    for (int i2 = 0; i2 < asByteArray.length; ++i2) {
                        if (i2 != 0) {
                            stringBuilder.append(',');
                        }
                        if (i2 % 16 == 0 && i2 / 16 > 0) {
                            stringBuilder.append('\n');
                            if (i2 < asByteArray.length) {
                                indent(indentLevel + 1, stringBuilder);
                            }
                        }
                        else if (i2 != 0) {
                            stringBuilder.append(' ');
                        }
                        stringBuilder.append(String.format(Locale.ROOT, "0x%02X", asByteArray[i2] & 0xFF));
                    }
                }
                else {
                    indent(indentLevel + 1, stringBuilder).append(" // Skipped, supply withBinaryBlobs true");
                }
                stringBuilder.append('\n');
                indent(indentLevel, stringBuilder).append('}');
                append = stringBuilder;
                break;
            }
            case 3: {
                final ListTag listTag = (ListTag)tag;
                final int i = listTag.size();
                indent(indentLevel, stringBuilder).append("list").append("[").append(i).append("] [");
                if (i != 0) {
                    stringBuilder.append('\n');
                }
                for (int i2 = 0; i2 < i; ++i2) {
                    if (i2 != 0) {
                        stringBuilder.append(",\n");
                    }
                    indent(indentLevel + 1, stringBuilder);
                    prettyPrint(stringBuilder, listTag.get(i2), indentLevel + 1, prettyPrintArray);
                }
                if (i != 0) {
                    stringBuilder.append('\n');
                }
                indent(indentLevel, stringBuilder).append(']');
                append = stringBuilder;
                break;
            }
            case 4: {
                final IntArrayTag intArrayTag = (IntArrayTag)tag;
                final int[] asIntArray = intArrayTag.getAsIntArray();
                int i3 = 0;
                for (final int i4 : asIntArray) {
                    i3 = Math.max(i3, String.format(Locale.ROOT, "%X", i4).length());
                }
                final int i5 = asIntArray.length;
                indent(indentLevel, stringBuilder).append("int[").append(i5).append("] {\n");
                if (prettyPrintArray) {
                    indent(indentLevel + 1, stringBuilder);
                    for (int i6 = 0; i6 < asIntArray.length; ++i6) {
                        if (i6 != 0) {
                            stringBuilder.append(',');
                        }
                        if (i6 % 16 == 0 && i6 / 16 > 0) {
                            stringBuilder.append('\n');
                            if (i6 < asIntArray.length) {
                                indent(indentLevel + 1, stringBuilder);
                            }
                        }
                        else if (i6 != 0) {
                            stringBuilder.append(' ');
                        }
                        stringBuilder.append(String.format(Locale.ROOT, "0x%0" + i3, asIntArray[i6]));
                    }
                }
                else {
                    indent(indentLevel + 1, stringBuilder).append(" // Skipped, supply withBinaryBlobs true");
                }
                stringBuilder.append('\n');
                indent(indentLevel, stringBuilder).append('}');
                append = stringBuilder;
                break;
            }
            case 5: {
                final CompoundTag compoundTag = (CompoundTag)tag;
                final List<String> list = (List<String>)Lists.newArrayList((Iterable<?>)compoundTag.keySet());
                Collections.sort(list);
                indent(indentLevel, stringBuilder).append('{');
                if (stringBuilder.length() - stringBuilder.lastIndexOf("\n") > 2 * (indentLevel + 1)) {
                    stringBuilder.append('\n');
                    indent(indentLevel + 1, stringBuilder);
                }
                final int i5 = list.stream().mapToInt(String::length).max().orElse(0);
                final String repeated = Strings.repeat(" ", i5);
                for (int i7 = 0; i7 < list.size(); ++i7) {
                    if (i7 != 0) {
                        stringBuilder.append(",\n");
                    }
                    final String string = list.get(i7);
                    indent(indentLevel + 1, stringBuilder).append('\"').append(string).append('\"').append(repeated, 0, repeated.length() - string.length()).append(": ");
                    prettyPrint(stringBuilder, compoundTag.get(string), indentLevel + 1, prettyPrintArray);
                }
                if (!list.isEmpty()) {
                    stringBuilder.append('\n');
                }
                indent(indentLevel, stringBuilder).append('}');
                append = stringBuilder;
                break;
            }
            case 6: {
                final LongArrayTag longArrayTag = (LongArrayTag)tag;
                final long[] asLongArray = longArrayTag.getAsLongArray();
                long l = 0L;
                for (final long l2 : asLongArray) {
                    l = Math.max(l, String.format(Locale.ROOT, "%X", l2).length());
                }
                final long l3 = asLongArray.length;
                indent(indentLevel, stringBuilder).append("long[").append(l3).append("] {\n");
                if (prettyPrintArray) {
                    indent(indentLevel + 1, stringBuilder);
                    for (int i8 = 0; i8 < asLongArray.length; ++i8) {
                        if (i8 != 0) {
                            stringBuilder.append(',');
                        }
                        if (i8 % 16 == 0 && i8 / 16 > 0) {
                            stringBuilder.append('\n');
                            if (i8 < asLongArray.length) {
                                indent(indentLevel + 1, stringBuilder);
                            }
                        }
                        else if (i8 != 0) {
                            stringBuilder.append(' ');
                        }
                        stringBuilder.append(String.format(Locale.ROOT, "0x%0" + l, asLongArray[i8]));
                    }
                }
                else {
                    indent(indentLevel + 1, stringBuilder).append(" // Skipped, supply withBinaryBlobs true");
                }
                stringBuilder.append('\n');
                indent(indentLevel, stringBuilder).append('}');
                append = stringBuilder;
                break;
            }
            default: {
                throw new MatchException(null, null);
            }
        }
        return append;
    }
    
    private static StringBuilder indent(final int indentLevel, final StringBuilder stringBuilder) {
        final int i = stringBuilder.lastIndexOf("\n") + 1;
        for (int i2 = stringBuilder.length() - i, i3 = 0; i3 < 2 * indentLevel - i2; ++i3) {
            stringBuilder.append(' ');
        }
        return stringBuilder;
    }
    
    public static Component toPrettyComponent(final Tag tag) {
        return new TextComponentTagVisitor("").visit(tag);
    }
    
    public static String structureToSnbt(final CompoundTag tag) {
        return new SnbtPrinterTagVisitor().visit(packStructureTemplate(tag));
    }
    
    public static CompoundTag snbtToStructure(final String text) throws CommandSyntaxException {
        return unpackStructureTemplate(TagParser.parseCompoundFully(text));
    }
    
    @VisibleForTesting
    static CompoundTag packStructureTemplate(final CompoundTag tag) {
        final Optional<ListTag> list = tag.getList("palettes");
        ListTag listOrEmpty;
        if (list.isPresent()) {
            listOrEmpty = list.get().getListOrEmpty(0);
        }
        else {
            listOrEmpty = tag.getListOrEmpty("palette");
        }
        final ListTag listTag = listOrEmpty.compoundStream().map((Function<? super CompoundTag, ?>)NbtUtils::packBlockState).map((Function<? super Object, ?>)StringTag::valueOf).collect((Collector<? super Object, ?, ListTag>)Collectors.toCollection((Supplier<R>)ListTag::new));
        tag.put("palette", listTag);
        if (list.isPresent()) {
            final ListTag listTag2 = new ListTag();
            final ListTag listTag3;
            list.get().stream().flatMap(tag1 -> tag1.asList().stream()).forEach(listTag3 -> {
                final CompoundTag compoundTag = new CompoundTag();
                for (int i = 0; i < listTag3.size(); ++i) {
                    compoundTag.putString(listTag.getString(i).orElseThrow(), packBlockState(listTag3.getCompound(i).orElseThrow()));
                }
                ((AbstractList<CompoundTag>)listTag1).add(compoundTag);
                return;
            });
            tag.put("palettes", listTag2);
        }
        final Optional<ListTag> list2 = tag.getList("entities");
        if (list2.isPresent()) {
            final ListTag listTag3 = list2.get().compoundStream().sorted(Comparator.comparing(compoundTag -> compoundTag.getList("pos"), (Comparator<? super Object>)Comparators.emptiesLast((Comparator<? super Object>)NbtUtils.YXZ_LISTTAG_DOUBLE_COMPARATOR))).collect((Collector<? super CompoundTag, ?, ListTag>)Collectors.toCollection((Supplier<R>)ListTag::new));
            tag.put("entities", listTag3);
        }
        final ListTag listTag3 = tag.getList("blocks").stream().flatMap((Function<? super ListTag, ? extends Stream<?>>)ListTag::compoundStream).sorted(Comparator.comparing(compoundTag -> compoundTag.getList("pos"), (Comparator<? super Object>)Comparators.emptiesLast((Comparator<? super Object>)NbtUtils.YXZ_LISTTAG_INT_COMPARATOR))).peek(compoundTag -> compoundTag.putString("state", listTag.getString(compoundTag.getIntOr("state", 0)).orElseThrow())).collect((Collector<? super Object, ?, ListTag>)Collectors.toCollection((Supplier<R>)ListTag::new));
        tag.put("data", listTag3);
        tag.remove("blocks");
        return tag;
    }
    
    @VisibleForTesting
    static CompoundTag unpackStructureTemplate(final CompoundTag tag) {
        final ListTag listOrEmpty = tag.getListOrEmpty("palette");
        final Map<String, Tag> map = listOrEmpty.stream().flatMap(tag1 -> tag1.asString().stream()).collect((Collector<? super Object, ?, Map<String, Tag>>)ImmutableMap.toImmutableMap((Function<? super Object, ?>)Function.identity(), (Function<? super Object, ?>)NbtUtils::unpackBlockState));
        final Optional<ListTag> list = tag.getList("palettes");
        if (list.isPresent()) {
            tag.put("palettes", list.get().compoundStream().map(compoundTag1 -> map.keySet().stream().map(string1 -> compoundTag1.getString(string1).orElseThrow()).map(NbtUtils::unpackBlockState).collect(Collectors.toCollection(ListTag::new))).collect((Collector<? super Object, ?, Tag>)Collectors.toCollection((Supplier<R>)ListTag::new)));
            tag.remove("palette");
        }
        else {
            tag.put("palette", map.values().stream().collect((Collector<? super Tag, ?, Tag>)Collectors.toCollection((Supplier<R>)ListTag::new)));
        }
        final Optional<ListTag> list2 = tag.getList("data");
        if (list2.isPresent()) {
            final Object2IntMap<String> map2 = new Object2IntOpenHashMap<String>();
            map2.defaultReturnValue(-1);
            for (int i = 0; i < listOrEmpty.size(); ++i) {
                map2.put(listOrEmpty.getString(i).orElseThrow(), i);
            }
            final ListTag listTag = list2.get();
            for (int i2 = 0; i2 < listTag.size(); ++i2) {
                final CompoundTag compoundTag = listTag.getCompound(i2).orElseThrow();
                final String string = compoundTag.getString("state").orElseThrow();
                final int _int = map2.getInt(string);
                if (_int == -1) {
                    throw new IllegalStateException("Entry " + string + " missing from palette");
                }
                compoundTag.putInt("state", _int);
            }
            tag.put("blocks", listTag);
            tag.remove("data");
        }
        return tag;
    }
    
    @VisibleForTesting
    static String packBlockState(final CompoundTag tag) {
        final StringBuilder stringBuilder = new StringBuilder(tag.getString("Name").orElseThrow());
        tag.getCompound("Properties").ifPresent(compoundTag -> {
            final String string = compoundTag.entrySet().stream().sorted((Comparator<? super Object>)Map.Entry.comparingByKey()).map(entry -> (String)entry.getKey() + ":" + (String)entry.getValue().asString().orElseThrow()).collect((Collector<? super Object, ?, String>)Collectors.joining(","));
            stringBuilder.append('{').append(string).append('}');
            return;
        });
        return stringBuilder.toString();
    }
    
    @VisibleForTesting
    static CompoundTag unpackBlockState(final String blockStateText) {
        final CompoundTag compoundTag = new CompoundTag();
        final int index = blockStateText.indexOf(123);
        String sub;
        if (index >= 0) {
            sub = blockStateText.substring(0, index);
            final CompoundTag compoundTag2 = new CompoundTag();
            if (index + 2 <= blockStateText.length()) {
                final String sub2 = blockStateText.substring(index + 1, blockStateText.indexOf(125, index));
                NbtUtils.COMMA_SPLITTER.split(sub2).forEach(string -> {
                    final List<String> parts = NbtUtils.COLON_SPLITTER.splitToList(string);
                    if (parts.size() == 2) {
                        compoundTag1.putString(parts.get(0), parts.get(1));
                    }
                    else {
                        NbtUtils.LOGGER.error("Something went wrong parsing: '{}' -- incorrect gamedata!", blockStateText);
                    }
                    return;
                });
                compoundTag.put("Properties", compoundTag2);
            }
        }
        else {
            sub = blockStateText;
        }
        compoundTag.putString("Name", sub);
        return compoundTag;
    }
    
    public static CompoundTag addCurrentDataVersion(final CompoundTag tag) {
        final int version = SharedConstants.getCurrentVersion().dataVersion().version();
        return addDataVersion(tag, version);
    }
    
    public static CompoundTag addDataVersion(final CompoundTag tag, final int dataVersion) {
        tag.putInt("DataVersion", dataVersion);
        return tag;
    }
    
    public static Dynamic<Tag> addCurrentDataVersion(final Dynamic<Tag> dynamic) {
        final int version = SharedConstants.getCurrentVersion().dataVersion().version();
        return addDataVersion(dynamic, version);
    }
    
    public static Dynamic<Tag> addDataVersion(final Dynamic<Tag> dynamic, final int dataVersion) {
        return dynamic.set("DataVersion", dynamic.createInt(dataVersion));
    }
    
    public static void addCurrentDataVersion(final ValueOutput output) {
        final int version = SharedConstants.getCurrentVersion().dataVersion().version();
        addDataVersion(output, version);
    }
    
    public static void addDataVersion(final ValueOutput output, final int dataVersion) {
        output.putInt("DataVersion", dataVersion);
    }
    
    public static int getDataVersion(final CompoundTag tag) {
        return getDataVersion(tag, -1);
    }
    
    public static int getDataVersion(final CompoundTag tag, final int defaultValue) {
        return tag.getIntOr("DataVersion", defaultValue);
    }
    
    public static int getDataVersion(final Dynamic<?> tag, final int defaultValue) {
        return tag.get("DataVersion").asInt(defaultValue);
    }
    
    static {
        YXZ_LISTTAG_INT_COMPARATOR = Comparator.comparingInt(listTag -> listTag.getIntOr(1, 0)).thenComparingInt(listTag -> listTag.getIntOr(0, 0)).thenComparingInt(listTag -> listTag.getIntOr(2, 0));
        YXZ_LISTTAG_DOUBLE_COMPARATOR = Comparator.comparingDouble(listTag -> listTag.getDoubleOr(1, 0.0)).thenComparingDouble(listTag -> listTag.getDoubleOr(0, 0.0)).thenComparingDouble(listTag -> listTag.getDoubleOr(2, 0.0));
        BLOCK_NAME_CODEC = ResourceKey.codec((ResourceKey<? extends Registry<Block>>)Registries.BLOCK);
        COMMA_SPLITTER = Splitter.on(",");
        COLON_SPLITTER = Splitter.on(':').limit(2);
        LOGGER = LogUtils.getLogger();
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_60
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_60.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_60.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_60.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_60.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_60.LOOKUP;
                try {
                    handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), PrimitiveTag.class, EndTag.class, ByteArrayTag.class, ListTag.class, IntArrayTag.class, CompoundTag.class, LongArrayTag.class)).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_60.fence = 1;
                ProcyonInvokeDynamicHelper_60.handle = handle;
                ProcyonInvokeDynamicHelper_60.fence = 0;
            }
            return handle;
        }
        
        private static int invoke(Object p0, int p1) {
            try {
                return ProcyonInvokeDynamicHelper_60.handle().invokeExact(p0, p1);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
}
