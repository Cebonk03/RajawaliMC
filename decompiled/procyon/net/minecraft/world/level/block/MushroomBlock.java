// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.Level;
import java.util.Optional;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.core.Holder;
import org.bukkit.TreeType;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import java.util.Iterator;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.LevelReader;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.mojang.serialization.MapCodec;

public class MushroomBlock extends VegetationBlock implements BonemealableBlock
{
    public static final MapCodec<MushroomBlock> CODEC;
    private static final VoxelShape SHAPE;
    private final ResourceKey<ConfiguredFeature<?, ?>> feature;
    
    public MapCodec<MushroomBlock> codec() {
        return MushroomBlock.CODEC;
    }
    
    public MushroomBlock(final ResourceKey<ConfiguredFeature<?, ?>> feature, final Properties properties) {
        super(properties);
        this.feature = feature;
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return MushroomBlock.SHAPE;
    }
    
    @Override
    protected void randomTick(final BlockState state, final ServerLevel level, BlockPos pos, final RandomSource random) {
        if (random.nextFloat() < level.spigotConfig.mushroomModifier / 2500.0f) {
            int i = 5;
            final int i2 = 4;
            for (final BlockPos blockPos : BlockPos.betweenClosed(pos.offset(-4, -1, -4), pos.offset(4, 1, 4))) {
                if (level.getBlockState(blockPos).is(this) && --i <= 0) {
                    return;
                }
            }
            BlockPos blockPos2 = pos.offset(random.nextInt(3) - 1, random.nextInt(2) - random.nextInt(2), random.nextInt(3) - 1);
            final BlockPos sourcePos = pos;
            for (int i3 = 0; i3 < 4; ++i3) {
                if (level.isEmptyBlock(blockPos2) && state.canSurvive(level, blockPos2)) {
                    pos = blockPos2;
                }
                blockPos2 = pos.offset(random.nextInt(3) - 1, random.nextInt(2) - random.nextInt(2), random.nextInt(3) - 1);
            }
            if (level.isEmptyBlock(blockPos2) && state.canSurvive(level, blockPos2)) {
                CraftEventFactory.handleBlockSpreadEvent(level, sourcePos, blockPos2, state, 2);
            }
        }
    }
    
    @Override
    protected boolean mayPlaceOn(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return state.isSolidRender();
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        final BlockPos blockPos = pos.below();
        final BlockState blockState = level.getBlockState(blockPos);
        return blockState.is(BlockTags.MUSHROOM_GROW_BLOCK) || (level.getRawBrightness(pos, 0) < 13 && this.mayPlaceOn(blockState, level, blockPos));
    }
    
    public boolean growMushroom(final ServerLevel level, final BlockPos pos, final BlockState state, final RandomSource random) {
        final Optional<? extends Holder<ConfiguredFeature<?, ?>>> optional = level.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.CONFIGURED_FEATURE).get(this.feature);
        if (optional.isEmpty()) {
            return false;
        }
        level.removeBlock(pos, false);
        if (UniverseConfig.enableParallelWorldTicking) {
            SaplingBlock.treeTypeLocal.set((this == Blocks.BROWN_MUSHROOM) ? TreeType.BROWN_MUSHROOM : TreeType.RED_MUSHROOM);
        }
        else {
            SaplingBlock.treeType = ((this == Blocks.BROWN_MUSHROOM) ? TreeType.BROWN_MUSHROOM : TreeType.RED_MUSHROOM);
        }
        if (((Holder)optional.get()).value().place(level, level.getChunkSource().getGenerator(), random, pos)) {
            return true;
        }
        level.setBlock(pos, state, 3);
        return false;
    }
    
    @Override
    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state) {
        return true;
    }
    
    @Override
    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state) {
        return random.nextFloat() < 0.4;
    }
    
    @Override
    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state) {
        this.growMushroom(level, pos, state, random);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ResourceKey.codec((ResourceKey<? extends Registry<Object>>)Registries.CONFIGURED_FEATURE).fieldOf("feature").forGetter(mushroomBlock -> mushroomBlock.feature), BlockBehaviour.propertiesCodec()).apply(instance, MushroomBlock::new));
        SHAPE = Block.column(6.0, 0.0, 6.0);
    }
}
