// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.util.sanitizer;

import java.lang.invoke.CallSite;
import java.lang.reflect.UndeclaredThrowableException;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.SwitchBootstraps;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles;
import net.minecraft.util.Util;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.core.component.DataComponents;
import io.papermc.paper.configuration.GlobalConfiguration;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.item.alchemy.PotionContents;
import com.google.common.collect.ImmutableMap;
import java.util.function.UnaryOperator;
import net.minecraft.core.component.DataComponentType;
import java.util.Map;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class ItemComponentSanitizer
{
    static final Map<DataComponentType<?>, UnaryOperator<?>> SANITIZATION_OVERRIDES;
    
    private static <T> void put(final ImmutableMap.Builder map, final DataComponentType<T> type, final UnaryOperator<T> object) {
        map.put(type, object);
    }
    
    private static <T> UnaryOperator<T> empty(final T object) {
        return (UnaryOperator<T>)(unused -> object);
    }
    
    private static PotionContents sanitizePotionContents(final PotionContents potionContents) {
        if (potionContents.customColor().isPresent()) {
            return new PotionContents(Optional.empty(), potionContents.customColor(), List.of(), Optional.empty());
        }
        return potionContents;
    }
    
    private static ItemEnchantments dummyEnchantments() {
        final ItemEnchantments.Mutable obj = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        obj.set((Holder<Enchantment>)MinecraftServer.getServer().registryAccess().lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.ENCHANTMENT).getRandom(RandomSource.create()).orElseThrow(), 1);
        return obj.toImmutable();
    }
    
    public static int sanitizeCount(final ItemObfuscationSession obfuscationSession, final ItemStack itemStack, final int count) {
        if (obfuscationSession.obfuscationLevel() != ItemObfuscationSession.ObfuscationLevel.ALL) {
            return count;
        }
        if (GlobalConfiguration.get().anticheat.obfuscation.items.binding.getAssetObfuscation(itemStack).sanitizeCount()) {
            return 1;
        }
        return count;
    }
    
    public static boolean shouldDrop(final ItemObfuscationSession obfuscationSession, final DataComponentType<?> key) {
        if (obfuscationSession.obfuscationLevel() != ItemObfuscationSession.ObfuscationLevel.ALL) {
            return false;
        }
        final ItemStack targetItemstack = obfuscationSession.context().itemStack();
        return GlobalConfiguration.get().anticheat.obfuscation.items.binding.getAssetObfuscation(targetItemstack).patchStrategy().get(key) == ItemObfuscationBinding.BoundObfuscationConfiguration.MutationType.Drop.INSTANCE;
    }
    
    public static Optional<?> override(final ItemObfuscationSession obfuscationSession, final DataComponentType<?> key, final Optional<?> value) {
        if (obfuscationSession.obfuscationLevel() != ItemObfuscationSession.ObfuscationLevel.ALL) {
            return value;
        }
        if (value.isEmpty()) {
            return value;
        }
        final ItemStack targetItemstack = obfuscationSession.context().itemStack();
        final ItemObfuscationBinding.BoundObfuscationConfiguration.MutationType mutationType = GlobalConfiguration.get().anticheat.obfuscation.items.binding.getAssetObfuscation(targetItemstack).patchStrategy().get(key);
        return switch (/* invokedynamic(!) */ProcyonInvokeDynamicHelper_39.invoke(mutationType, false)) {
            default -> throw new MatchException(null, null);
            case 0 -> {
                final ItemObfuscationBinding.BoundObfuscationConfiguration.MutationType.Drop ignored = (ItemObfuscationBinding.BoundObfuscationConfiguration.MutationType.Drop)mutationType;
                yield Optional.empty();
            }
            case 1 -> {
                final ItemObfuscationBinding.BoundObfuscationConfiguration.MutationType.Sanitize sanitize = (ItemObfuscationBinding.BoundObfuscationConfiguration.MutationType.Sanitize)mutationType;
                yield Optional.of(sanitize.sanitizer().apply(value.get()));
            }
            case -1 -> value;
        };
    }
    
    static {
        SANITIZATION_OVERRIDES = Util.make(ImmutableMap.builder(), map -> {
            put(map, DataComponents.LODESTONE_TRACKER, (UnaryOperator<LodestoneTracker>)empty((T)new LodestoneTracker(Optional.empty(), false)));
            put(map, DataComponents.POTION_CONTENTS, ItemComponentSanitizer::sanitizePotionContents);
            if (MinecraftServer.getServer().registryAccess().lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.ENCHANTMENT).size() > 0) {
                put(map, DataComponents.ENCHANTMENTS, (UnaryOperator<ItemEnchantments>)empty((T)dummyEnchantments()));
                put(map, DataComponents.STORED_ENCHANTMENTS, (UnaryOperator<ItemEnchantments>)empty((T)dummyEnchantments()));
            }
        }).build();
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_39
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_39.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_39.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_39.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_39.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_39.LOOKUP;
                try {
                    handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), ItemObfuscationBinding.BoundObfuscationConfiguration.MutationType.Drop.class, ItemObfuscationBinding.BoundObfuscationConfiguration.MutationType.Sanitize.class)).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_39.fence = 1;
                ProcyonInvokeDynamicHelper_39.handle = handle;
                ProcyonInvokeDynamicHelper_39.fence = 0;
            }
            return handle;
        }
        
        private static int invoke(Object p0, int p1) {
            try {
                return ProcyonInvokeDynamicHelper_39.handle().invokeExact(p0, p1);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
}
