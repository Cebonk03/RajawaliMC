/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.universeprojects.config.UniverseConfig;
import java.util.ArrayList;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.TreeType;
import org.bukkit.craftbukkit.block.CraftBlockState;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.event.world.StructureGrowEvent;

public class SaplingBlock
extends VegetationBlock
implements BonemealableBlock {
    public static final MapCodec<SaplingBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(((MapCodec)TreeGrower.CODEC.fieldOf("tree")).forGetter(saplingBlock -> saplingBlock.treeGrower), SaplingBlock.propertiesCodec()).apply((Applicative<SaplingBlock, ?>)instance, SaplingBlock::new));
    public static final IntegerProperty STAGE = BlockStateProperties.STAGE;
    private static final VoxelShape SHAPE = Block.column(12.0, 0.0, 12.0);
    protected final TreeGrower treeGrower;
    @Nullable
    public static TreeType treeType;
    public static ThreadLocal<TreeType> treeTypeLocal;
    private static transient /* synthetic */ String zpegqaJcDS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public MapCodec<? extends SaplingBlock> codec() {
        return CODEC;
    }

    protected SaplingBlock(TreeGrower treeGrower, BlockBehaviour.Properties properties) {
        super(properties);
        this.treeGrower = treeGrower;
        this.registerDefaultState((BlockState)this.stateDefinition.any().setValue(STAGE, 0));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getMaxLocalRawBrightness(pos.above()) >= 9 && random.nextFloat() < (float)level.spigotConfig.saplingModifier / 700.0f) {
            this.advanceTree(level, pos, state, random);
        }
    }

    public void advanceTree(ServerLevel level, BlockPos pos, BlockState state, RandomSource random) {
        if (state.getValue(STAGE) == 0) {
            level.setBlock(pos, (BlockState)state.cycle(STAGE), 260);
        } else if (level.captureTreeGeneration) {
            this.treeGrower.growTree(level, level.getChunkSource().getGenerator(), pos, state, random);
        } else {
            level.captureTreeGeneration = true;
            this.treeGrower.growTree(level, level.getChunkSource().getGenerator(), pos, state, random);
            level.captureTreeGeneration = false;
            if (!level.capturedBlockStates.isEmpty()) {
                TreeType treeType;
                TreeType treeType2 = treeType = UniverseConfig.enableParallelWorldTicking ? treeTypeLocal.get() : SaplingBlock.treeType;
                if (UniverseConfig.enableParallelWorldTicking) {
                    treeTypeLocal.set(null);
                } else {
                    SaplingBlock.treeType = null;
                }
                Location location = CraftLocation.toBukkit((Vec3i)pos, (Level)level);
                ArrayList<org.bukkit.block.BlockState> blocks = new ArrayList<org.bukkit.block.BlockState>(level.capturedBlockStates.values());
                level.capturedBlockStates.clear();
                StructureGrowEvent event = null;
                if (treeType != null) {
                    event = new StructureGrowEvent(location, treeType, false, null, blocks);
                    Bukkit.getPluginManager().callEvent(event);
                }
                if (event == null || !event.isCancelled()) {
                    for (org.bukkit.block.BlockState blockstate : blocks) {
                        CraftBlockState craftBlockState = (CraftBlockState)blockstate;
                        craftBlockState.place(craftBlockState.getFlags());
                        level.checkCapturedTreeStateForObserverNotify(pos, craftBlockState);
                    }
                }
            }
        }
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return (double)level.random.nextFloat() < 0.45;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        this.advanceTree(level, pos, state, random);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STAGE);
    }

    static {
        treeTypeLocal = new ThreadLocal();
    }
}

