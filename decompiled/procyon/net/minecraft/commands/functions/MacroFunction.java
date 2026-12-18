// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.functions;

import java.lang.invoke.CallSite;
import java.lang.reflect.UndeclaredThrowableException;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.SwitchBootstraps;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles;
import it.unimi.dsi.fastutil.ints.IntLists;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.StringReader;
import net.minecraft.util.Util;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import net.minecraft.commands.execution.UnboundEntryAction;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.FloatTag;
import java.util.Objects;
import net.minecraft.nbt.Tag;
import java.util.Iterator;
import java.util.ArrayList;
import net.minecraft.commands.FunctionInstantiationException;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import java.util.List;
import java.text.DecimalFormat;
import net.minecraft.commands.ExecutionCommandSource;

public class MacroFunction<T extends ExecutionCommandSource<T>> implements CommandFunction<T>
{
    private static final DecimalFormat DECIMAL_FORMAT;
    private static final int MAX_CACHE_ENTRIES = 8;
    private final List<String> parameters;
    private final Object2ObjectLinkedOpenHashMap<List<String>, InstantiatedFunction<T>> cache;
    private final Identifier id;
    private final List<Entry<T>> entries;
    
    public MacroFunction(final Identifier id, final List<Entry<T>> entries, final List<String> parameters) {
        this.cache = new Object2ObjectLinkedOpenHashMap<List<String>, InstantiatedFunction<T>>(8, 0.25f);
        this.id = id;
        this.entries = entries;
        this.parameters = parameters;
    }
    
    @Override
    public Identifier id() {
        return this.id;
    }
    
    @Override
    public InstantiatedFunction<T> instantiate(final CompoundTag arguments, final CommandDispatcher<T> dispatcher) throws FunctionInstantiationException {
        if (arguments == null) {
            throw new FunctionInstantiationException(Component.translatable("commands.function.error.missing_arguments", Component.translationArg(this.id())));
        }
        final List<String> list = new ArrayList<String>(this.parameters.size());
        for (final String string : this.parameters) {
            final Tag tag = arguments.get(string);
            if (tag == null) {
                throw new FunctionInstantiationException(Component.translatable("commands.function.error.missing_argument", Component.translationArg(this.id()), string));
            }
            list.add(stringify(tag));
        }
        final InstantiatedFunction<T> instantiatedFunction = this.cache.getAndMoveToLast(list);
        if (instantiatedFunction != null) {
            return instantiatedFunction;
        }
        if (this.cache.size() >= 8) {
            this.cache.removeFirst();
        }
        final InstantiatedFunction<T> instantiatedFunction2 = this.substituteAndParse(this.parameters, list, dispatcher);
        this.cache.put(list, instantiatedFunction2);
        return instantiatedFunction2;
    }
    
    private static String stringify(final Tag tag) {
        Objects.requireNonNull(tag);
    Label_0111_Outer:
        while (true) {
        Label_0161_Outer:
            while (true) {
            Label_0083_Outer:
                while (true) {
                Label_0186_Outer:
                    while (true) {
                    Label_0208_Outer:
                        while (true) {
                            while (true) {
                                switch (/* invokedynamic(!) */ProcyonInvokeDynamicHelper_23.invoke(tag, false)) {
                                    case 0: {
                                        final FloatTag floatTag = (FloatTag)tag;
                                        try {
                                            final float var24 = floatTag.value();
                                            return MacroFunction.DECIMAL_FORMAT.format(var24);
                                            final short var25 = ((ShortTag)tag).value();
                                            s = String.valueOf(var25);
                                            return s;
                                            final byte var26 = ((ByteTag)tag).value();
                                            s = String.valueOf(var26);
                                            return s;
                                            final long var27 = ((LongTag)tag).value();
                                            s = String.valueOf(var27);
                                            return s;
                                            final double var28 = ((DoubleTag)tag).value();
                                            s = MacroFunction.DECIMAL_FORMAT.format(var28);
                                            return s;
                                            final String var29 = s = ((StringTag)tag).value();
                                            return s;
                                            s = tag.toString();
                                            return s;
                                        }
                                        catch (final Throwable cause) {
                                            throw new MatchException(cause.toString(), cause);
                                        }
                                        break;
                                    }
                                    case 1: {
                                        continue Label_0186_Outer;
                                    }
                                    case 2: {
                                        continue Label_0161_Outer;
                                    }
                                    case 3: {
                                        continue Label_0111_Outer;
                                    }
                                    case 4: {
                                        continue Label_0083_Outer;
                                    }
                                    case 5: {
                                        continue Label_0208_Outer;
                                    }
                                    default: {
                                        continue;
                                    }
                                }
                                break;
                            }
                            break;
                        }
                        break;
                    }
                    break;
                }
                break;
            }
            break;
        }
    }
    
