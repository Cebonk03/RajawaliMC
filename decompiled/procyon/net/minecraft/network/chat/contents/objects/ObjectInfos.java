// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat.contents.objects;

import net.minecraft.network.chat.ComponentSerialization;
import com.mojang.serialization.MapCodec;
import net.minecraft.util.ExtraCodecs;

public class ObjectInfos
{
    private static final ExtraCodecs.LateBoundIdMapper<String, MapCodec<? extends ObjectInfo>> ID_MAPPER;
    public static final MapCodec<ObjectInfo> CODEC;
    
    static {
        ID_MAPPER = new ExtraCodecs.LateBoundIdMapper<String, MapCodec<? extends ObjectInfo>>();
        CODEC = ComponentSerialization.createLegacyComponentMatcher(ObjectInfos.ID_MAPPER, ObjectInfo::codec, "object");
        ObjectInfos.ID_MAPPER.put("atlas", AtlasSprite.MAP_CODEC);
        ObjectInfos.ID_MAPPER.put("player", PlayerSprite.MAP_CODEC);
    }
}
