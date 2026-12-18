// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat.contents.data;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import java.util.stream.Stream;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.StringReader;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import com.mojang.serialization.MapCodec;
import net.minecraft.commands.arguments.coordinates.Coordinates;

record BlockDataSource(String posPattern, Coordinates compiledPos) implements DataSource {
    public static final MapCodec<BlockDataSource> MAP_CODEC;
    
    public BlockDataSource(final String posPattern) {
        this(posPattern, compilePos(posPattern));
    }
    
    private static Coordinates compilePos(final String posPattern) {
        try {
            return BlockPosArgument.blockPos().parse(new StringReader(posPattern));
        }
        catch (final CommandSyntaxException var2) {
            return null;
        }
    }
    
    @Override
    public Stream<CompoundTag> getData(final CommandSourceStack source) {
        if (this.compiledPos != null) {
            final ServerLevel level = source.getLevel();
            final BlockPos blockPos = this.compiledPos.getBlockPos(source);
            if (level.isLoaded(blockPos)) {
                final BlockEntity blockEntity = level.getBlockEntity(blockPos);
                if (blockEntity != null) {
                    return Stream.of(blockEntity.saveWithFullMetadata(source.registryAccess()));
                }
            }
        }
        return Stream.empty();
    }
    
    @Override
    public MapCodec<BlockDataSource> codec() {
        return BlockDataSource.MAP_CODEC;
    }
    
    @Override
    public String toString() {
        return "block=" + this.posPattern;
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this != other) {
            if (other instanceof final BlockDataSource blockDataSource) {
                if (this.posPattern.equals(blockDataSource.posPattern)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    public int hashCode() {
        return this.posPattern.hashCode();
    }
    
    static {
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.STRING.fieldOf("block").forGetter(BlockDataSource::posPattern)).apply(instance, BlockDataSource::new));
    }
}
