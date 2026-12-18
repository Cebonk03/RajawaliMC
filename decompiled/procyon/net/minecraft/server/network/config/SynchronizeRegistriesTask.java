// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.network.config;

import java.util.Collection;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.common.ClientboundUpdateTagsPacket;
import net.minecraft.tags.TagNetworkSerialization;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.RegistrySynchronization;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.protocol.configuration.ClientboundRegistryDataPacket;
import com.mojang.serialization.DynamicOps;
import net.minecraft.nbt.NbtOps;
import java.util.Set;
import net.minecraft.network.protocol.configuration.ClientboundSelectKnownPacks;
import net.minecraft.network.protocol.Packet;
import java.util.function.Consumer;
import net.minecraft.server.RegistryLayer;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.server.packs.repository.KnownPack;
import java.util.List;
import net.minecraft.server.network.ConfigurationTask;

public class SynchronizeRegistriesTask implements ConfigurationTask
{
    public static final Type TYPE;
    private final List<KnownPack> requestedPacks;
    private final LayeredRegistryAccess<RegistryLayer> registries;
    
    public SynchronizeRegistriesTask(final List<KnownPack> requestedPacks, final LayeredRegistryAccess<RegistryLayer> registries) {
        this.requestedPacks = requestedPacks;
        this.registries = registries;
    }
    
    @Override
    public void start(final Consumer<Packet<?>> task) {
        task.accept(new ClientboundSelectKnownPacks(this.requestedPacks));
    }
    
    private void sendRegistries(final Consumer<Packet<?>> packetSender, final Set<KnownPack> packs) {
        final DynamicOps<Tag> dynamicOps = (DynamicOps<Tag>)this.registries.compositeAccess().createSerializationContext((DynamicOps<Object>)NbtOps.INSTANCE);
        RegistrySynchronization.packRegistries(dynamicOps, this.registries.getAccessFrom(RegistryLayer.WORLDGEN), packs, (resourceKey, list) -> packetSender.accept(new ClientboundRegistryDataPacket(resourceKey, list)));
        packetSender.accept(new ClientboundUpdateTagsPacket(TagNetworkSerialization.serializeTagsToNetwork(this.registries)));
    }
    
    public void handleResponse(final List<KnownPack> packs, final Consumer<Packet<?>> packetSender) {
        if (packs.equals(this.requestedPacks)) {
            this.sendRegistries(packetSender, Set.copyOf((Collection<? extends KnownPack>)this.requestedPacks));
        }
        else {
            this.sendRegistries(packetSender, Set.of());
        }
    }
    
    @Override
    public Type type() {
        return SynchronizeRegistriesTask.TYPE;
    }
    
    static {
        TYPE = new Type("synchronize_registries");
    }
}
