// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.Block;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.util.valueproviders.FloatProvider;
import java.util.Optional;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.SharedConstants;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.levelgen.Column;
import net.minecraft.world.level.LevelAccessor;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.LargeDripstoneConfiguration;

public class LargeDripstoneFeature extends Feature<LargeDripstoneConfiguration>
{
    public LargeDripstoneFeature(final Codec<LargeDripstoneConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<LargeDripstoneConfiguration> context) {
        final WorldGenLevel worldGenLevel = context.level();
        final BlockPos blockPos = context.origin();
        final LargeDripstoneConfiguration largeDripstoneConfiguration = context.config();
        final RandomSource randomSource = context.random();
        if (!DripstoneUtils.isEmptyOrWater(worldGenLevel, blockPos)) {
            return false;
        }
        final Optional<Column> optional = Column.scan(worldGenLevel, blockPos, largeDripstoneConfiguration.floorToCeilingSearchRange, DripstoneUtils::isEmptyOrWater, DripstoneUtils::isDripstoneBaseOrLava);
        if (optional.isEmpty() || !(optional.get() instanceof Column.Range)) {
            return false;
        }
        final Column.Range range = optional.get();
        if (range.height() < 4) {
            return false;
        }
        final int i = (int)(range.height() * largeDripstoneConfiguration.maxColumnRadiusToCaveHeightRatio);
        final int i2 = Mth.clamp(i, largeDripstoneConfiguration.columnRadius.getMinValue(), largeDripstoneConfiguration.columnRadius.getMaxValue());
        final int i3 = Mth.randomBetweenInclusive(randomSource, largeDripstoneConfiguration.columnRadius.getMinValue(), i2);
        final LargeDripstone largeDripstone = makeDripstone(blockPos.atY(range.ceiling() - 1), false, randomSource, i3, largeDripstoneConfiguration.stalactiteBluntness, largeDripstoneConfiguration.heightScale);
        final LargeDripstone largeDripstone2 = makeDripstone(blockPos.atY(range.floor() + 1), true, randomSource, i3, largeDripstoneConfiguration.stalagmiteBluntness, largeDripstoneConfiguration.heightScale);
        WindOffsetter windOffsetter;
        if (largeDripstone.isSuitableForWind(largeDripstoneConfiguration) && largeDripstone2.isSuitableForWind(largeDripstoneConfiguration)) {
            windOffsetter = new WindOffsetter(blockPos.getY(), randomSource, largeDripstoneConfiguration.windSpeed);
        }
        else {
            windOffsetter = WindOffsetter.noWind();
        }
        final boolean flag = largeDripstone.moveBackUntilBaseIsInsideStoneAndShrinkRadiusIfNecessary(worldGenLevel, windOffsetter);
        final boolean flag2 = largeDripstone2.moveBackUntilBaseIsInsideStoneAndShrinkRadiusIfNecessary(worldGenLevel, windOffsetter);
        if (flag) {
            largeDripstone.placeBlocks(worldGenLevel, randomSource, windOffsetter);
        }
        if (flag2) {
            largeDripstone2.placeBlocks(worldGenLevel, randomSource, windOffsetter);
        }
        if (SharedConstants.DEBUG_LARGE_DRIPSTONE) {
            this.placeDebugMarkers(worldGenLevel, blockPos, range, windOffsetter);
        }
        return true;
    }
    
    private static LargeDripstone makeDripstone(final BlockPos root, final boolean pointingUp, final RandomSource random, final int radius, final FloatProvider bluntnessBase, final FloatProvider scaleBase) {
        return new LargeDripstone(root, pointingUp, radius, bluntnessBase.sample(random), scaleBase.sample(random));
    }
    
    private void placeDebugMarkers(final WorldGenLevel level, final BlockPos pos, final Column.Range range, final WindOffsetter windOffsetter) {
        level.setBlock(windOffsetter.offset(pos.atY(range.ceiling() - 1)), Blocks.DIAMOND_BLOCK.defaultBlockState(), 2);
        level.setBlock(windOffsetter.offset(pos.atY(range.floor() + 1)), Blocks.GOLD_BLOCK.defaultBlockState(), 2);
        final BlockPos.MutableBlockPos mutableBlockPos = pos.atY(range.floor() + 2).mutable();
        while (mutableBlockPos.getY() < range.ceiling() - 1) {
            final BlockPos blockPos = windOffsetter.offset(mutableBlockPos);
            if (DripstoneUtils.isEmptyOrWater(level, blockPos) || level.getBlockState(blockPos).is(Blocks.DRIPSTONE_BLOCK)) {
                level.setBlock(blockPos, Blocks.CREEPER_HEAD.defaultBlockState(), 2);
            }
            mutableBlockPos.move(Direction.UP);
        }
    }
    
