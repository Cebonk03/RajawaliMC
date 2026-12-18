// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat.contents;

import net.minecraft.network.chat.Component;
import java.util.function.Supplier;
import java.util.function.Function;

public class KeybindResolver
{
    static Function<String, Supplier<Component>> keyResolver;
    
    public static void setKeyResolver(final Function<String, Supplier<Component>> keyResolver) {
        KeybindResolver.keyResolver = keyResolver;
    }
    
    static {
        KeybindResolver.keyResolver = (Function<String, Supplier<Component>>)(text -> () -> Component.literal(text));
    }
}
