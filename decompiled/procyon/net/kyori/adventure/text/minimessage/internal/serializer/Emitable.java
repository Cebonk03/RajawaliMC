// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.text.minimessage.internal.serializer;

import org.jetbrains.annotations.Nullable;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

@FunctionalInterface
public interface Emitable
{
    void emit(@NotNull final TokenEmitter emitter);
    
    @Nullable
    default Component substitute() {
        return null;
    }
}
