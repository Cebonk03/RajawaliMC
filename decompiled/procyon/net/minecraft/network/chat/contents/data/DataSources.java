// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat.contents.data;

import net.minecraft.network.chat.ComponentSerialization;
import com.mojang.serialization.MapCodec;
import net.minecraft.util.ExtraCodecs;

public class DataSources
{
    private static final ExtraCodecs.LateBoundIdMapper<String, MapCodec<? extends DataSource>> ID_MAPPER;
    public static final MapCodec<DataSource> CODEC;
    
    static {
        ID_MAPPER = new ExtraCodecs.LateBoundIdMapper<String, MapCodec<? extends DataSource>>();
        CODEC = ComponentSerialization.createLegacyComponentMatcher(DataSources.ID_MAPPER, DataSource::codec, "source");
        DataSources.ID_MAPPER.put("entity", EntityDataSource.MAP_CODEC);
        DataSources.ID_MAPPER.put("block", BlockDataSource.MAP_CODEC);
        DataSources.ID_MAPPER.put("storage", StorageDataSource.MAP_CODEC);
    }
}
