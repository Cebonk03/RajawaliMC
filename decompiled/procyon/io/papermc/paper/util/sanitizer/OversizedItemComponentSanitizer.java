// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.util.sanitizer;

import net.minecraft.core.component.DataComponentType;
import java.util.Set;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import io.papermc.paper.util.SafeAutoClosable;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.util.Mth;
import java.util.List;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.component.DataComponents;
import io.papermc.paper.configuration.GlobalConfiguration;
import java.util.function.UnaryOperator;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public final class OversizedItemComponentSanitizer
{
    public static final StreamCodec<RegistryFriendlyByteBuf, ChargedProjectiles> CHARGED_PROJECTILES;
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemContainerContents> CONTAINER;
    public static final StreamCodec<RegistryFriendlyByteBuf, BundleContents> BUNDLE_CONTENTS;
    
    private static <B, A> StreamCodec<B, A> codec(final StreamCodec<B, A> delegate, final UnaryOperator<A> sanitizer) {
        return new DataSanitizationCodec<B, A>(delegate, sanitizer);
    }
    
    private static ChargedProjectiles sanitizeChargedProjectiles(final ChargedProjectiles projectiles) {
        if (projectiles.isEmpty()) {
            return projectiles;
        }
        if (GlobalConfiguration.get().unsupportedSettings.oversizedItemComponentSanitizer.dontSanitize().contains(DataComponents.CHARGED_PROJECTILES)) {
            return projectiles;
        }
        return ChargedProjectiles.of(List.of(new ItemStack(projectiles.contains(Items.FIREWORK_ROCKET) ? Items.FIREWORK_ROCKET : Items.ARROW)));
    }
    
    private static ItemContainerContents sanitizeItemContainerContents(final ItemContainerContents contents) {
        if (GlobalConfiguration.get().unsupportedSettings.oversizedItemComponentSanitizer.dontSanitize().contains(DataComponents.CONTAINER)) {
            return contents;
        }
        return ItemContainerContents.EMPTY;
    }
    
    private static BundleContents sanitizeBundleContents(final BundleContents contents) {
        if (contents.isEmpty()) {
            return contents;
        }
        if (GlobalConfiguration.get().unsupportedSettings.oversizedItemComponentSanitizer.dontSanitize().contains(DataComponents.BUNDLE_CONTENTS)) {
            return contents;
        }
        int sizeUsed = Mth.mulAndTruncate(contents.weight(), 64);
        if (sizeUsed <= 64) {
            return new BundleContents(List.of(new ItemStack(Items.PAPER, Math.max(1, sizeUsed))));
        }
        final List<ItemStack> sanitizedRepresentation = new ObjectArrayList<ItemStack>(sizeUsed / 64 + 1);
        while (sizeUsed > 0) {
            final int stackCount = Math.min(64, sizeUsed);
            sanitizedRepresentation.add(new ItemStack(Items.PAPER, stackCount));
            sizeUsed -= stackCount;
        }
        return new BundleContents(sanitizedRepresentation);
    }
    
    static {
        CHARGED_PROJECTILES = codec(ChargedProjectiles.STREAM_CODEC, OversizedItemComponentSanitizer::sanitizeChargedProjectiles);
        CONTAINER = codec(ItemContainerContents.STREAM_CODEC, OversizedItemComponentSanitizer::sanitizeItemContainerContents);
        BUNDLE_CONTENTS = new StreamCodec<RegistryFriendlyByteBuf, BundleContents>() {
            @Override
            public BundleContents decode(final RegistryFriendlyByteBuf buffer) {
                return BundleContents.STREAM_CODEC.decode(buffer);
            }
            
            @Override
            public void encode(final RegistryFriendlyByteBuf buffer, final BundleContents value) {
                if (!ItemObfuscationSession.currentSession().obfuscationLevel().obfuscateOversized()) {
                    BundleContents.STREAM_CODEC.encode(buffer, value);
                    return;
                }
                try (final SafeAutoClosable ignored = ItemObfuscationSession.withContext(c -> c.level(ItemObfuscationSession.ObfuscationLevel.OVERSIZED))) {
                    BundleContents.STREAM_CODEC.encode(buffer, OversizedItemComponentSanitizer.sanitizeBundleContents(value));
                }
            }
        };
    }
    
    record DataSanitizationCodec<B, A>(StreamCodec<B, A> delegate, UnaryOperator<A> sanitizer) implements StreamCodec<B, A> {
        @Override
        public A decode(final B buf) {
            return this.delegate.decode(buf);
        }
        
        @Override
        public void encode(final B buf, final A value) {
            if (!ItemObfuscationSession.currentSession().obfuscationLevel().obfuscateOversized()) {
                this.delegate.encode(buf, value);
            }
            else {
                this.delegate.encode(buf, this.sanitizer.apply(value));
            }
        }
    }
    
    @ConfigSerializable
    record AssetOversizedItemComponentSanitizerConfiguration(Set<DataComponentType<?>> dontSanitize) {}
}
