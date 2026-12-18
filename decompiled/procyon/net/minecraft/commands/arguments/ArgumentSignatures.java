// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments;

import net.minecraft.network.chat.MessageSignature;
import java.util.function.Predicate;
import java.util.Objects;
import net.minecraft.network.chat.SignableCommand;
import java.util.Collection;
import net.minecraft.network.codec.StreamDecoder;
import java.util.function.IntFunction;
import java.util.ArrayList;
import net.minecraft.network.FriendlyByteBuf;
import java.util.List;

record ArgumentSignatures(List<Entry> entries) {
    public static final ArgumentSignatures EMPTY;
    private static final int MAX_ARGUMENT_COUNT = 8;
    private static final int MAX_ARGUMENT_NAME_LENGTH = 16;
    
    public ArgumentSignatures(final FriendlyByteBuf buffer) {
        this(buffer.readCollection((IntFunction<List<Entry>>)FriendlyByteBuf.limitValue((IntFunction<C>)ArrayList::new, 8), Entry::new));
    }
    
    public void write(final FriendlyByteBuf buffer) {
        buffer.writeCollection(this.entries, (buffer1, entry) -> entry.write(buffer1));
    }
    
    public static ArgumentSignatures signCommand(final SignableCommand<?> command, final Signer signer) {
        final List<Entry> list = command.arguments().stream().map(signedArgument -> {
            final MessageSignature messageSignature = signer.sign(signedArgument.value());
            Object o2 = null;
            if (messageSignature != null) {
                new(net.minecraft.commands.arguments.ArgumentSignatures.Entry.class)();
                new Entry(signedArgument.name(), messageSignature);
            }
            else {
                o2 = null;
            }
            return o2;
        }).filter(Objects::nonNull).toList();
        return new ArgumentSignatures(list);
    }
    
    static {
        EMPTY = new ArgumentSignatures(List.of());
    }
    
    record Entry(String name, MessageSignature signature) {
        public Entry(final FriendlyByteBuf buffer) {
            this(buffer.readUtf(16), MessageSignature.read(buffer));
        }
        
        public void write(final FriendlyByteBuf buffer) {
            buffer.writeUtf(this.name, 16);
            MessageSignature.write(buffer, this.signature);
        }
    }
    
    @FunctionalInterface
    public interface Signer
    {
        MessageSignature sign(final String p0);
    }
}