    private static void lookupValues(final List<String> arguments, final IntList parameters, final List<String> output) {
        output.clear();
        parameters.forEach(i -> output.add(arguments.get(i)));
    }
    
    private InstantiatedFunction<T> substituteAndParse(final List<String> argumentNames, final List<String> argumentValues, final CommandDispatcher<T> dispatcher) throws FunctionInstantiationException {
        final List<UnboundEntryAction<T>> list = new ArrayList<UnboundEntryAction<T>>(this.entries.size());
        final List<String> list2 = new ArrayList<String>(argumentValues.size());
        for (final Entry<T> entry : this.entries) {
            lookupValues(argumentValues, entry.parameters(), list2);
            list.add(entry.instantiate(list2, dispatcher, this.id));
        }
        return new PlainTextFunction<T>(this.id().withPath(string -> string + "/" + argumentNames.hashCode()), list);
    }
    
    static {
        DECIMAL_FORMAT = Util.make(new DecimalFormat("#", DecimalFormatSymbols.getInstance(Locale.ROOT)), format -> format.setMaximumFractionDigits(15));
    }
    
    static class MacroEntry<T extends ExecutionCommandSource<T>> implements Entry<T>
    {
        private final StringTemplate template;
        private final IntList parameters;
        private final T compilationContext;
        
        public MacroEntry(final StringTemplate template, final IntList parameters, final T compilationContext) {
            this.template = template;
            this.parameters = parameters;
            this.compilationContext = compilationContext;
        }
        
        @Override
        public IntList parameters() {
            return this.parameters;
        }
        
        @Override
        public UnboundEntryAction<T> instantiate(final List<String> arguments, final CommandDispatcher<T> dispatcher, final Identifier function) throws FunctionInstantiationException {
            final String string = this.template.substitute(arguments);
            try {
                return CommandFunction.parseCommand(dispatcher, this.compilationContext, new StringReader(string));
            }
            catch (final CommandSyntaxException var6) {
                throw new FunctionInstantiationException(Component.translatable("commands.function.error.parse", Component.translationArg(function), string, var6.getMessage()));
            }
        }
    }
    
    static class PlainTextEntry<T> implements Entry<T>
    {
        private final UnboundEntryAction<T> compiledAction;
        
        public PlainTextEntry(final UnboundEntryAction<T> compiledAction) {
            this.compiledAction = compiledAction;
        }
        
        @Override
        public IntList parameters() {
            return IntLists.emptyList();
        }
        
        @Override
        public UnboundEntryAction<T> instantiate(final List<String> arguments, final CommandDispatcher<T> dispatcher, final Identifier function) {
            return this.compiledAction;
        }
    }
    
    interface Entry<T>
    {
        IntList parameters();
        
        UnboundEntryAction<T> instantiate(final List<String> p0, final CommandDispatcher<T> p1, final Identifier p2) throws FunctionInstantiationException;
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_23
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_23.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_23.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_23.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_23.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_23.LOOKUP;
                try {
                    handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), FloatTag.class, DoubleTag.class, ByteTag.class, ShortTag.class, LongTag.class, StringTag.class)).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_23.fence = 1;
                ProcyonInvokeDynamicHelper_23.handle = handle;
                ProcyonInvokeDynamicHelper_23.fence = 0;
            }
            return handle;
        }
        
        private static int invoke(Object p0, int p1) {
            try {
                return ProcyonInvokeDynamicHelper_23.handle().invokeExact(p0, p1);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
}
