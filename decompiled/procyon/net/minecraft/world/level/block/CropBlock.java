// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.entity.monster.Ravager;
import io.papermc.paper.event.entity.EntityInsideBlockEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelReader;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import com.mojang.serialization.MapCodec;

public class CropBlock extends VegetationBlock implements BonemealableBlock
{
    public static final MapCodec<CropBlock> CODEC;
    public static final int MAX_AGE = 7;
    public static final IntegerProperty AGE;
    private static final VoxelShape[] SHAPES;
    
    public MapCodec<? extends CropBlock> codec() {
        return CropBlock.CODEC;
    }
    
    protected CropBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)this.getAgeProperty(), 0));
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return CropBlock.SHAPES[this.getAge(state)];
    }
    
    @Override
    protected boolean mayPlaceOn(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return state.is(Blocks.FARMLAND);
    }
    
    protected IntegerProperty getAgeProperty() {
        return CropBlock.AGE;
    }
    
    public int getMaxAge() {
        return 7;
    }
    
    public int getAge(final BlockState state) {
        return state.getValue((Property<Integer>)this.getAgeProperty());
    }
    
    public BlockState getStateForAge(final int age) {
        return ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue((Property<Comparable>)this.getAgeProperty(), age);
    }
    
    public final boolean isMaxAge(final BlockState state) {
        return this.getAge(state) >= this.getMaxAge();
    }
    
    @Override
    protected boolean isRandomlyTicking(final BlockState state) {
        return !this.isMaxAge(state);
    }
    
    @Override
    protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (level.getRawBrightness(pos, 0) >= 9) {
            final int age = this.getAge(state);
            if (age < this.getMaxAge()) {
                final float growthSpeed = getGrowthSpeed(this, level, pos);
                int modifier = 100;
                if (this == Blocks.BEETROOTS) {
                    modifier = level.spigotConfig.beetrootModifier;
                }
                else if (this == Blocks.CARROTS) {
                    modifier = level.spigotConfig.carrotModifier;
                }
                else if (this == Blocks.POTATOES) {
                    modifier = level.spigotConfig.potatoModifier;
                }
                else if (this == Blocks.TORCHFLOWER_CROP) {
                    modifier = level.spigotConfig.torchFlowerModifier;
                }
                else if (this == Blocks.WHEAT) {
                    modifier = level.spigotConfig.wheatModifier;
                }
                if (random.nextFloat() < modifier / (100.0 * Math.floor(25.0f / growthSpeed + 1.0f))) {
                    CraftEventFactory.handleBlockGrowEvent(level, pos, this.getStateForAge(age + 1), 2);
                }
            }
        }
    }
    
    public void growCrops(final Level level, final BlockPos pos, final BlockState state) {
        final int min = Math.min(this.getMaxAge(), this.getAge(state) + this.getBonemealAgeIncrease(level));
        CraftEventFactory.handleBlockGrowEvent(level, pos, this.getStateForAge(min), 2);
    }
    
    protected int getBonemealAgeIncrease(final Level level) {
        return Mth.nextInt(level.random, 2, 5);
    }
    
    protected static float getGrowthSpeed(final Block block, final BlockGetter level, final BlockPos pos) {
        float f = 1.0f;
        final BlockPos blockPos = pos.below();
        for (int i = -1; i <= 1; ++i) {
            for (int i2 = -1; i2 <= 1; ++i2) {
                float f2 = 0.0f;
                final BlockState blockState = level.getBlockState(blockPos.offset(i, 0, i2));
                if (blockState.is(Blocks.FARMLAND)) {
                    f2 = 1.0f;
                    if (blockState.getValue((Property<Integer>)FarmBlock.MOISTURE) > 0) {
                        f2 = 3.0f;
                    }
                }
                if (i != 0 || i2 != 0) {
                    f2 /= 4.0f;
                }
                f += f2;
            }
        }
        final BlockPos blockPos2 = pos.north();
        final BlockPos blockPos3 = pos.south();
        final BlockPos blockPos4 = pos.west();
        final BlockPos blockPos5 = pos.east();
        final boolean flag = level.getBlockState(blockPos4).is(block) || level.getBlockState(blockPos5).is(block);
        final boolean flag2 = level.getBlockState(blockPos2).is(block) || level.getBlockState(blockPos3).is(block);
        if (flag && flag2) {
            f /= 2.0f;
        }
        else {
            final boolean flag3 = level.getBlockState(blockPos4.north()).is(block) || level.getBlockState(blockPos5.north()).is(block) || level.getBlockState(blockPos5.south()).is(block) || level.getBlockState(blockPos4.south()).is(block);
            if (flag3) {
                f /= 2.0f;
            }
        }
        return f;
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        return hasSufficientLight(level, pos) && super.canSurvive(state, level, pos);
    }
    
    protected static boolean hasSufficientLight(final LevelReader level, final BlockPos pos) {
        return level.getRawBrightness(pos, 0) >= 8;
    }
    
    @Override
    protected void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier, final boolean pastEdges) {
        if (!new EntityInsideBlockEvent(entity.getBukkitEntity(), CraftBlock.at(level, pos)).callEvent()) {
            return;
        }
        if (level instanceof final ServerLevel serverLevel) {
            if (entity instanceof Ravager && CraftEventFactory.callEntityChangeBlockEvent(entity, pos, Blocks.AIR.defaultBlockState(), !serverLevel.getGameRules().get(GameRules.MOB_GRIEFING))) {
                serverLevel.destroyBlock(pos, true, entity);
            }
        }
        super.entityInside(state, level, pos, entity, effectApplier, pastEdges);
    }
    
    protected ItemLike getBaseSeedId() {
        return Items.WHEAT_SEEDS;
    }
    
    @Override
    protected ItemStack getCloneItemStack(final LevelReader level, final BlockPos pos, final BlockState state, final boolean includeData) {
        return new ItemStack(this.getBaseSeedId());
    }
    
    @Override
    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state) {
        return !this.isMaxAge(state);
    }
    
    @Override
    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state) {
        return true;
    }
    
    @Override
    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state) {
        this.growCrops(level, pos, state);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CropBlock.AGE);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(CropBlock::new);
        AGE = BlockStateProperties.AGE_7;
        SHAPES = Block.boxes(7, i -> Block.column(16.0, 0.0, 2 + i * 2));
    }
}