    static final class LargeDripstone
    {
        private BlockPos root;
        private final boolean pointingUp;
        private int radius;
        private final double bluntness;
        private final double scale;
        
        LargeDripstone(final BlockPos root, final boolean pointingUp, final int radius, final double bluntness, final double scale) {
            this.root = root;
            this.pointingUp = pointingUp;
            this.radius = radius;
            this.bluntness = bluntness;
            this.scale = scale;
        }
        
        private int getHeight() {
            return this.getHeightAtRadius(0.0f);
        }
        
        private int getMinY() {
            return this.pointingUp ? this.root.getY() : (this.root.getY() - this.getHeight());
        }
        
        private int getMaxY() {
            return this.pointingUp ? (this.root.getY() + this.getHeight()) : this.root.getY();
        }
        
        boolean moveBackUntilBaseIsInsideStoneAndShrinkRadiusIfNecessary(final WorldGenLevel level, final WindOffsetter windOffsetter) {
            while (this.radius > 1) {
                final BlockPos.MutableBlockPos mutableBlockPos = this.root.mutable();
                for (int min = Math.min(10, this.getHeight()), i = 0; i < min; ++i) {
                    if (level.getBlockState(mutableBlockPos).is(Blocks.LAVA)) {
                        return false;
                    }
                    if (DripstoneUtils.isCircleMostlyEmbeddedInStone(level, windOffsetter.offset(mutableBlockPos), this.radius)) {
                        this.root = mutableBlockPos;
                        return true;
                    }
                    mutableBlockPos.move(this.pointingUp ? Direction.DOWN : Direction.UP);
                }
                this.radius /= 2;
            }
            return false;
        }
        
        private int getHeightAtRadius(final float radius) {
            return (int)DripstoneUtils.getDripstoneHeight(radius, this.radius, this.scale, this.bluntness);
        }
        
        void placeBlocks(final WorldGenLevel level, final RandomSource random, final WindOffsetter windOffsetter) {
            for (int i = -this.radius; i <= this.radius; ++i) {
                for (int i2 = -this.radius; i2 <= this.radius; ++i2) {
                    final float squareRoot = Mth.sqrt((float)(i * i + i2 * i2));
                    if (squareRoot <= this.radius) {
                        int heightAtRadius = this.getHeightAtRadius(squareRoot);
                        if (heightAtRadius > 0) {
                            if (random.nextFloat() < 0.2) {
                                heightAtRadius *= (int)Mth.randomBetween(random, 0.8f, 1.0f);
                            }
                            final BlockPos.MutableBlockPos mutableBlockPos = this.root.offset(i, 0, i2).mutable();
                            boolean flag = false;
                            for (int i3 = this.pointingUp ? level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, mutableBlockPos.getX(), mutableBlockPos.getZ()) : Integer.MAX_VALUE, i4 = 0; i4 < heightAtRadius && mutableBlockPos.getY() < i3; ++i4) {
                                final BlockPos blockPos = windOffsetter.offset(mutableBlockPos);
                                if (DripstoneUtils.isEmptyOrWaterOrLava(level, blockPos)) {
                                    flag = true;
                                    final Block block = SharedConstants.DEBUG_LARGE_DRIPSTONE ? Blocks.GLASS : Blocks.DRIPSTONE_BLOCK;
                                    level.setBlock(blockPos, block.defaultBlockState(), 2);
                                }
                                else if (flag && level.getBlockState(blockPos).is(BlockTags.BASE_STONE_OVERWORLD)) {
                                    break;
                                }
                                mutableBlockPos.move(this.pointingUp ? Direction.UP : Direction.DOWN);
                            }
                        }
                    }
                }
            }
        }
        
        boolean isSuitableForWind(final LargeDripstoneConfiguration config) {
            return this.radius >= config.minRadiusForWind && this.bluntness >= config.minBluntnessForWind;
        }
    }
    
    static final class WindOffsetter
    {
        private final int originY;
        private final Vec3 windSpeed;
        
        WindOffsetter(final int originY, final RandomSource random, final FloatProvider magnitude) {
            this.originY = originY;
            final float f = magnitude.sample(random);
            final float f2 = Mth.randomBetween(random, 0.0f, 3.1415927f);
            this.windSpeed = new Vec3(Mth.cos(f2) * f, 0.0, Mth.sin(f2) * f);
        }
        
        private WindOffsetter() {
            this.originY = 0;
            this.windSpeed = null;
        }
        
        static WindOffsetter noWind() {
            return new WindOffsetter();
        }
        
        BlockPos offset(final BlockPos pos) {
            if (this.windSpeed == null) {
                return pos;
            }
            final int i = this.originY - pos.getY();
            final Vec3 vec3 = this.windSpeed.scale(i);
            return pos.offset(Mth.floor(vec3.x), 0, Mth.floor(vec3.z));
        }
    }
}
