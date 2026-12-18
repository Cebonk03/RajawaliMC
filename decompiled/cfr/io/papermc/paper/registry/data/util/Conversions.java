/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.data.util;

import com.google.common.base.Preconditions;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JavaOps;
import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.adventure.WrapperAwareSerializer;
import io.papermc.paper.registry.PaperRegistries;
import io.papermc.paper.registry.PaperRegistryBuilder;
import io.papermc.paper.registry.PaperRegistryBuilderFactory;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.data.client.ClientTextureAsset;
import io.papermc.paper.registry.entry.RegistryEntryMeta;
import java.util.function.Consumer;
import net.minecraft.core.ClientAsset;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import org.bukkit.Keyed;
import org.bukkit.craftbukkit.CraftRegistry;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.Nullable;

public class Conversions {
    private static @Nullable Conversions globalInstance;
    private final RegistryOps.RegistryInfoLookup lookup;
    private final WrapperAwareSerializer serializer;
    private final RegistryOps<Object> javaOps;
    private static transient /* synthetic */ String oNMeEeXGkX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static Conversions global() {
        if (globalInstance == null) {
            RegistryAccess globalAccess = CraftRegistry.getMinecraftRegistry();
            Preconditions.checkState(globalAccess != null, "Global registry access is not available");
            globalInstance = new Conversions(new RegistryOps.HolderLookupAdapter(globalAccess));
        }
        return globalInstance;
    }

    public Conversions(RegistryOps.RegistryInfoLookup lookup) {
        this.lookup = lookup;
        this.serializer = new WrapperAwareSerializer(() -> RegistryOps.create(JavaOps.INSTANCE, lookup));
        this.javaOps = RegistryOps.create(JavaOps.INSTANCE, lookup);
    }

    public <OUT, IN> OUT convert(IN in, Codec<OUT> outCodec, Codec<IN> inCodec) {
        Object obj = inCodec.encodeStart(this.javaOps, in).getOrThrow(s -> new RuntimeException("Failed to encode input: " + String.valueOf(in) + "; " + s));
        return (OUT)outCodec.decode(this.javaOps, obj).getOrThrow(s -> new RuntimeException("Failed to decode to output: " + String.valueOf(obj) + "; " + s)).getFirst();
    }

    public RegistryOps.RegistryInfoLookup lookup() {
        return this.lookup;
    }

    public <M> Holder.Reference<M> getReferenceHolder(ResourceKey<M> key) {
        return this.lookup.lookup(key.registryKey()).orElseThrow().getter().getOrThrow(key);
    }

    @Contract(value="null -> null; !null -> !null")
    public @Nullable Component asVanilla(@Nullable net.kyori.adventure.text.Component adventure) {
        if (adventure == null) {
            return null;
        }
        return this.serializer.serialize(adventure);
    }

    public net.kyori.adventure.text.Component asAdventure(@Nullable Component vanilla) {
        return vanilla == null ? net.kyori.adventure.text.Component.empty() : this.serializer.deserialize(vanilla);
    }

    public ClientTextureAsset asBukkit( @Nullable ClientAsset.Texture clientTextureAsset) {
        return clientTextureAsset == null ? null : ClientTextureAsset.clientTextureAsset(PaperAdventure.asAdventure(clientTextureAsset.id()), PaperAdventure.asAdventure(clientTextureAsset.texturePath()));
    }

    public ClientAsset.ResourceTexture asVanilla(@Nullable ClientTextureAsset clientTextureAsset) {
        return clientTextureAsset == null ? null : new ClientAsset.ResourceTexture(PaperAdventure.asVanilla(clientTextureAsset.identifier()), PaperAdventure.asVanilla(clientTextureAsset.texturePath()));
    }

    private static <M, A extends Keyed, B extends PaperRegistryBuilder<M, A>> RegistryEntryMeta.Buildable<M, A, B> getDirectHolderBuildableMeta(RegistryKey<A> registryKey) {
        RegistryEntryMeta.Buildable buildableMeta = PaperRegistries.getBuildableMeta(registryKey);
        Preconditions.checkArgument(buildableMeta.registryTypeMapper().supportsDirectHolders(), "Registry type mapper must support direct holders");
        return buildableMeta;
    }

    public <M, A extends Keyed, B extends PaperRegistryBuilder<M, A>> A createApiInstanceFromBuilder(RegistryKey<A> registryKey, Consumer<? super PaperRegistryBuilderFactory<M, A, B>> value) {
        RegistryEntryMeta.Buildable<M, A, B> meta = Conversions.getDirectHolderBuildableMeta(registryKey);
        PaperRegistryBuilderFactory<M, A, B> builderFactory = this.createRegistryBuilderFactory(registryKey, meta);
        value.accept(builderFactory);
        return (A)((Keyed)meta.registryTypeMapper().createBukkit(Holder.direct(builderFactory.requireBuilder().build())));
    }

    public <M, A extends Keyed, B extends PaperRegistryBuilder<M, A>> Holder<M> createHolderFromBuilder(RegistryKey<A> registryKey, Consumer<? super PaperRegistryBuilderFactory<M, A, B>> value) {
        RegistryEntryMeta.Buildable<M, A, B> meta = Conversions.getDirectHolderBuildableMeta(registryKey);
        PaperRegistryBuilderFactory<M, A, B> builderFactory = this.createRegistryBuilderFactory(registryKey, meta);
        value.accept(builderFactory);
        return Holder.direct(builderFactory.requireBuilder().build());
    }

    private <M, A extends Keyed, B extends PaperRegistryBuilder<M, A>> PaperRegistryBuilderFactory<M, A, B> createRegistryBuilderFactory(RegistryKey<A> registryKey, RegistryEntryMeta.Buildable<M, A, B> buildableMeta) {
        ResourceKey resourceRegistryKey = PaperRegistries.registryToNms(registryKey);
        HolderGetter lookupForBuilders = this.lookup.lookupForValueCopyViaBuilders().lookupOrThrow(resourceRegistryKey);
        return new PaperRegistryBuilderFactory(resourceRegistryKey, this, buildableMeta.builderFiller(), ((HolderLookup.RegistryLookup)lookupForBuilders)::getValueForCopying);
    }
}

