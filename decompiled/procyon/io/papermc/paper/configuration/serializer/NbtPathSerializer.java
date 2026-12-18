// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.serializer;

import java.util.function.Predicate;
import java.lang.reflect.AnnotatedType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.lang.reflect.Type;
import com.mojang.brigadier.StringReader;
import java.util.Iterator;
import java.util.Collection;
import org.spongepowered.configurate.serialize.SerializationException;
import com.destroystokyo.paper.util.SneakyThrow;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.commands.arguments.NbtPathArgument;
import org.spongepowered.configurate.serialize.ScalarSerializer;

public class NbtPathSerializer extends ScalarSerializer.Annotated<NbtPathArgument.NbtPath>
{
    public static final NbtPathSerializer SERIALIZER;
    private static final NbtPathArgument DUMMY_ARGUMENT;
    
    private NbtPathSerializer() {
        super((Class)NbtPathArgument.NbtPath.class);
    }
    
    public static List<NbtPathArgument.NbtPath> fromString(final List<String> tags) {
        final List<NbtPathArgument.NbtPath> paths = new ArrayList<NbtPathArgument.NbtPath>();
        try {
            for (final String tag : tags) {
                paths.add(fromString(tag));
            }
        }
        catch (final SerializationException ex) {
            SneakyThrow.sneaky((Throwable)ex);
        }
        return List.copyOf((Collection<? extends NbtPathArgument.NbtPath>)paths);
    }
    
    private static NbtPathArgument.NbtPath fromString(final String tag) throws SerializationException {
        try {
            return NbtPathSerializer.DUMMY_ARGUMENT.parse(new StringReader(tag));
        }
        catch (final CommandSyntaxException e) {
            throw new SerializationException((Type)NbtPathArgument.NbtPath.class, (Throwable)e);
        }
    }
    
    public NbtPathArgument.NbtPath deserialize(final AnnotatedType type, final Object obj) throws SerializationException {
        return fromString(obj.toString());
    }
    
    protected Object serialize(final AnnotatedType type, final NbtPathArgument.NbtPath item, final Predicate<Class<?>> typeSupported) {
        return item.toString();
    }
    
    static {
        SERIALIZER = new NbtPathSerializer();
        DUMMY_ARGUMENT = new NbtPathArgument();
    }
}
