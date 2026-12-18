// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat.contents;

import java.lang.invoke.CallSite;
import java.lang.reflect.UndeclaredThrowableException;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.StringConcatFactory;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;
import net.minecraft.commands.CommandSourceStack;
import java.util.Iterator;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.Component;
import java.util.regex.Matcher;
import java.util.function.Consumer;
import java.util.Objects;
import com.google.common.collect.ImmutableList;
import java.util.Arrays;
import java.util.Optional;
import com.mojang.serialization.DataResult;
import java.util.regex.Pattern;
import java.util.List;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.FormattedText;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.Codec;
import net.minecraft.network.chat.ComponentContents;

public class TranslatableContents implements ComponentContents
{
    public static final Object[] NO_ARGS;
    private static final Codec<Object> PRIMITIVE_ARG_CODEC;
    private static final Codec<Object> ARG_CODEC;
    public static final MapCodec<TranslatableContents> MAP_CODEC;
    private static final FormattedText TEXT_PERCENT;
    private static final FormattedText TEXT_NULL;
    private final String key;
    private final String fallback;
    private final Object[] args;
    private Language decomposedWith;
    private List<FormattedText> decomposedParts;
    private static final Pattern FORMAT_PATTERN;
    
    public static DataResult<Object> filterAllowedArguments(final Object input) {
        return isAllowedPrimitiveArgument(input) ? DataResult.success(input) : DataResult.error(() -> "This value needs to be parsed as component");
    }
    
    public static boolean isAllowedPrimitiveArgument(final Object input) {
        return input instanceof Number || input instanceof Boolean || input instanceof String;
    }
    
    private static Optional<List<Object>> adjustArgs(final Object[] args) {
        return (args.length == 0) ? Optional.empty() : Optional.of(Arrays.asList(args));
    }
    
    private static Object[] adjustArgs(final Optional<List<Object>> args) {
        return args.map(arg -> arg.isEmpty() ? TranslatableContents.NO_ARGS : arg.toArray()).orElse(TranslatableContents.NO_ARGS);
    }
    
    private static TranslatableContents create(final String key, final Optional<String> fallback, final Optional<List<Object>> args) {
        return new TranslatableContents(key, fallback.orElse(null), adjustArgs(args));
    }
    
    public TranslatableContents(final String key, final String fallback, final Object[] args) {
        this.decomposedParts = (List<FormattedText>)ImmutableList.of();
        this.key = key;
        this.fallback = fallback;
        this.args = args;
    }
    
    @Override
    public MapCodec<TranslatableContents> codec() {
        return TranslatableContents.MAP_CODEC;
    }
    
    private void decompose() {
        final Language instance = Language.getInstance();
        if (instance != this.decomposedWith) {
            this.decomposedWith = instance;
            final String string = (this.fallback != null) ? instance.getOrDefault(this.key, this.fallback) : instance.getOrDefault(this.key);
            try {
                final ImmutableList.Builder<FormattedText> builder = ImmutableList.builder();
                final String formatTemplate = string;
                final ImmutableList.Builder<FormattedText> obj = builder;
                Objects.requireNonNull(obj);
                this.decomposeTemplate(formatTemplate, (Consumer<FormattedText>)obj::add);
                this.decomposedParts = builder.build();
            }
            catch (final TranslatableFormatException var4) {
                this.decomposedParts = ImmutableList.of(FormattedText.of(string));
            }
        }
    }
    
    private void decomposeTemplate(final String formatTemplate, final Consumer<FormattedText> consumer) {
        final Matcher matcher = TranslatableContents.FORMAT_PATTERN.matcher(formatTemplate);
        try {
            int i = 0;
            int i2;
            int i4;
            for (i2 = 0; matcher.find(i2); i2 = i4) {
                final int i3 = matcher.start();
                i4 = matcher.end();
                if (i3 > i2) {
                    final String sub = formatTemplate.substring(i2, i3);
                    if (sub.indexOf(37) != -1) {
                        throw new IllegalArgumentException();
                    }
                    consumer.accept(FormattedText.of(sub));
                }
                final String sub = matcher.group(2);
                final String sub2 = formatTemplate.substring(i3, i4);
                if ("%".equals(sub) && "%%".equals(sub2)) {
                    consumer.accept(TranslatableContents.TEXT_PERCENT);
                }
                else {
                    if (!"s".equals(sub)) {
                        throw new TranslatableFormatException(this, "Unsupported format: '" + sub2);
                    }
                    final String string = matcher.group(1);
                    final int i5 = (string != null) ? (Integer.parseInt(string) - 1) : i++;
                    consumer.accept(this.getArgument(i5));
                }
            }
            if (i2 < formatTemplate.length()) {
                final String sub3 = formatTemplate.substring(i2);
                if (sub3.indexOf(37) != -1) {
                    throw new IllegalArgumentException();
                }
                consumer.accept(FormattedText.of(sub3));
            }
        }
        catch (final IllegalArgumentException var12) {
            throw new TranslatableFormatException(this, var12);
        }
    }
    
    private FormattedText getArgument(final int index) {
        if (index < 0 || index >= this.args.length) {
            throw new TranslatableFormatException(this, index);
        }
        final Object object = this.args[index];
        if (object instanceof final Component component) {
            return component;
        }
        return (object == null) ? TranslatableContents.TEXT_NULL : FormattedText.of(object.toString());
    }
    
