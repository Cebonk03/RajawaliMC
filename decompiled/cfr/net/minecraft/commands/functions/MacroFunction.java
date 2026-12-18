/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.commands.functions;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.ints.IntLists;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import java.lang.runtime.SwitchBootstraps;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import net.minecraft.commands.ExecutionCommandSource;
import net.minecraft.commands.FunctionInstantiationException;
import net.minecraft.commands.execution.UnboundEntryAction;
import net.minecraft.commands.functions.CommandFunction;
import net.minecraft.commands.functions.InstantiatedFunction;
import net.minecraft.commands.functions.PlainTextFunction;
import net.minecraft.commands.functions.StringTemplate;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import org.jspecify.annotations.Nullable;

public class MacroFunction<T extends ExecutionCommandSource<T>>
implements CommandFunction<T> {
    private static final DecimalFormat DECIMAL_FORMAT = Util.make(new DecimalFormat("#", DecimalFormatSymbols.getInstance(Locale.ROOT)), format -> format.setMaximumFractionDigits(15));
    private static final int MAX_CACHE_ENTRIES = 8;
    private final List<String> parameters;
    private final Object2ObjectLinkedOpenHashMap<List<String>, InstantiatedFunction<T>> cache = new Object2ObjectLinkedOpenHashMap(8, 0.25f);
    private final Identifier id;
    private final List<Entry<T>> entries;
    private static transient /* synthetic */ String fiFlNLfcvL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public MacroFunction(Identifier id, List<Entry<T>> entries, List<String> parameters) {
        this.id = id;
        this.entries = entries;
        this.parameters = parameters;
    }

    @Override
    public Identifier id() {
        return this.id;
    }

    @Override
    public InstantiatedFunction<T> instantiate(@Nullable CompoundTag arguments, CommandDispatcher<T> dispatcher) throws FunctionInstantiationException {
        if (arguments == null) {
            throw new FunctionInstantiationException(Component.translatable("commands.function.error.missing_arguments", Component.translationArg(this.id())));
        }
        ArrayList<String> list = new ArrayList<String>(this.parameters.size());
        for (String string : this.parameters) {
            Tag tag = arguments.get(string);
            if (tag == null) {
                throw new FunctionInstantiationException(Component.translatable("commands.function.error.missing_argument", Component.translationArg(this.id()), string));
            }
            list.add(MacroFunction.stringify(tag));
        }
        InstantiatedFunction<T> instantiatedFunction = this.cache.getAndMoveToLast(list);
        if (instantiatedFunction != null) {
            return instantiatedFunction;
        }
        if (this.cache.size() >= 8) {
            this.cache.removeFirst();
        }
        InstantiatedFunction<T> instantiatedFunction1 = this.substituteAndParse(this.parameters, list, dispatcher);
        this.cache.put(list, instantiatedFunction1);
        return instantiatedFunction1;
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private static String stringify(Tag tag) {
        String string;
        Tag tag2 = tag;
        Objects.requireNonNull(tag2);
        Tag tag3 = tag2;
        int n = 0;
        switch (SwitchBootstraps.typeSwitch("typeSwitch", new Object[]{FloatTag.class, DoubleTag.class, ByteTag.class, ShortTag.class, LongTag.class, StringTag.class}, (Object)tag3, n)) {
            case 0: {
                float var24;
                FloatTag floatTag = (FloatTag)tag3;
                try {
                    float f;
                    var24 = f = floatTag.value();
                }
                catch (Throwable throwable) {
                    throw new MatchException(throwable.toString(), throwable);
                }
                string = DECIMAL_FORMAT.format(var24);
                return string;
            }
            case 1: {
                double var25;
                DoubleTag doubleTag = (DoubleTag)tag3;
                {
                    double d;
                    var25 = d = doubleTag.value();
                }
                string = DECIMAL_FORMAT.format(var25);
                return string;
            }
            case 2: {
                byte var26;
                ByteTag byteTag = (ByteTag)tag3;
                {
                    byte by;
                    var26 = by = byteTag.value();
                }
                string = String.valueOf(var26);
                return string;
            }
            case 3: {
                short var27;
                ShortTag shortTag = (ShortTag)tag3;
                {
                    short s;
                    var27 = s = shortTag.value();
                }
                string = String.valueOf(var27);
                return string;
            }
            case 4: {
                long var28;
                LongTag longTag = (LongTag)tag3;
                {
                    long l;
                    var28 = l = longTag.value();
                }
                string = String.valueOf(var28);
                return string;
            }
            case 5: {
                StringTag stringTag = (StringTag)tag3;
                {
                    String string2;
                    String var17;
                    string = var17 = (string2 = stringTag.value());
                    return string;
                }
            }
        }
        string = tag.toString();
        return string;
    }

    private static void lookupValues(List<String> arguments, IntList parameters, List<String> output) {
        output.clear();
        parameters.forEach(i -> output.add((String)arguments.get(i)));
    }

    private InstantiatedFunction<T> substituteAndParse(List<String> argumentNames, List<String> argumentValues, CommandDispatcher<T> dispatcher) throws FunctionInstantiationException {
        ArrayList list = new ArrayList(this.entries.size());
        ArrayList<String> list1 = new ArrayList<String>(argumentValues.size());
        for (Entry<T> entry : this.entries) {
            MacroFunction.lookupValues(argumentValues, entry.parameters(), list1);
            list.add(entry.instantiate(list1, dispatcher, this.id));
        }
        return new PlainTextFunction(this.id().withPath(string -> string + "/" + argumentNames.hashCode()), list);
    }

    static interface Entry<T> {
        public IntList parameters();

        public UnboundEntryAction<T> instantiate(List<String> var1, CommandDispatcher<T> var2, Identifier var3) throws FunctionInstantiationException;
    }

    static class PlainTextEntry<T>
    implements Entry<T> {
        private final UnboundEntryAction<T> compiledAction;
        private static transient /* synthetic */ String cOfMvMOYJJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public PlainTextEntry(UnboundEntryAction<T> compiledAction) {
            this.compiledAction = compiledAction;
        }

        @Override
        public IntList parameters() {
            return IntLists.emptyList();
        }

        @Override
        public UnboundEntryAction<T> instantiate(List<String> arguments, CommandDispatcher<T> dispatcher, Identifier function) {
            return this.compiledAction;
        }
    }

    static class MacroEntry<T extends ExecutionCommandSource<T>>
    implements Entry<T> {
        private final StringTemplate template;
        private final IntList parameters;
        private final T compilationContext;
        private static transient /* synthetic */ String pAhcBuoifc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public MacroEntry(StringTemplate template, IntList parameters, T compilationContext) {
            this.template = template;
            this.parameters = parameters;
            this.compilationContext = compilationContext;
        }

        @Override
        public IntList parameters() {
            return this.parameters;
        }

        @Override
        public UnboundEntryAction<T> instantiate(List<String> arguments, CommandDispatcher<T> dispatcher, Identifier function) throws FunctionInstantiationException {
            String string = this.template.substitute(arguments);
            try {
                return CommandFunction.parseCommand(dispatcher, this.compilationContext, new StringReader(string));
            }
            catch (CommandSyntaxException var6) {
                throw new FunctionInstantiationException(Component.translatable("commands.function.error.parse", Component.translationArg(function), string, var6.getMessage()));
            }
        }
    }
}

