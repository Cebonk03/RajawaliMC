// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.resources;

import com.mojang.brigadier.Message;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import java.util.function.Function;
import org.apache.commons.lang3.StringUtils;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.ImmutableStringReader;
import com.mojang.brigadier.StringReader;
import java.util.function.UnaryOperator;
import com.mojang.serialization.DataResult;
import net.minecraft.IdentifierException;
import io.netty.buffer.ByteBufUtil;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;

public final class Identifier implements Comparable<Identifier>
{
    public static final Codec<Identifier> CODEC;
    public static final StreamCodec<ByteBuf, Identifier> STREAM_CODEC;
    public static final SimpleCommandExceptionType ERROR_INVALID;
    public static final char NAMESPACE_SEPARATOR = ':';
    public static final String DEFAULT_NAMESPACE = "minecraft";
    public static final String REALMS_NAMESPACE = "realms";
    public static final String PAPER_NAMESPACE = "paper";
    private final String namespace;
    private final String path;
    private final String cachedToString;
    
    private Identifier(final String namespace, final String path) {
        assert isValidNamespace(namespace);
        assert isValidPath(path);
        final String resourceLocation = namespace + ":" + path;
        if (resourceLocation.length() > 32767 || ByteBufUtil.utf8MaxBytes(resourceLocation) > 65535) {
            throw new IdentifierException("Resource location too long: " + resourceLocation);
        }
        this.cachedToString = resourceLocation;
        this.namespace = namespace;
        this.path = path;
    }
    
    private static Identifier createUntrusted(final String namespace, final String path) {
        return new Identifier(assertValidNamespace(namespace, path), assertValidPath(namespace, path));
    }
    
    public static Identifier fromNamespaceAndPath(final String namespace, final String path) {
        return createUntrusted(namespace, path);
    }
    
    public static Identifier parse(final String location) {
        return bySeparator(location, ':');
    }
    
    public static Identifier withDefaultNamespace(final String location) {
        return new Identifier("minecraft", assertValidPath("minecraft", location));
    }
    
    public static Identifier tryParse(final String location) {
        return tryBySeparator(location, ':');
    }
    
    public static Identifier tryBuild(final String namespace, final String path) {
        return (isValidNamespace(namespace) && isValidPath(path)) ? new Identifier(namespace, path) : null;
    }
    
    public static Identifier bySeparator(final String location, final char separator) {
        final int index = location.indexOf(separator);
        if (index < 0) {
            return withDefaultNamespace(location);
        }
        final String sub = location.substring(index + 1);
        if (index != 0) {
            final String sub2 = location.substring(0, index);
            return createUntrusted(sub2, sub);
        }
        return withDefaultNamespace(sub);
    }
    
    public static Identifier tryBySeparator(final String location, final char separator) {
        final int index = location.indexOf(separator);
        if (index < 0) {
            return isValidPath(location) ? new Identifier("minecraft", location) : null;
        }
        final String sub = location.substring(index + 1);
        if (!isValidPath(sub)) {
            return null;
        }
        if (index != 0) {
            final String sub2 = location.substring(0, index);
            return isValidNamespace(sub2) ? new Identifier(sub2, sub) : null;
        }
        return new Identifier("minecraft", sub);
    }
    
    public static DataResult<Identifier> read(final String location) {
        try {
            return DataResult.success(parse(location));
        }
        catch (final IdentifierException var2) {
            return DataResult.error(() -> "Not a valid resource location: " + location + " " + var2.getMessage());
        }
    }
    
    public String getPath() {
        return this.path;
    }
    
    public String getNamespace() {
        return this.namespace;
    }
    
    public Identifier withPath(final String path) {
        return new Identifier(this.namespace, assertValidPath(this.namespace, path));
    }
    
    public Identifier withPath(final UnaryOperator<String> pathOperator) {
        return this.withPath(pathOperator.apply(this.path));
    }
    
    public Identifier withPrefix(final String pathPrefix) {
        return this.withPath(pathPrefix + this.path);
    }
    
    public Identifier withSuffix(final String pathSuffix) {
        return this.withPath(this.path + pathSuffix);
    }
    
