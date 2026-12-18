// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.WorldGenLevel;
import org.bukkit.TreeType;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import java.util.Optional;
import net.minecraft.world.level.LevelReader;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.mojang.serialization.MapCodec;

public class FungusBlock extends VegetationBlock implements BonemealableBlock
{
    public static final MapCodec<FungusBlock> CODEC;
    private static final double BONEMEAL_SUCCESS_PROBABILITY = 0.4;
    private static final VoxelShape SHAPE;
    private final Block requiredBlock;
    private final ResourceKey<ConfiguredFeature<?, ?>> feature;
    
    public MapCodec<FungusBlock> codec() {
        return FungusBlock.CODEC;
    }
    
    protected FungusBlock(final ResourceKey<ConfiguredFeature<?, ?>> feature, final Block requiredBlock, final Properties properties) {
        super(properties);
        this.feature = feature;
        this.requiredBlock = requiredBlock;
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return FungusBlock.SHAPE;
    }
    
    @Override
    protected boolean mayPlaceOn(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return state.is(BlockTags.NYLIUM) || state.is(Blocks.MYCELIUM) || state.is(Blocks.SOUL_SOIL) || super.mayPlaceOn(state, level, pos);
    }
    
    private Optional<? extends Holder<ConfiguredFeature<?, ?>>> getFeature(final LevelReader level) {
        return level.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.CONFIGURED_FEATURE).get(this.feature);
    }
    
    @Override
    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state) {
        final BlockState blockState = level.getBlockState(pos.below());
        return blockState.is(this.requiredBlock);
    }
    
    @Override
    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state) {
        return random.nextFloat() < 0.4;
    }
    
    @Override
    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state) {
        this.getFeature(level).map(value -> {
            if (this == Blocks.WARPED_FUNGUS) {
                if (UniverseConfig.enableParallelWorldTicking) {
                    SaplingBlock.treeTypeLocal.set(TreeType.WARPED_FUNGUS);
                }
                else {
                    SaplingBlock.treeType = TreeType.WARPED_FUNGUS;
                }
            }
            else if (this == Blocks.CRIMSON_FUNGUS) {
                if (UniverseConfig.enableParallelWorldTicking) {
                    SaplingBlock.treeTypeLocal.set(TreeType.CRIMSON_FUNGUS);
                }
                else {
                    SaplingBlock.treeType = TreeType.CRIMSON_FUNGUS;
                }
            }
            return value;
        }).ifPresent(holder -> holder.value().place(level, level.getChunkSource().getGenerator(), random, pos));
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ResourceKey.codec((ResourceKey<? extends Registry<Object>>)Registries.CONFIGURED_FEATURE).fieldOf("feature").forGetter(fungusBlock -> fungusBlock.feature), BuiltInRegistries.BLOCK.byNameCodec().fieldOf("grows_on").forGetter(fungusBlock -> fungusBlock.requiredBlock), BlockBehaviour.propertiesCodec()).apply(instance, FungusBlock::new));
        SHAPE = Block.column(8.0, 0.0, 9.0);
    }
}
