// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import com.google.common.collect.Maps;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import net.minecraft.world.level.block.state.properties.Property;
import java.util.function.Supplier;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.Entity;
import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Map;
import com.mojang.serialization.MapCodec;

public class InfestedBlock extends Block
{
    public static final MapCodec<InfestedBlock> CODEC;
    private final Block hostBlock;
    private static final Map<Block, Block> BLOCK_BY_HOST_BLOCK;
    private static final Map<BlockState, BlockState> HOST_TO_INFESTED_STATES;
    private static final Map<BlockState, BlockState> INFESTED_TO_HOST_STATES;
    
    public MapCodec<? extends InfestedBlock> codec() {
        return InfestedBlock.CODEC;
    }
    
    public InfestedBlock(final Block hostBlock, final Properties properties) {
        super(properties.destroyTime(hostBlock.defaultDestroyTime() / 2.0f).explosionResistance(0.75f));
        this.hostBlock = hostBlock;
        InfestedBlock.BLOCK_BY_HOST_BLOCK.put(hostBlock, this);
    }
    
    public Block getHostBlock() {
        return this.hostBlock;
    }
    
    public static boolean isCompatibleHostBlock(final BlockState state) {
        return InfestedBlock.BLOCK_BY_HOST_BLOCK.containsKey(state.getBlock());
    }
    
    private void spawnInfestation(final ServerLevel level, final BlockPos pos) {
        final Silverfish silverfish = EntityType.SILVERFISH.create(level, EntitySpawnReason.TRIGGERED);
        if (silverfish != null) {
            silverfish.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0f, 0.0f);
            level.addFreshEntity(silverfish, CreatureSpawnEvent.SpawnReason.SILVERFISH_BLOCK);
            silverfish.spawnAnim();
        }
    }
    
    @Override
    protected void spawnAfterBreak(final BlockState state, final ServerLevel level, final BlockPos pos, final ItemStack stack, final boolean dropExperience) {
        super.spawnAfterBreak(state, level, pos, stack, dropExperience);
        if (level.getGameRules().get(GameRules.BLOCK_DROPS) && !EnchantmentHelper.hasTag(stack, EnchantmentTags.PREVENTS_INFESTED_SPAWNS)) {
            this.spawnInfestation(level, pos);
        }
    }
    
    public static BlockState infestedStateByHost(final BlockState host) {
        return getNewStateWithProperties(InfestedBlock.HOST_TO_INFESTED_STATES, host, () -> InfestedBlock.BLOCK_BY_HOST_BLOCK.get(host.getBlock()).defaultBlockState());
    }
    
    public BlockState hostStateByInfested(final BlockState infested) {
        return getNewStateWithProperties(InfestedBlock.INFESTED_TO_HOST_STATES, infested, () -> this.getHostBlock().defaultBlockState());
    }
    
    private static BlockState getNewStateWithProperties(final Map<BlockState, BlockState> stateMap, final BlockState state, final Supplier<BlockState> supplier) {
        return stateMap.computeIfAbsent(state, blockState -> {
            BlockState blockState2 = supplier.get();
            blockState.getProperties().iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final Property property = iterator.next();
                blockState2 = (blockState2.hasProperty(property) ? ((StateHolder<O, BlockState>)blockState2).setValue((Property<Comparable>)property, (Comparable)blockState.getValue((Property<V>)property)) : blockState2);
            }
            return blockState2;
        });
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(BuiltInRegistries.BLOCK.byNameCodec().fieldOf("host").forGetter(InfestedBlock::getHostBlock), BlockBehaviour.propertiesCodec()).apply(instance, InfestedBlock::new));
        BLOCK_BY_HOST_BLOCK = Maps.newIdentityHashMap();
        HOST_TO_INFESTED_STATES = Maps.newIdentityHashMap();
        INFESTED_TO_HOST_STATES = Maps.newIdentityHashMap();
    }
}