    @Override
    public <T> Optional<T> visit(final FormattedText.StyledContentConsumer<T> styledContentConsumer, final Style style) {
        this.decompose();
        for (final FormattedText formattedText : this.decomposedParts) {
            final Optional<T> optional = formattedText.visit(styledContentConsumer, style);
            if (optional.isPresent()) {
                return optional;
            }
        }
        return Optional.empty();
    }
    
    @Override
    public <T> Optional<T> visit(final FormattedText.ContentConsumer<T> contentConsumer) {
        try {
            return this.visit(new TranslatableContentConsumer<T>(contentConsumer));
        }
        catch (final IllegalArgumentException ignored) {
            return contentConsumer.accept("...");
        }
    }
    
    private <T> Optional<T> visit(final TranslatableContentConsumer<T> contentConsumer) {
        this.decompose();
        for (final FormattedText formattedText : this.decomposedParts) {
            final Optional<T> optional = formattedText.visit(contentConsumer);
            if (optional.isPresent()) {
                return optional;
            }
        }
        return Optional.empty();
    }
    
    @Override
    public MutableComponent resolve(final CommandSourceStack source, final Entity entity, final int recursionDepth) throws CommandSyntaxException {
        final Object[] objects = new Object[this.args.length];
        for (int i = 0; i < objects.length; ++i) {
            final Object object = this.args[i];
            if (object instanceof final Component component) {
                objects[i] = ComponentUtils.updateForEntity(source, component, entity, recursionDepth);
            }
            else {
                objects[i] = object;
            }
        }
        return MutableComponent.create(new TranslatableContents(this.key, this.fallback, objects));
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this != other) {
            if (other instanceof final TranslatableContents translatableContents) {
                if (Objects.equals(this.key, translatableContents.key) && Objects.equals(this.fallback, translatableContents.fallback) && Arrays.equals(this.args, translatableContents.args)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    public int hashCode() {
        int hashCode = Objects.hashCode(this.key);
        hashCode = 31 * hashCode + Objects.hashCode(this.fallback);
        return 31 * hashCode + Arrays.hashCode(this.args);
    }
    
    @Override
    public String toString() {
        return "translation{key='" + this.key + "'" + ((this.fallback != null) ? /* invokedynamic(!) */ProcyonInvokeDynamicHelper_25.invoke(this.fallback) : "") + ", args=" + Arrays.toString(this.args);
    }
    
    public String getKey() {
        return this.key;
    }
    
    public String getFallback() {
        return this.fallback;
    }
    
    public Object[] getArgs() {
        return this.args;
    }
    
    static {
        NO_ARGS = new Object[0];
        PRIMITIVE_ARG_CODEC = ExtraCodecs.JAVA.validate(TranslatableContents::filterAllowedArguments);
        ARG_CODEC = Codec.either(TranslatableContents.PRIMITIVE_ARG_CODEC, ComponentSerialization.CODEC).xmap(arg -> arg.map(arg1 -> arg1, text -> Objects.requireNonNullElse(text.tryCollapseToString(), text)), arg -> {
            App<Either.Mu<R>, L> app;
            if (arg instanceof final Component component) {
                app = (App<Either.Mu<R>, L>)Either.right(component);
            }
            else {
                app = (App<Either.Mu<R>, L>)Either.left(arg);
            }
            return app;
        });
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.STRING.fieldOf("translate").forGetter(contents -> contents.key), Codec.STRING.lenientOptionalFieldOf("fallback").forGetter(contents -> Optional.ofNullable(contents.fallback)), TranslatableContents.ARG_CODEC.listOf().optionalFieldOf("with").forGetter(contents -> adjustArgs(contents.args))).apply(instance, TranslatableContents::create));
        TEXT_PERCENT = FormattedText.of("%");
        TEXT_NULL = FormattedText.of("null");
        FORMAT_PATTERN = Pattern.compile("%(?:(\\d+)\\$)?([A-Za-z%]|$)");
    }
    
    private static final class TranslatableContentConsumer<T> implements FormattedText.ContentConsumer<T>
    {
        private static final IllegalArgumentException NESTED_TOO_LONG;
        private final FormattedText.ContentConsumer<T> visitor;
        private int visited;
        
        private TranslatableContentConsumer(final FormattedText.ContentConsumer<T> visitor) {
            this.visitor = visitor;
        }
        
        @Override
        public Optional<T> accept(final String asString) {
            if (this.visited++ > 32) {
                throw TranslatableContentConsumer.NESTED_TOO_LONG;
            }
            return this.visitor.accept(asString);
        }
        
        static {
            NESTED_TOO_LONG = new IllegalArgumentException("Too long");
        }
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_25
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_25.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_25.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_25.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_25.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_25.LOOKUP;
                try {
                    handle = ((CallSite)StringConcatFactory.makeConcatWithConstants(lookup, "makeConcatWithConstants", MethodType.methodType(String.class, String.class), ", fallback='\u0001'")).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_25.fence = 1;
                ProcyonInvokeDynamicHelper_25.handle = handle;
                ProcyonInvokeDynamicHelper_25.fence = 0;
            }
            return handle;
        }
        
        private static String invoke(String p0) {
            try {
                return ProcyonInvokeDynamicHelper_25.handle().invokeExact(p0);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
}
