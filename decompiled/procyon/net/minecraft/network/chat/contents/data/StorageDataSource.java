// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat.contents.data;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.nbt.CompoundTag;
import java.util.stream.Stream;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.serialization.MapCodec;
import net.minecraft.resources.Identifier;

record StorageDataSource(Identifier id) implements DataSource {
    public static final MapCodec<StorageDataSource> MAP_CODEC;
    
    @Override
    public Stream<CompoundTag> getData(final CommandSourceStack source) {
        final CompoundTag compoundTag = source.getServer().getCommandStorage().get(this.id);
        return Stream.of(compoundTag);
    }
    
    @Override
    public MapCodec<StorageDataSource> codec() {
        return StorageDataSource.MAP_CODEC;
    }
    
    @Override
    public String toString() {
        return "storage=" + String.valueOf(this.id);
    }
    
    static {
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Identifier.CODEC.fieldOf("storage").forGetter(StorageDataSource::id)).apply(instance, StorageDataSource::new));
    }
}
