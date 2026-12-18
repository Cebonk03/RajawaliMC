// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.StringRepresentable;
import java.util.function.Function;
import net.minecraft.util.ExtraCodecs;
import java.util.function.UnaryOperator;
import net.minecraft.util.context.ContextKey;
import com.mojang.serialization.Codec;

public interface LootContextArg<R>
{
    public static final Codec<LootContextArg<Object>> ENTITY_OR_BLOCK = createArgCodec(argCodecBuilder -> argCodecBuilder.anyOf(LootContext.EntityTarget.values()).anyOf(LootContext.BlockEntityTarget.values()));
    
    R get(final LootContext p0);
    
    ContextKey<?> contextParam();
    
    default <U> LootContextArg<U> cast(final LootContextArg<? extends U> arg) {
        return (LootContextArg<U>)arg;
    }
    
    default <R> Codec<LootContextArg<R>> createArgCodec(final UnaryOperator<ArgCodecBuilder<R>> builder) {
        return builder.apply(new ArgCodecBuilder<R>()).build();
    }
    
    public static final class ArgCodecBuilder<R>
    {
        private final ExtraCodecs.LateBoundIdMapper<String, LootContextArg<R>> sources;
        
        ArgCodecBuilder() {
            this.sources = new ExtraCodecs.LateBoundIdMapper<String, LootContextArg<R>>();
        }
        
        public <T> ArgCodecBuilder<R> anyOf(final T[] values, final Function<T, String> nameGetter, final Function<T, ? extends LootContextArg<R>> factory) {
            for (final T object : values) {
                this.sources.put(nameGetter.apply(object), (LootContextArg)factory.apply(object));
            }
            return this;
        }
        
        public <T extends StringRepresentable> ArgCodecBuilder<R> anyOf(final T[] values, final Function<T, ? extends LootContextArg<R>> factory) {
            return this.anyOf(values, StringRepresentable::getSerializedName, factory);
        }
        
        public <T extends StringRepresentable & LootContextArg<? extends R>> ArgCodecBuilder<R> anyOf(final T[] values) {
            return this.anyOf(values, object -> LootContextArg.cast((LootContextArg<?>)object));
        }
        
        public ArgCodecBuilder<R> anyEntity(final Function<? super ContextKey<? extends Entity>, ? extends LootContextArg<R>> factory) {
            return this.anyOf(LootContext.EntityTarget.values(), entityTarget -> factory.apply(entityTarget.contextParam()));
        }
        
        public ArgCodecBuilder<R> anyBlockEntity(final Function<? super ContextKey<? extends BlockEntity>, ? extends LootContextArg<R>> factory) {
            return this.anyOf(LootContext.BlockEntityTarget.values(), blockEntityTarget -> factory.apply(blockEntityTarget.contextParam()));
        }
        
        public ArgCodecBuilder<R> anyItemStack(final Function<? super ContextKey<? extends ItemStack>, ? extends LootContextArg<R>> factory) {
            return this.anyOf(LootContext.ItemStackTarget.values(), itemStackTarget -> factory.apply(itemStackTarget.contextParam()));
        }
        
        Codec<LootContextArg<R>> build() {
            return this.sources.codec(Codec.STRING);
        }
    }
    
    public interface Getter<T, R> extends LootContextArg<R>
    {
        R get(final T p0);
        
        ContextKey<? extends T> contextParam();
        
        default R get(final LootContext context) {
            final T optionalParameter = context.getOptionalParameter((ContextKey<T>)this.contextParam());
            return (optionalParameter != null) ? this.get(optionalParameter) : null;
        }
    }
    
    public interface SimpleGetter<T> extends LootContextArg<T>
    {
        ContextKey<? extends T> contextParam();
        
        default T get(final LootContext context) {
            return context.getOptionalParameter((ContextKey<T>)this.contextParam());
        }
    }
}
