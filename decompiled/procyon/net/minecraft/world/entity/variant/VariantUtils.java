// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.variant;

import java.util.stream.Stream;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.core.HolderLookup;
import java.util.function.Function;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.ValueOutput;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.Objects;
import net.minecraft.core.Registry;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.RegistryAccess;

public class VariantUtils
{
    public static final String TAG_VARIANT = "variant";
    
    public static <T> Holder<T> getDefaultOrAny(final RegistryAccess registryAccess, final ResourceKey<T> key) {
        final Registry<T> registry = registryAccess.lookupOrThrow((ResourceKey<? extends Registry<? extends T>>)key.registryKey());
        final Optional<Holder.Reference<T>> value = registry.get(key);
        final Registry<T> obj = registry;
        Objects.requireNonNull(obj);
        return value.or(obj::getAny).orElseThrow();
    }
    
    public static <T> Holder<T> getAny(final RegistryAccess registryAccess, final ResourceKey<? extends Registry<T>> registryKey) {
        return (Holder)registryAccess.lookupOrThrow((ResourceKey<? extends Registry<?>>)registryKey).getAny().orElseThrow();
    }
    
    public static <T> void writeVariant(final ValueOutput output, final Holder<T> variant) {
        variant.unwrapKey().ifPresent(resourceKey -> output.store("variant", Identifier.CODEC, resourceKey.identifier()));
    }
    
    public static <T> Optional<Holder<T>> readVariant(final ValueInput input, final ResourceKey<? extends Registry<T>> registryKey) {
        final Optional<Object> map = input.read("variant", Identifier.CODEC).map(identifier -> ResourceKey.create((ResourceKey<? extends Registry<Object>>)registryKey, identifier));
        final HolderLookup.Provider lookup = input.lookup();
        Objects.requireNonNull(lookup);
        return (Optional<Holder<T>>)map.flatMap((Function<? super Object, ? extends Optional<?>>)lookup::get);
    }
    
    public static <T extends PriorityProvider<SpawnContext, ?>> Optional<Holder.Reference<T>> selectVariantToSpawn(final SpawnContext context, final ResourceKey<Registry<T>> registryKey) {
        final ServerLevelAccessor serverLevelAccessor = context.level();
        final Stream<Holder.Reference<T>> stream = (Stream<Holder.Reference<T>>)serverLevelAccessor.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<?>>)registryKey).listElements();
        return PriorityProvider.pick(stream, Holder::value, serverLevelAccessor.getRandom(), context);
    }
}
