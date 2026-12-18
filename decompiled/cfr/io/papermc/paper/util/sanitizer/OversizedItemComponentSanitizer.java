/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.util.sanitizer;

import io.papermc.paper.configuration.GlobalConfiguration;
import io.papermc.paper.util.SafeAutoClosable;
import io.papermc.paper.util.sanitizer.ItemObfuscationSession;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.UnaryOperator;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.component.ItemContainerContents;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

public final class OversizedItemComponentSanitizer {
    public static final StreamCodec<RegistryFriendlyByteBuf, ChargedProjectiles> CHARGED_PROJECTILES = OversizedItemComponentSanitizer.codec(ChargedProjectiles.STREAM_CODEC, OversizedItemComponentSanitizer::sanitizeChargedProjectiles);
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemContainerContents> CONTAINER = OversizedItemComponentSanitizer.codec(ItemContainerContents.STREAM_CODEC, OversizedItemComponentSanitizer::sanitizeItemContainerContents);
    public static final StreamCodec<RegistryFriendlyByteBuf, BundleContents> BUNDLE_CONTENTS = new StreamCodec<RegistryFriendlyByteBuf, BundleContents>(){
        private static transient /* synthetic */ String FdzlnhSIkX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public BundleContents decode(RegistryFriendlyByteBuf buffer) {
            return (BundleContents)BundleContents.STREAM_CODEC.decode(buffer);
        }

        @Override
        public void encode(RegistryFriendlyByteBuf buffer, BundleContents value) {
            if (!ItemObfuscationSession.currentSession().obfuscationLevel().obfuscateOversized()) {
                BundleContents.STREAM_CODEC.encode(buffer, value);
                return;
            }
            try (SafeAutoClosable ignored = ItemObfuscationSession.withContext(c -> c.level(ItemObfuscationSession.ObfuscationLevel.OVERSIZED));){
                BundleContents.STREAM_CODEC.encode(buffer, OversizedItemComponentSanitizer.sanitizeBundleContents(value));
            }
        }
    };
    private static transient /* synthetic */ String kxNDzpjRXu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private static <B, A> StreamCodec<B, A> codec(StreamCodec<B, A> delegate, UnaryOperator<A> sanitizer) {
        return new DataSanitizationCodec<B, A>(delegate, sanitizer);
    }

    private static ChargedProjectiles sanitizeChargedProjectiles(ChargedProjectiles projectiles) {
        if (projectiles.isEmpty()) {
            return projectiles;
        }
        if (GlobalConfiguration.get().unsupportedSettings.oversizedItemComponentSanitizer.dontSanitize().contains(DataComponents.CHARGED_PROJECTILES)) {
            return projectiles;
        }
        return ChargedProjectiles.of(List.of(new ItemStack(projectiles.contains(Items.FIREWORK_ROCKET) ? Items.FIREWORK_ROCKET : Items.ARROW)));
    }

    private static ItemContainerContents sanitizeItemContainerContents(ItemContainerContents contents) {
        if (GlobalConfiguration.get().unsupportedSettings.oversizedItemComponentSanitizer.dontSanitize().contains(DataComponents.CONTAINER)) {
            return contents;
        }
        return ItemContainerContents.EMPTY;
    }

    private static BundleContents sanitizeBundleContents(BundleContents contents) {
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
        ObjectArrayList<ItemStack> sanitizedRepresentation = new ObjectArrayList<ItemStack>(sizeUsed / 64 + 1);
        while (sizeUsed > 0) {
            int stackCount = Math.min(64, sizeUsed);
            sanitizedRepresentation.add(new ItemStack(Items.PAPER, stackCount));
            sizeUsed -= stackCount;
        }
        return new BundleContents(sanitizedRepresentation);
    }

    private record DataSanitizationCodec<B, A>(StreamCodec<B, A> delegate, UnaryOperator<A> sanitizer) implements StreamCodec<B, A>
    {
        private static transient /* synthetic */ String GpYLoOsRGv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public @NonNull A decode(@NonNull B buf) {
            return (A)this.delegate.decode(buf);
        }

        @Override
        public void encode(@NonNull B buf, @NonNull A value) {
            if (!ItemObfuscationSession.currentSession().obfuscationLevel().obfuscateOversized()) {
                this.delegate.encode(buf, value);
            } else {
                this.delegate.encode(buf, this.sanitizer.apply(value));
            }
        }
    }

    @ConfigSerializable
    public record AssetOversizedItemComponentSanitizerConfiguration(Set<DataComponentType<?>> dontSanitize) {
        private static transient /* synthetic */ String igXTYQBRfj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }
}

