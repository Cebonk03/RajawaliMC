// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.saveddata.maps;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.core.Holder;
import com.mojang.serialization.Codec;
import net.minecraft.resources.Identifier;

record MapDecorationType(Identifier assetId, boolean showOnItemFrame, int mapColor, boolean explorationMapElement, boolean trackCount) {
    public static final int NO_MAP_COLOR = -1;
    public static final Codec<Holder<MapDecorationType>> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<MapDecorationType>> STREAM_CODEC;
    
    public boolean hasMapColor() {
        return this.mapColor != -1;
    }
    
    static {
        CODEC = BuiltInRegistries.MAP_DECORATION_TYPE.holderByNameCodec();
        STREAM_CODEC = ByteBufCodecs.holderRegistry((ResourceKey<? extends Registry<MapDecorationType>>)Registries.MAP_DECORATION_TYPE);
    }
}
