// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.synchronization;

import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import java.util.function.Supplier;
import net.minecraft.commands.CommandBuildContext;
import java.util.function.Function;
import com.mojang.brigadier.arguments.ArgumentType;

public class SingletonArgumentInfo<A extends ArgumentType<?>> implements ArgumentTypeInfo<A, Template>
{
    private final Template template;
    
    private SingletonArgumentInfo(final Function<CommandBuildContext, A> constructor) {
        this.template = new Template(constructor);
    }
    
    public static <T extends ArgumentType<?>> SingletonArgumentInfo<T> contextFree(final Supplier<T> argumentTypeSupplier) {
        return new SingletonArgumentInfo<T>(context -> argumentTypeSupplier.get());
    }
    
    public static <T extends ArgumentType<?>> SingletonArgumentInfo<T> contextAware(final Function<CommandBuildContext, T> argumentType) {
        return new SingletonArgumentInfo<T>(argumentType);
    }
    
    @Override
    public void serializeToNetwork(final Template template, final FriendlyByteBuf buffer) {
    }
    
    @Override
    public void serializeToJson(final Template template, final JsonObject json) {
    }
    
    @Override
    public Template deserializeFromNetwork(final FriendlyByteBuf buffer) {
        return this.template;
    }
    
    @Override
    public Template unpack(final A argument) {
        return this.template;
    }
    
    public final class Template implements ArgumentTypeInfo.Template<A>
    {
        private final Function<CommandBuildContext, A> constructor;
        
        public Template(final Function<CommandBuildContext, A> constructor) {
            this.constructor = constructor;
        }
        
        @Override
        public A instantiate(final CommandBuildContext context) {
            return this.constructor.apply(context);
        }
        
        @Override
        public ArgumentTypeInfo<A, ?> type() {
            return SingletonArgumentInfo.this;
        }
    }
}
