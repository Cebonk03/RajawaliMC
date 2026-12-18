// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function7;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Blocks;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Util;
import java.util.List;
import net.minecraft.util.RandomSource;
import java.util.function.Consumer;
import java.util.Objects;
import com.mojang.serialization.DataResult;
import net.minecraft.core.Direction;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.block.MultifaceSpreadeableBlock;
import com.mojang.serialization.Codec;

public class MultifaceGrowthConfiguration implements FeatureConfiguration
{
    public static final Codec<MultifaceGrowthConfiguration> CODEC;
    public final MultifaceSpreadeableBlock placeBlock;
    public final int searchRange;
    public final boolean canPlaceOnFloor;
    public final boolean canPlaceOnCeiling;
    public final boolean canPlaceOnWall;
    public final float chanceOfSpreading;
    public final HolderSet<Block> canBePlacedOn;
    private final ObjectArrayList<Direction> validDirections;
    
    private static DataResult<MultifaceSpreadeableBlock> apply(final Block block) {
        DataResult<MultifaceSpreadeableBlock> dataResult;
        if (block instanceof final MultifaceSpreadeableBlock multifaceSpreadeableBlock) {
            dataResult = DataResult.success(multifaceSpreadeableBlock);
        }
        else {
            dataResult = DataResult.error(() -> "Growth block should be a multiface spreadeable block");
        }
        return dataResult;
    }
    
    public MultifaceGrowthConfiguration(final MultifaceSpreadeableBlock placeBlock, final int searchRange, final boolean canPlaceOnFloor, final boolean canPlaceOnCeiling, final boolean canPlaceOnWall, final float chanceOfSpreading, final HolderSet<Block> canBePlacedOn) {
        this.placeBlock = placeBlock;
        this.searchRange = searchRange;
        this.canPlaceOnFloor = canPlaceOnFloor;
        this.canPlaceOnCeiling = canPlaceOnCeiling;
        this.canPlaceOnWall = canPlaceOnWall;
        this.chanceOfSpreading = chanceOfSpreading;
        this.canBePlacedOn = canBePlacedOn;
        this.validDirections = new ObjectArrayList<Direction>(6);
        if (canPlaceOnCeiling) {
            this.validDirections.add(Direction.UP);
        }
        if (canPlaceOnFloor) {
            this.validDirections.add(Direction.DOWN);
        }
        if (canPlaceOnWall) {
            final Direction.Plane horizontal = Direction.Plane.HORIZONTAL;
            final ObjectArrayList<Direction> validDirections = this.validDirections;
            Objects.requireNonNull(validDirections);
            horizontal.forEach(validDirections::add);
        }
    }
    
    public List<Direction> getShuffledDirectionsExcept(final RandomSource random, final Direction direction) {
        return Util.toShuffledList(this.validDirections.stream().filter(direction1 -> direction1 != direction), random);
    }
    
    public List<Direction> getShuffledDirections(final RandomSource random) {
        return Util.shuffledCopy(this.validDirections, random);
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(BuiltInRegistries.BLOCK.byNameCodec().fieldOf("block").flatXmap((Function<? super Object, ? extends DataResult<? extends MultifaceSpreadeableBlock>>)MultifaceGrowthConfiguration::apply, (Function<? super MultifaceSpreadeableBlock, ? extends DataResult<?>>)DataResult::success).orElse((MultifaceSpreadeableBlock)Blocks.GLOW_LICHEN).forGetter(config -> config.placeBlock), Codec.intRange(1, 64).fieldOf("search_range").orElse(10).forGetter(config -> config.searchRange), Codec.BOOL.fieldOf("can_place_on_floor").orElse(false).forGetter(config -> config.canPlaceOnFloor), Codec.BOOL.fieldOf("can_place_on_ceiling").orElse(false).forGetter(config -> config.canPlaceOnCeiling), Codec.BOOL.fieldOf("can_place_on_wall").orElse(false).forGetter(config -> config.canPlaceOnWall), Codec.floatRange(0.0f, 1.0f).fieldOf("chance_of_spreading").orElse(0.5f).forGetter(config -> config.chanceOfSpreading), RegistryCodecs.homogeneousList((ResourceKey<? extends Registry<Object>>)Registries.BLOCK).fieldOf("can_be_placed_on").forGetter(config -> config.canBePlacedOn)).apply(instance, MultifaceGrowthConfiguration::new));
    }
}
