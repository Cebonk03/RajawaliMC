// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands.data;

import java.lang.invoke.CallSite;
import java.lang.reflect.UndeclaredThrowableException;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.SwitchBootstraps;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles;
import java.util.stream.Collector;
import com.google.common.collect.ImmutableList;
import com.mojang.brigadier.Message;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.EndTag;
import net.minecraft.nbt.CollectionTag;
import net.minecraft.util.Mth;
import net.minecraft.nbt.NumericTag;
import java.util.Collections;
import net.minecraft.commands.arguments.NbtTagArgument;
import java.util.function.BiConsumer;
import java.util.ArrayList;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.nbt.PrimitiveTag;
import net.minecraft.nbt.StringTag;
import java.util.Objects;
import java.util.Collection;
import java.util.Iterator;
import java.util.function.Supplier;
import net.minecraft.nbt.CompoundTag;
import com.google.common.collect.Iterables;
import net.minecraft.nbt.Tag;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import net.minecraft.commands.arguments.NbtPathArgument;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.CompoundTagArgument;
import com.mojang.brigadier.builder.ArgumentBuilder;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import java.util.function.Function;
import java.util.List;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

public class DataCommands
{
    private static final SimpleCommandExceptionType ERROR_MERGE_UNCHANGED;
    private static final DynamicCommandExceptionType ERROR_GET_NOT_NUMBER;
    private static final DynamicCommandExceptionType ERROR_GET_NON_EXISTENT;
    private static final SimpleCommandExceptionType ERROR_MULTIPLE_TAGS;
    private static final DynamicCommandExceptionType ERROR_EXPECTED_OBJECT;
    private static final DynamicCommandExceptionType ERROR_EXPECTED_VALUE;
    private static final Dynamic2CommandExceptionType ERROR_INVALID_SUBSTRING;
    public static final List<Function<String, DataProvider>> ALL_PROVIDERS;
    public static final List<DataProvider> TARGET_PROVIDERS;
    public static final List<DataProvider> SOURCE_PROVIDERS;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        final LiteralArgumentBuilder<CommandSourceStack> literalArgumentBuilder = Commands.literal("data").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS));
        for (final DataProvider dataProvider : DataCommands.TARGET_PROVIDERS) {
            literalArgumentBuilder.then(dataProvider.wrap((ArgumentBuilder<CommandSourceStack, ?>)Commands.literal("merge"), argumentBuilder -> argumentBuilder.then(Commands.argument("nbt", (ArgumentType<Object>)CompoundTagArgument.compoundTag()).executes(commandContext -> mergeData(commandContext.getSource(), dataProvider.access(commandContext), CompoundTagArgument.getCompoundTag((CommandContext<Object>)commandContext, "nbt")))))).then(dataProvider.wrap((ArgumentBuilder<CommandSourceStack, ?>)Commands.literal("get"), argumentBuilder -> argumentBuilder.executes(commandContext -> getData(commandContext.getSource(), dataProvider.access(commandContext))).then(Commands.argument("path", (ArgumentType<Object>)NbtPathArgument.nbtPath()).executes(context -> getData(context.getSource(), dataProvider.access(context), NbtPathArgument.getPath(context, "path"))).then(Commands.argument("scale", (ArgumentType<Object>)DoubleArgumentType.doubleArg()).executes(context -> getNumeric(context.getSource(), dataProvider.access(context), NbtPathArgument.getPath(context, "path"), DoubleArgumentType.getDouble(context, "scale"))))))).then(dataProvider.wrap((ArgumentBuilder<CommandSourceStack, ?>)Commands.literal("remove"), argumentBuilder -> argumentBuilder.then(Commands.argument("path", (ArgumentType<Object>)NbtPathArgument.nbtPath()).executes(commandContext -> removeData(commandContext.getSource(), dataProvider.access(commandContext), NbtPathArgument.getPath(commandContext, "path")))))).then(decorateModification((argumentBuilder, dataManipulatorDecorator) -> argumentBuilder.then(Commands.literal("insert").then(Commands.argument("index", (ArgumentType<Object>)IntegerArgumentType.integer()).then(dataManipulatorDecorator.create((context, data, nbtPath, tags) -> nbtPath.insert(IntegerArgumentType.getInteger(context, "index"), data, tags))))).then(Commands.literal("prepend").then(dataManipulatorDecorator.create((context, sourceCompoundTag, nbtPath, tags) -> nbtPath.insert(0, sourceCompoundTag, tags)))).then(Commands.literal("append").then(dataManipulatorDecorator.create((context, sourceCompoundTag, nbtPath, tags) -> nbtPath.insert(-1, sourceCompoundTag, tags)))).then(Commands.literal("set").then(dataManipulatorDecorator.create((context, sourceCompoundTag, nbtPath, tags) -> nbtPath.set(sourceCompoundTag, Iterables.getLast((Iterable<Tag>)tags))))).then(Commands.literal("merge").then(dataManipulatorDecorator.create((context, sourceCompoundTag, nbtPath, tags) -> {
                final CompoundTag compoundTag5 = new CompoundTag();
                tags.iterator();
                final Iterator iterator2;
                while (iterator2.hasNext()) {
                    final Tag tag = iterator2.next();
                    if (NbtPathArgument.NbtPath.isTooDeep(tag, 0)) {
                        throw NbtPathArgument.ERROR_DATA_TOO_DEEP.create();
                    }
                    else if (tag instanceof final CompoundTag compoundTag6) {
                        compoundTag5.merge(compoundTag6);
                    }
                    else {
                        throw DataCommands.ERROR_EXPECTED_OBJECT.create(tag);
                    }
                }
                final Collection<Tag> collection = nbtPath.getOrCreate(sourceCompoundTag, (Supplier<Tag>)CompoundTag::new);
                int i = 0;
                collection.iterator();
                final Iterator iterator3;
                while (iterator3.hasNext()) {
                    final Tag tag2 = iterator3.next();
                    if (tag2 instanceof final CompoundTag compoundTag7) {
                        final CompoundTag compoundTag8 = compoundTag7.copy();
                        compoundTag7.merge(compoundTag5);
                        i += (compoundTag8.equals(compoundTag7) ? 0 : 1);
                    }
                    else {
                        throw DataCommands.ERROR_EXPECTED_OBJECT.create(tag2);
                    }
                }
                return i;
            })))));
        }
        dispatcher.register(literalArgumentBuilder);
    }
    
    private static String getAsText(final Tag tag) throws CommandSyntaxException {
        Objects.requireNonNull(tag);
    Label_0080_Outer:
        while (true) {
            while (true) {
                switch (/* invokedynamic(!) */ProcyonInvokeDynamicHelper_35.invoke(tag, false)) {
                    case 0: {
                        final StringTag stringTag = (StringTag)tag;
                        try {
                            String s;
                            final String var7 = s = stringTag.value();
                            return s;
                            final PrimitiveTag primitiveTag = (PrimitiveTag)tag;
                            s = primitiveTag.toString();
                            return s;
                            throw DataCommands.ERROR_EXPECTED_VALUE.create(tag);
                        }
                        catch (final Throwable cause) {
                            throw new MatchException(cause.toString(), cause);
                        }
                        break;
                    }
                    case 1: {
                        continue Label_0080_Outer;
                    }
                    default: {
                        continue;
                    }
                }
                break;
            }
            break;
        }
    }
    
    private static List<Tag> stringifyTagList(final List<Tag> tagList, final StringProcessor processor) throws CommandSyntaxException {
        final List<Tag> list = new ArrayList<Tag>(tagList.size());
        for (final Tag tag : tagList) {
            final String asText = getAsText(tag);
            list.add(StringTag.valueOf(processor.process(asText)));
        }
        return list;
    }
    
    private static ArgumentBuilder<CommandSourceStack, ?> decorateModification(final BiConsumer<ArgumentBuilder<CommandSourceStack, ?>, DataManipulatorDecorator> decorator) {
        final LiteralArgumentBuilder<CommandSourceStack> literalArgumentBuilder = Commands.literal("modify");
        for (final DataProvider dataProvider : DataCommands.TARGET_PROVIDERS) {
            dataProvider.wrap((ArgumentBuilder<CommandSourceStack, ?>)literalArgumentBuilder, argumentBuilder -> {
                final ArgumentBuilder<CommandSourceStack, ?> argumentBuilder2 = Commands.argument("targetPath", (ArgumentType<Object>)NbtPathArgument.nbtPath());
                DataCommands.SOURCE_PROVIDERS.iterator();
                final Iterator iterator2;
                while (iterator2.hasNext()) {
                    final DataProvider dataProvider2 = iterator2.next();
                    decorator.accept(argumentBuilder2, dataManipulator -> dataProvider1.wrap((ArgumentBuilder<CommandSourceStack, ?>)Commands.literal("from"), argumentBuilder2 -> argumentBuilder2.executes(commandContext -> manipulateData(commandContext, dataProvider, dataManipulator, getSingletonSource(commandContext, dataProvider1))).then(Commands.argument("sourcePath", (ArgumentType<Object>)NbtPathArgument.nbtPath()).executes(context -> manipulateData(context, dataProvider, dataManipulator, resolveSourcePath(context, dataProvider1))))));
                    decorator.accept(argumentBuilder2, dataManipulator -> dataProvider1.wrap((ArgumentBuilder<CommandSourceStack, ?>)Commands.literal("string"), argumentBuilder2 -> argumentBuilder2.executes(commandContext -> manipulateData(commandContext, dataProvider, dataManipulator, stringifyTagList(getSingletonSource(commandContext, dataProvider1), input -> input))).then(Commands.argument("sourcePath", (ArgumentType<Object>)NbtPathArgument.nbtPath()).executes(commandContext -> manipulateData(commandContext, dataProvider, dataManipulator, stringifyTagList(resolveSourcePath(commandContext, dataProvider1), input -> input))).then(Commands.argument("start", (ArgumentType<Object>)IntegerArgumentType.integer()).executes(commandContext -> manipulateData(commandContext, dataProvider, dataManipulator, stringifyTagList(resolveSourcePath(commandContext, dataProvider1), input -> substring(input, IntegerArgumentType.getInteger(commandContext, "start"))))).then(Commands.argument("end", (ArgumentType<Object>)IntegerArgumentType.integer()).executes(commandContext -> manipulateData(commandContext, dataProvider, dataManipulator, stringifyTagList(resolveSourcePath(commandContext, dataProvider1), input -> substring(input, IntegerArgumentType.getInteger(commandContext, "start"), IntegerArgumentType.getInteger(commandContext, "end"))))))))));
                }
                decorator.accept(argumentBuilder2, dataManipulator -> Commands.literal("value").then(Commands.argument("value", (ArgumentType<Object>)NbtTagArgument.nbtTag()).executes(commandContext -> {
                    final List<Tag> list = Collections.singletonList(NbtTagArgument.getNbtTag((CommandContext<Object>)commandContext, "value"));
                    return manipulateData(commandContext, dataProvider, dataManipulator, list);
                })));
                return argumentBuilder.then(argumentBuilder2);
            });
        }
        return (ArgumentBuilder<CommandSourceStack, ?>)literalArgumentBuilder;
    }
    
    private static String validatedSubstring(final String source, final int start, final int end) throws CommandSyntaxException {
        if (start >= 0 && end <= source.length() && start <= end) {
            return source.substring(start, end);
        }
        throw DataCommands.ERROR_INVALID_SUBSTRING.create(start, end);
    }
    
    private static String substring(final String source, final int start, final int end) throws CommandSyntaxException {
        final int len = source.length();
        final int offset = getOffset(start, len);
        final int offset2 = getOffset(end, len);
        return validatedSubstring(source, offset, offset2);
    }
    
    private static String substring(final String source, final int start) throws CommandSyntaxException {
        final int len = source.length();
        return validatedSubstring(source, getOffset(start, len), len);
    }
    
    private static int getOffset(final int index, final int length) {
        return (index >= 0) ? index : (length + index);
    }
    
    private static List<Tag> getSingletonSource(final CommandContext<CommandSourceStack> context, final DataProvider dataProvider) throws CommandSyntaxException {
        final DataAccessor dataAccessor = dataProvider.access(context);
        return (List<Tag>)Collections.singletonList(dataAccessor.getData());
    }
    
    private static List<Tag> resolveSourcePath(final CommandContext<CommandSourceStack> context, final DataProvider dataProvider) throws CommandSyntaxException {
        final DataAccessor dataAccessor = dataProvider.access(context);
        final NbtPathArgument.NbtPath path = NbtPathArgument.getPath(context, "sourcePath");
        return path.get(dataAccessor.getData());
    }
    
    private static int manipulateData(final CommandContext<CommandSourceStack> context, final DataProvider dataProvider, final DataManipulator dataManipulator, final List<Tag> tags) throws CommandSyntaxException {
        final DataAccessor dataAccessor = dataProvider.access(context);
        final NbtPathArgument.NbtPath path = NbtPathArgument.getPath(context, "targetPath");
        final CompoundTag data = dataAccessor.getData();
        final int i = dataManipulator.modify(context, data, path, tags);
        if (i == 0) {
            throw DataCommands.ERROR_MERGE_UNCHANGED.create();
        }
        dataAccessor.setData(data);
        context.getSource().sendSuccess(() -> dataAccessor.getModifiedSuccess(), true);
        return i;
    }
    
    private static int removeData(final CommandSourceStack source, final DataAccessor accessor, final NbtPathArgument.NbtPath path) throws CommandSyntaxException {
        final CompoundTag data = accessor.getData();
        final int i = path.remove(data);
        if (i == 0) {
            throw DataCommands.ERROR_MERGE_UNCHANGED.create();
        }
        accessor.setData(data);
        source.sendSuccess(() -> accessor.getModifiedSuccess(), true);
        return i;
    }
    
    public static Tag getSingleTag(final NbtPathArgument.NbtPath path, final DataAccessor accessor) throws CommandSyntaxException {
        final Collection<Tag> collection = path.get(accessor.getData());
        final Iterator<Tag> iterator = collection.iterator();
        final Tag tag = iterator.next();
        if (iterator.hasNext()) {
            throw DataCommands.ERROR_MULTIPLE_TAGS.create();
        }
        return tag;
    }
    
    private static int getData(final CommandSourceStack source, final DataAccessor accessor, final NbtPathArgument.NbtPath path) throws CommandSyntaxException {
        final Tag singleTag2;
        final Tag singleTag = singleTag2 = getSingleTag(path, accessor);
        Objects.requireNonNull(singleTag2);
        final StringTag stringTag = (StringTag)singleTag2;
        Label_0166: {
            while (true) {
                switch (/* invokedynamic(!) */ProcyonInvokeDynamicHelper_36.invoke(stringTag, false)) {
                    case 0: {
                        final NumericTag numericTag = (NumericTag)stringTag;
                        final int n = Mth.floor(numericTag.doubleValue());
                        break Label_0166;
                    }
                    case 1: {
                        final CollectionTag collectionTag = (CollectionTag)stringTag;
                        final int n = collectionTag.size();
                        break Label_0166;
                    }
                    case 2: {
                        final CompoundTag compoundTag = (CompoundTag)stringTag;
                        final int n = compoundTag.size();
                        break Label_0166;
                    }
                    case 3: {
                        final StringTag stringTag2 = stringTag;
                        try {
                            final String var14 = stringTag2.value();
                            final int n = var14.length();
                            final int i = n;
                            source.sendSuccess(() -> accessor.getPrintSuccess(singleTag), false);
                            return i;
                            final EndTag endTag = (EndTag)stringTag;
                            throw DataCommands.ERROR_GET_NON_EXISTENT.create(path.toString());
                        }
                        catch (final Throwable cause) {
                            throw new MatchException(cause.toString(), cause);
                        }
                        break;
                    }
                    case 4: {
                        continue;
                    }
                }
                break;
            }
        }
    }
    
    private static int getNumeric(final CommandSourceStack source, final DataAccessor accessor, final NbtPathArgument.NbtPath path, final double scale) throws CommandSyntaxException {
        final Tag singleTag = getSingleTag(path, accessor);
        if (!(singleTag instanceof NumericTag)) {
            throw DataCommands.ERROR_GET_NOT_NUMBER.create(path.toString());
        }
        final int floor = Mth.floor(((NumericTag)singleTag).doubleValue() * scale);
        source.sendSuccess(() -> accessor.getPrintSuccess(path, scale, floor), false);
        return floor;
    }
    
    private static int getData(final CommandSourceStack source, final DataAccessor accessor) throws CommandSyntaxException {
        final CompoundTag data = accessor.getData();
        source.sendSuccess(() -> accessor.getPrintSuccess(data), false);
        return 1;
    }
    
    private static int mergeData(final CommandSourceStack source, final DataAccessor accessor, final CompoundTag tag) throws CommandSyntaxException {
        final CompoundTag data = accessor.getData();
        if (NbtPathArgument.NbtPath.isTooDeep(tag, 0)) {
            throw NbtPathArgument.ERROR_DATA_TOO_DEEP.create();
        }
        final CompoundTag compoundTag = data.copy().merge(tag);
        if (data.equals(compoundTag)) {
            throw DataCommands.ERROR_MERGE_UNCHANGED.create();
        }
        accessor.setData(compoundTag);
        source.sendSuccess(() -> accessor.getModifiedSuccess(), true);
        return 1;
    }
    
    static {
        ERROR_MERGE_UNCHANGED = new SimpleCommandExceptionType(Component.translatable("commands.data.merge.failed"));
        ERROR_GET_NOT_NUMBER = new DynamicCommandExceptionType(nbtPath -> Component.translatableEscape("commands.data.get.invalid", nbtPath));
        ERROR_GET_NON_EXISTENT = new DynamicCommandExceptionType(nbtPath -> Component.translatableEscape("commands.data.get.unknown", nbtPath));
        ERROR_MULTIPLE_TAGS = new SimpleCommandExceptionType(Component.translatable("commands.data.get.multiple"));
        ERROR_EXPECTED_OBJECT = new DynamicCommandExceptionType(unexpectedNbt -> Component.translatableEscape("commands.data.modify.expected_object", unexpectedNbt));
        ERROR_EXPECTED_VALUE = new DynamicCommandExceptionType(unexpectedNbt -> Component.translatableEscape("commands.data.modify.expected_value", unexpectedNbt));
        ERROR_INVALID_SUBSTRING = new Dynamic2CommandExceptionType((startIndex, endIndex) -> Component.translatableEscape("commands.data.modify.invalid_substring", startIndex, endIndex));
        ALL_PROVIDERS = ImmutableList.of(EntityDataAccessor.PROVIDER, BlockDataAccessor.PROVIDER, StorageDataAccessor.PROVIDER);
        TARGET_PROVIDERS = DataCommands.ALL_PROVIDERS.stream().map(dataProviderFactory -> dataProviderFactory.apply("target")).collect((Collector<? super Object, ?, List<DataProvider>>)ImmutableList.toImmutableList());
        SOURCE_PROVIDERS = DataCommands.ALL_PROVIDERS.stream().map(dataProviderFactory -> dataProviderFactory.apply("source")).collect((Collector<? super Object, ?, List<DataProvider>>)ImmutableList.toImmutableList());
    }
    
    public interface DataProvider
    {
        DataAccessor access(final CommandContext<CommandSourceStack> p0) throws CommandSyntaxException;
        
        ArgumentBuilder<CommandSourceStack, ?> wrap(final ArgumentBuilder<CommandSourceStack, ?> p0, final Function<ArgumentBuilder<CommandSourceStack, ?>, ArgumentBuilder<CommandSourceStack, ?>> p1);
    }
    
    @FunctionalInterface
    interface StringProcessor
    {
        String process(final String p0) throws CommandSyntaxException;
    }
    
    @FunctionalInterface
    interface DataManipulator
    {
        int modify(final CommandContext<CommandSourceStack> p0, final CompoundTag p1, final NbtPathArgument.NbtPath p2, final List<Tag> p3) throws CommandSyntaxException;
    }
    
    @FunctionalInterface
    interface DataManipulatorDecorator
    {
        ArgumentBuilder<CommandSourceStack, ?> create(final DataManipulator p0);
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_35
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_35.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_35.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_35.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_35.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_35.LOOKUP;
                try {
                    handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), StringTag.class, PrimitiveTag.class)).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_35.fence = 1;
                ProcyonInvokeDynamicHelper_35.handle = handle;
                ProcyonInvokeDynamicHelper_35.fence = 0;
            }
            return handle;
        }
        
        private static int invoke(Object p0, int p1) {
            try {
                return ProcyonInvokeDynamicHelper_35.handle().invokeExact(p0, p1);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_36
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_36.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_36.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_36.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_36.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_36.LOOKUP;
                try {
                    handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), NumericTag.class, CollectionTag.class, CompoundTag.class, StringTag.class, EndTag.class)).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_36.fence = 1;
                ProcyonInvokeDynamicHelper_36.handle = handle;
                ProcyonInvokeDynamicHelper_36.fence = 0;
            }
            return handle;
        }
        
        private static int invoke(Object p0, int p1) {
            try {
                return ProcyonInvokeDynamicHelper_36.handle().invokeExact(p0, p1);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
}