    @Override
    public String toString() {
        return this.cachedToString;
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this != other) {
            if (other instanceof final Identifier identifier) {
                if (this.cachedToString.equals(identifier.cachedToString)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    public int hashCode() {
        return 31 * this.namespace.hashCode() + this.path.hashCode();
    }
    
    @Override
    public int compareTo(final Identifier other) {
        int i = this.path.compareTo(other.path);
        if (i == 0) {
            i = this.namespace.compareTo(other.namespace);
        }
        return i;
    }
    
    public String toDebugFileName() {
        return this.toString().replace('/', '_').replace(':', '_');
    }
    
    public String toLanguageKey() {
        return this.namespace + "." + this.path;
    }
    
    public String toShortLanguageKey() {
        return this.namespace.equals("minecraft") ? this.path : this.toLanguageKey();
    }
    
    public String toShortString() {
        return this.namespace.equals("minecraft") ? this.path : this.toString();
    }
    
    public String toLanguageKey(final String type) {
        return type + "." + this.toLanguageKey();
    }
    
    public String toLanguageKey(final String type, final String key) {
        return type + "." + this.toLanguageKey() + "." + key;
    }
    
    private static String readGreedy(final StringReader reader) {
        final int cursor = reader.getCursor();
        while (reader.canRead() && isAllowedInIdentifier(reader.peek())) {
            reader.skip();
        }
        return reader.getString().substring(cursor, reader.getCursor());
    }
    
    public static Identifier read(final StringReader reader) throws CommandSyntaxException {
        final int cursor = reader.getCursor();
        final String greedy = readGreedy(reader);
        try {
            return parse(greedy);
        }
        catch (final IdentifierException var4) {
            reader.setCursor(cursor);
            throw Identifier.ERROR_INVALID.createWithContext(reader);
        }
    }
    
    public static Identifier readNonEmpty(final StringReader reader) throws CommandSyntaxException {
        final int cursor = reader.getCursor();
        final String greedy = readGreedy(reader);
        if (greedy.isEmpty()) {
            throw Identifier.ERROR_INVALID.createWithContext(reader);
        }
        try {
            return parse(greedy);
        }
        catch (final IdentifierException var4) {
            reader.setCursor(cursor);
            throw Identifier.ERROR_INVALID.createWithContext(reader);
        }
    }
    
    public static boolean isAllowedInIdentifier(final char character) {
        return (character >= '0' && character <= '9') || (character >= 'a' && character <= 'z') || character == '_' || character == ':' || character == '/' || character == '.' || character == '-';
    }
    
    public static boolean isValidPath(final String path) {
        for (int i = 0; i < path.length(); ++i) {
            if (!validPathChar(path.charAt(i))) {
                return false;
            }
        }
        return true;
    }
    
    public static boolean isValidNamespace(final String namespace) {
        for (int i = 0; i < namespace.length(); ++i) {
            if (!validNamespaceChar(namespace.charAt(i))) {
                return false;
            }
        }
        return true;
    }
    
    private static String assertValidNamespace(final String namespace, final String path) {
        if (!isValidNamespace(namespace)) {
            throw new IdentifierException("Non [a-z0-9_.-] character in namespace of location: " + StringUtils.normalizeSpace(namespace) + ":" + StringUtils.normalizeSpace(path));
        }
        return namespace;
    }
    
    public static boolean validPathChar(final char pathChar) {
        return pathChar == '_' || pathChar == '-' || (pathChar >= 'a' && pathChar <= 'z') || (pathChar >= '0' && pathChar <= '9') || pathChar == '/' || pathChar == '.';
    }
    
    private static boolean validNamespaceChar(final char namespaceChar) {
        return namespaceChar == '_' || namespaceChar == '-' || (namespaceChar >= 'a' && namespaceChar <= 'z') || (namespaceChar >= '0' && namespaceChar <= '9') || namespaceChar == '.';
    }
    
    private static String assertValidPath(final String namespace, final String path) {
        if (!isValidPath(path)) {
            throw new IdentifierException("Non [a-z0-9/._-] character in path of location: " + namespace + ":" + StringUtils.normalizeSpace(path));
        }
        return path;
    }
    
    static {
        CODEC = Codec.STRING.comapFlatMap((Function<? super Object, ? extends DataResult<? extends Identifier>>)Identifier::read, (Function<? super Identifier, ?>)Identifier::toString).stable();
        STREAM_CODEC = ByteBufCodecs.STRING_UTF8.map((Function<? super String, ? extends Identifier>)Identifier::parse, (Function<? super Identifier, ? extends String>)Identifier::toString);
        ERROR_INVALID = new SimpleCommandExceptionType(Component.translatable("argument.id.invalid"));
    }
}
