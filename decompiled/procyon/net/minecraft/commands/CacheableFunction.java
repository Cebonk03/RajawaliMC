// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands;

import java.util.function.Function;
import net.minecraft.server.ServerFunctionManager;
import net.minecraft.commands.functions.CommandFunction;
import java.util.Optional;
import net.minecraft.resources.Identifier;
import com.mojang.serialization.Codec;

public class CacheableFunction
{
    public static final Codec<CacheableFunction> CODEC;
    private final Identifier id;
    private boolean resolved;
    private Optional<CommandFunction<CommandSourceStack>> function;
    
    public CacheableFunction(final Identifier id) {
        this.function = Optional.empty();
        this.id = id;
    }
    
    public Optional<CommandFunction<CommandSourceStack>> get(final ServerFunctionManager functionManager) {
        if (!this.resolved) {
            this.function = functionManager.get(this.id);
            this.resolved = true;
        }
        return this.function;
    }
    
    public Identifier getId() {
        return this.id;
    }
    
    @Override
    public boolean equals(final Object other) {
        if (other != this) {
            if (other instanceof final CacheableFunction cacheableFunction) {
                if (this.getId().equals(cacheableFunction.getId())) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    static {
        CODEC = Identifier.CODEC.xmap((Function<? super Identifier, ? extends CacheableFunction>)CacheableFunction::new, (Function<? super CacheableFunction, ? extends Identifier>)CacheableFunction::getId);
    }
}
