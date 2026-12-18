// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import java.util.Iterator;
import java.util.List;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.item.ItemEntity;
import io.papermc.paper.event.block.PlayerShearBlockEvent;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import java.util.ArrayList;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Items;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class PumpkinBlock extends Block
{
    public static final MapCodec<PumpkinBlock> CODEC;
    
    public MapCodec<PumpkinBlock> codec() {
        return PumpkinBlock.CODEC;
    }
    
    protected PumpkinBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
        if (!stack.is(Items.SHEARS)) {
            return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
        }
        if (!(level instanceof ServerLevel)) {
            return InteractionResult.SUCCESS;
        }
        final ServerLevel serverLevel = (ServerLevel)level;
        final Direction direction = hitResult.getDirection();
        final Direction direction2 = (direction.getAxis() == Direction.Axis.Y) ? player.getDirection().getOpposite() : direction;
        final List<org.bukkit.inventory.ItemStack> drops = new ArrayList<org.bukkit.inventory.ItemStack>();
        org.bukkit.inventory.ItemStack itemStack = null;
        Block.dropFromBlockInteractLootTable(serverLevel, BuiltInLootTables.CARVE_PUMPKIN, state, level.getBlockEntity(pos), stack, player, (serverLevel1, itemStack) -> drops.add(CraftItemStack.asCraftMirror(itemStack)));
        final PlayerShearBlockEvent event = new PlayerShearBlockEvent((org.bukkit.entity.Player)player.getBukkitEntity(), CraftBlock.at(level, pos), CraftItemStack.asCraftMirror(stack), CraftEquipmentSlot.getHand(hand), drops);
        if (!event.callEvent()) {
            return InteractionResult.PASS;
        }
        final Iterator<org.bukkit.inventory.ItemStack> iterator = event.getDrops().iterator();
        while (iterator.hasNext()) {
            itemStack = iterator.next();
            final ItemEntity itemEntity = new ItemEntity(level, pos.getX() + 0.5 + direction2.getStepX() * 0.65, pos.getY() + 0.1, pos.getZ() + 0.5 + direction2.getStepZ() * 0.65, CraftItemStack.asNMSCopy(itemStack));
            itemEntity.setDeltaMovement(0.05 * direction2.getStepX() + level.random.nextDouble() * 0.02, 0.05, 0.05 * direction2.getStepZ() + level.random.nextDouble() * 0.02);
            level.addFreshEntity(itemEntity);
        }
        level.playSound(null, pos, SoundEvents.PUMPKIN_CARVE, SoundSource.BLOCKS, 1.0f, 1.0f);
        level.setBlock(pos, ((StateHolder<O, BlockState>)Blocks.CARVED_PUMPKIN.defaultBlockState()).setValue(CarvedPumpkinBlock.FACING, direction2), 11);
        stack.hurtAndBreak(1, player, hand.asEquipmentSlot());
        level.gameEvent(player, GameEvent.SHEAR, pos);
        player.awardStat(Stats.ITEM_USED.get(Items.SHEARS));
        return InteractionResult.SUCCESS;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(PumpkinBlock::new);
    }
}
