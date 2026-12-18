// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.entry;

import net.minecraft.resources.ResourceKey;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import org.bukkit.NamespacedKey;
import java.util.function.BiFunction;
import net.minecraft.core.Holder;
import java.util.function.Function;
import com.mojang.datafixers.util.Either;

public final class RegistryTypeMapper<M, A>
{
    final Either<Function<Holder<M>, ? extends A>, BiFunction<? super NamespacedKey, M, ? extends A>> minecraftToBukkit;
    private final boolean supportsDirectHolders;
    
    private static <M, A> Function<Holder<M>, ? extends A> wrap(final BiFunction<? super NamespacedKey, M, ? extends A> byValueCreator) {
        return (Function<Holder<M>, ? extends A>)(holder -> {
            if (holder instanceof Holder.Reference) {
                final Holder.Reference<M> reference = (Holder.Reference<M>)holder;
                return byValueCreator.apply(CraftNamespacedKey.fromResourceKey(reference.key()), reference.value());
            }
            else {
                throw new IllegalArgumentException("This type does not support direct holders: " + String.valueOf(holder));
            }
        });
    }
    
    public RegistryTypeMapper(final BiFunction<? super NamespacedKey, M, ? extends A> byValueCreator) {
        this.minecraftToBukkit = Either.right(byValueCreator);
        this.supportsDirectHolders = false;
    }
    
    public RegistryTypeMapper(final Function<Holder<M>, ? extends A> byHolderCreator, final boolean supportsDirectHolders) {
        this.minecraftToBukkit = Either.left(byHolderCreator);
        this.supportsDirectHolders = supportsDirectHolders;
    }
    
    public A createBukkit(final Holder<M> minecraft) {
        return this.minecraftToBukkit.map((Function<? super Function<Holder<M>, ? extends A>, ? extends Function<Holder<M>, A>>)Function.identity(), (Function<? super BiFunction<? super NamespacedKey, M, ? extends A>, ? extends Function<Holder<M>, A>>)RegistryTypeMapper::wrap).apply(minecraft);
    }
    
    public boolean supportsDirectHolders() {
        return this.supportsDirectHolders;
    }
    
    public boolean constructorUsesHolder() {
        return this.minecraftToBukkit.left().isPresent();
    }
}
