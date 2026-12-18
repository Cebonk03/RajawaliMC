// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.LevelReader;
import java.util.Iterator;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.craftbukkit.block.CraftBlockState;
import org.bukkit.event.Event;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.world.StructureGrowEvent;
import java.util.Collection;
import java.util.ArrayList;
import net.minecraft.world.level.Level;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftLocation;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import javax.annotation.Nullable;
import org.bukkit.TreeType;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import com.mojang.serialization.MapCodec;

public class SaplingBlock extends VegetationBlock implements BonemealableBlock
{
    public static final MapCodec<SaplingBlock> CODEC;
    public static final IntegerProperty STAGE;
    private static final VoxelShape SHAPE;
    protected final TreeGrower treeGrower;
    @Nullable
    public static TreeType treeType;
    public static ThreadLocal<TreeType> treeTypeLocal;
    
    public MapCodec<? extends SaplingBlock> codec() {
        return SaplingBlock.CODEC;
    }
    
    protected SaplingBlock(final TreeGrower treeGrower, final Properties properties) {
        super(properties);
        this.treeGrower = treeGrower;
        this.registerDefaultState(((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)SaplingBlock.STAGE, 0));
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SaplingBlock.SHAPE;
    }
    
    @Override
    protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (level.getMaxLocalRawBrightness(pos.above()) >= 9 && random.nextFloat() < level.spigotConfig.saplingModifier / 700.0f) {
            this.advanceTree(level, pos, state, random);
        }
    }
    
    public void advanceTree(final ServerLevel level, final BlockPos pos, final BlockState state, final RandomSource random) {
        if (state.getValue((Property<Integer>)SaplingBlock.STAGE) == 0) {
            level.setBlock(pos, ((StateHolder<O, BlockState>)state).cycle((Property<Comparable>)SaplingBlock.STAGE), 260);
        }
        else if (level.captureTreeGeneration) {
            this.treeGrower.growTree(level, level.getChunkSource().getGenerator(), pos, state, random);
        }
        else {
            level.captureTreeGeneration = true;
            this.treeGrower.growTree(level, level.getChunkSource().getGenerator(), pos, state, random);
            level.captureTreeGeneration = false;
            if (!level.capturedBlockStates.isEmpty()) {
                final TreeType treeType = UniverseConfig.enableParallelWorldTicking ? SaplingBlock.treeTypeLocal.get() : SaplingBlock.treeType;
                if (UniverseConfig.enableParallelWorldTicking) {
                    SaplingBlock.treeTypeLocal.set(null);
                }
                else {
                    SaplingBlock.treeType = null;
                }
                final Location location = CraftLocation.toBukkit(pos, level);
                final List<org.bukkit.block.BlockState> blocks = new ArrayList<org.bukkit.block.BlockState>(level.capturedBlockStates.values());
                level.capturedBlockStates.clear();
                StructureGrowEvent event = null;
                if (treeType != null) {
                    event = new StructureGrowEvent(location, treeType, false, null, blocks);
                    Bukkit.getPluginManager().callEvent(event);
                }
                if (event == null || !event.isCancelled()) {
                    for (final org.bukkit.block.BlockState blockstate : blocks) {
                        final CraftBlockState craftBlockState = (CraftBlockState)blockstate;
                        craftBlockState.place(craftBlockState.getFlags());
                        level.checkCapturedTreeStateForObserverNotify(pos, craftBlockState);
                    }
                }
            }
        }
    }
    
    @Override
    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state) {
        return true;
    }
    
    @Override
    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state) {
        return level.random.nextFloat() < 0.45;
    }
    
    @Override
    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state) {
        this.advanceTree(level, pos, state, random);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SaplingBlock.STAGE);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(TreeGrower.CODEC.fieldOf("tree").forGetter(saplingBlock -> saplingBlock.treeGrower), BlockBehaviour.propertiesCodec()).apply(instance, SaplingBlock::new));
        STAGE = BlockStateProperties.STAGE;
        SHAPE = Block.column(12.0, 0.0, 12.0);
        SaplingBlock.treeTypeLocal = new ThreadLocal<TreeType>();
    }
}
