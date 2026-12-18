// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data.util;

import java.util.Optional;
import java.util.function.Function;
import java.util.Objects;
import io.papermc.paper.registry.PaperRegistryBuilderFactory;
import java.util.function.Consumer;
import io.papermc.paper.registry.PaperRegistries;
import io.papermc.paper.registry.entry.RegistryEntryMeta;
import io.papermc.paper.registry.PaperRegistryBuilder;
import org.bukkit.Keyed;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.registry.data.client.ClientTextureAsset;
import net.minecraft.core.ClientAsset;
import org.jetbrains.annotations.Contract;
import net.kyori.adventure.text.Component;
import net.minecraft.core.Registry;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JavaOps;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.HolderLookup;
import com.google.common.base.Preconditions;
import org.bukkit.craftbukkit.CraftRegistry;
import io.papermc.paper.adventure.WrapperAwareSerializer;
import net.minecraft.resources.RegistryOps;

public class Conversions
{
    private static Conversions globalInstance;
    private final RegistryOps.RegistryInfoLookup lookup;
    private final WrapperAwareSerializer serializer;
    private final RegistryOps<Object> javaOps;
    
    public static Conversions global() {
        if (Conversions.globalInstance == null) {
            final RegistryAccess globalAccess = CraftRegistry.getMinecraftRegistry();
            Preconditions.checkState(globalAccess != null, (Object)"Global registry access is not available");
            Conversions.globalInstance = new Conversions(new RegistryOps.HolderLookupAdapter(globalAccess));
        }
        return Conversions.globalInstance;
    }
    
    public Conversions(final RegistryOps.RegistryInfoLookup lookup) {
        this.lookup = lookup;
        this.serializer = new WrapperAwareSerializer(() -> RegistryOps.create((DynamicOps<Object>)JavaOps.INSTANCE, lookup));
        this.javaOps = RegistryOps.create((DynamicOps<Object>)JavaOps.INSTANCE, lookup);
    }
    
    public <OUT, IN> OUT convert(final IN in, final Codec<OUT> outCodec, final Codec<IN> inCodec) {
        final Object obj = inCodec.encodeStart(this.javaOps, in).getOrThrow(s -> new RuntimeException("Failed to encode input: " + String.valueOf(in) + "; " + s));
        return (OUT)outCodec.decode(this.javaOps, obj).getOrThrow(s -> new RuntimeException("Failed to decode to output: " + String.valueOf(obj) + "; " + s)).getFirst();
    }
    
    public RegistryOps.RegistryInfoLookup lookup() {
        return this.lookup;
    }
    
    public <M> Holder.Reference<M> getReferenceHolder(final ResourceKey<M> key) {
        return this.lookup.lookup((ResourceKey<? extends Registry<?>>)key.registryKey()).orElseThrow().getter().getOrThrow(key);
    }
    
    @Contract("null -> null; !null -> !null")
    public net.minecraft.network.chat.Component asVanilla(final Component adventure) {
        if (adventure == null) {
            return null;
        }
        return this.serializer.serialize(adventure);
    }
    
    public Component asAdventure(final net.minecraft.network.chat.Component vanilla) {
        return (vanilla == null) ? Component.empty() : this.serializer.deserialize(vanilla);
    }
    
    public ClientTextureAsset asBukkit(final ClientAsset.Texture clientTextureAsset) {
        return (clientTextureAsset == null) ? null : ClientTextureAsset.clientTextureAsset(PaperAdventure.asAdventure(clientTextureAsset.id()), PaperAdventure.asAdventure(clientTextureAsset.texturePath()));
    }
    
    public ClientAsset.ResourceTexture asVanilla(final ClientTextureAsset clientTextureAsset) {
        return (clientTextureAsset == null) ? null : new ClientAsset.ResourceTexture(PaperAdventure.asVanilla(clientTextureAsset.identifier()), PaperAdventure.asVanilla(clientTextureAsset.texturePath()));
    }
    
    private static <M, A extends Keyed, B extends PaperRegistryBuilder<M, A>> RegistryEntryMeta.Buildable<M, A, B> getDirectHolderBuildableMeta(final RegistryKey<A> registryKey) {
        final RegistryEntryMeta.Buildable<M, A, B> buildableMeta = PaperRegistries.getBuildableMeta(registryKey);
        Preconditions.checkArgument(buildableMeta.registryTypeMapper().supportsDirectHolders(), (Object)"Registry type mapper must support direct holders");
        return buildableMeta;
    }
    
    public <M, A extends Keyed, B extends PaperRegistryBuilder<M, A>> A createApiInstanceFromBuilder(final RegistryKey<A> registryKey, final Consumer<? super PaperRegistryBuilderFactory<M, A, B>> value) {
        final RegistryEntryMeta.Buildable<M, A, B> meta = getDirectHolderBuildableMeta(registryKey);
        final PaperRegistryBuilderFactory<M, A, B> builderFactory = this.createRegistryBuilderFactory(registryKey, meta);
        value.accept(builderFactory);
        return meta.registryTypeMapper().createBukkit(Holder.direct(((PaperRegistryBuilder<M, T>)builderFactory.requireBuilder()).build()));
    }
    
    public <M, A extends Keyed, B extends PaperRegistryBuilder<M, A>> Holder<M> createHolderFromBuilder(final RegistryKey<A> registryKey, final Consumer<? super PaperRegistryBuilderFactory<M, A, B>> value) {
        final RegistryEntryMeta.Buildable<M, A, B> meta = getDirectHolderBuildableMeta(registryKey);
        final PaperRegistryBuilderFactory<M, A, B> builderFactory = this.createRegistryBuilderFactory(registryKey, meta);
        value.accept(builderFactory);
        return Holder.direct(((PaperRegistryBuilder<M, T>)builderFactory.requireBuilder()).build());
    }
    
    private <M, A extends Keyed, B extends PaperRegistryBuilder<M, A>> PaperRegistryBuilderFactory<M, A, B> createRegistryBuilderFactory(final RegistryKey<A> registryKey, final RegistryEntryMeta.Buildable<M, A, B> buildableMeta) {
        final ResourceKey<? extends Registry<M>> resourceRegistryKey = (ResourceKey<? extends Registry<M>>)PaperRegistries.registryToNms(registryKey);
        final HolderLookup.RegistryLookup<M> lookupForBuilders = this.lookup.lookupForValueCopyViaBuilders().lookupOrThrow((ResourceKey<? extends Registry<? extends M>>)resourceRegistryKey);
        final ResourceKey<? extends Registry<M>> registryKey2 = resourceRegistryKey;
        final PaperRegistryBuilder.Filler<M, A, B> builderFiller = buildableMeta.builderFiller();
        final HolderLookup.RegistryLookup<M> obj = lookupForBuilders;
        Objects.requireNonNull(obj);
        return new PaperRegistryBuilderFactory<M, A, B>((ResourceKey<? extends Registry<Object>>)registryKey2, this, (PaperRegistryBuilder.Filler<Object, Keyed, PaperRegistryBuilder>)builderFiller, (Function<ResourceKey<Object>, Optional<Object>>)obj::getValueForCopying);
    }
}
