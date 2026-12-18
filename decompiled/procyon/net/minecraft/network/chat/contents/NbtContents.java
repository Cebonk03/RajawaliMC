// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat.contents;

import com.mojang.logging.LogUtils;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.network.chat.contents.data.DataSources;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.RegistryOps;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.network.chat.ComponentSerialization;
import com.mojang.datafixers.DataFixUtils;
import net.minecraft.network.chat.ComponentUtils;
import com.mojang.serialization.DynamicOps;
import net.minecraft.nbt.NbtOps;
import java.util.stream.Stream;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.StringReader;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.network.chat.contents.data.DataSource;
import net.minecraft.network.chat.Component;
import java.util.Optional;
import com.mojang.serialization.MapCodec;
import org.slf4j.Logger;
import net.minecraft.network.chat.ComponentContents;

public class NbtContents implements ComponentContents
{
    private static final Logger LOGGER;
    public static final MapCodec<NbtContents> MAP_CODEC;
    private final boolean interpreting;
    private final Optional<Component> separator;
    private final String nbtPathPattern;
    private final DataSource dataSource;
    protected final NbtPathArgument.NbtPath compiledNbtPath;
    
    public NbtContents(final String nbtPathPattern, final boolean interpreting, final Optional<Component> separator, final DataSource dataSource) {
        this(nbtPathPattern, compileNbtPath(nbtPathPattern), interpreting, separator, dataSource);
    }
    
    private NbtContents(final String nbtPathPattern, final NbtPathArgument.NbtPath compiledNbtPath, final boolean interpreting, final Optional<Component> separator, final DataSource dataSource) {
        this.nbtPathPattern = nbtPathPattern;
        this.compiledNbtPath = compiledNbtPath;
        this.interpreting = interpreting;
        this.separator = separator;
        this.dataSource = dataSource;
    }
    
    private static NbtPathArgument.NbtPath compileNbtPath(final String nbtPathPattern) {
        try {
            return new NbtPathArgument().parse(new StringReader(nbtPathPattern));
        }
        catch (final CommandSyntaxException var2) {
            return null;
        }
    }
    
    public String getNbtPath() {
        return this.nbtPathPattern;
    }
    
    public boolean isInterpreting() {
        return this.interpreting;
    }
    
    public Optional<Component> getSeparator() {
        return this.separator;
    }
    
    public DataSource getDataSource() {
        return this.dataSource;
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this != other) {
            if (other instanceof final NbtContents nbtContents) {
                if (this.dataSource.equals(nbtContents.dataSource) && this.separator.equals(nbtContents.separator) && this.interpreting == nbtContents.interpreting && this.nbtPathPattern.equals(nbtContents.nbtPathPattern)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    public int hashCode() {
        int i = this.interpreting ? 1 : 0;
        i = 31 * i + this.separator.hashCode();
        i = 31 * i + this.nbtPathPattern.hashCode();
        return 31 * i + this.dataSource.hashCode();
    }
    
    @Override
    public String toString() {
        return "nbt{" + String.valueOf(this.dataSource) + ", interpreting=" + this.interpreting + ", separator=" + String.valueOf(this.separator);
    }
    
    @Override
    public MutableComponent resolve(final CommandSourceStack source, final Entity entity, final int recursionDepth) throws CommandSyntaxException {
        if (source == null || this.compiledNbtPath == null) {
            return Component.empty();
        }
        final Stream<Tag> stream = this.dataSource.getData(source).flatMap(tag -> {
            try {
                return this.compiledNbtPath.get(tag).stream();
            }
            catch (final CommandSyntaxException var3x) {
                return Stream.empty();
            }
        });
        if (this.interpreting) {
            final RegistryOps<Tag> registryOps = source.registryAccess().createSerializationContext((DynamicOps<Tag>)NbtOps.INSTANCE);
            final Component component = DataFixUtils.orElse(ComponentUtils.updateSeparatorForEntity(source, this.separator, entity, recursionDepth), ComponentUtils.DEFAULT_NO_STYLE_SEPARATOR);
            return stream.flatMap(tag -> {
                try {
                    final Component component2 = ComponentSerialization.CODEC.parse(registryOps, tag).getOrThrow();
                    return Stream.of(ComponentUtils.updateForEntity(source, component2, entity, recursionDepth));
                }
                catch (final Exception var6x) {
                    NbtContents.LOGGER.warn("Failed to parse component: {}", tag, var6x);
                    return Stream.of(new MutableComponent[0]);
                }
            }).reduce((mutableComponent, component1) -> mutableComponent.append(component).append(component1)).orElseGet(Component::empty);
        }
        final Stream<String> stream2 = stream.map((Function<? super Tag, ? extends String>)NbtContents::asString);
        return ComponentUtils.updateSeparatorForEntity(source, this.separator, entity, recursionDepth).map(mutableComponent -> stream1.map(Component::literal).reduce((mutableComponent1, otherMutableComponent) -> mutableComponent1.append(mutableComponent).append(otherMutableComponent)).orElseGet(Component::empty)).orElseGet(() -> Component.literal(stream1.collect(Collectors.joining(", "))));
    }
    
    private static String asString(final Tag tag) {
        Label_0023: {
            if (!(tag instanceof StringTag)) {
                break Label_0023;
            }
            final StringTag stringTag = (StringTag)tag;
            try {
                String s;
                final String var5 = s = stringTag.value();
                return s;
                s = tag.toString();
                return s;
            }
            catch (final Throwable cause) {
                throw new MatchException(cause.toString(), cause);
            }
        }
    }
    
    @Override
    public MapCodec<NbtContents> codec() {
        return NbtContents.MAP_CODEC;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.STRING.fieldOf("nbt").forGetter(NbtContents::getNbtPath), Codec.BOOL.lenientOptionalFieldOf("interpret", false).forGetter(NbtContents::isInterpreting), ComponentSerialization.CODEC.lenientOptionalFieldOf("separator").forGetter(NbtContents::getSeparator), DataSources.CODEC.forGetter(NbtContents::getDataSource)).apply(instance, NbtContents::new));
    }
}
