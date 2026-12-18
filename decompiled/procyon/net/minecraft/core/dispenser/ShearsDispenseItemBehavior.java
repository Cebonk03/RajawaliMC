// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.dispenser;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.bukkit.event.block.BlockShearEntityEvent;
import java.util.Iterator;
import java.util.List;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.entity.Shearable;
import java.util.function.Predicate;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.tags.BlockTags;
import net.minecraft.core.BlockPos;
import org.bukkit.block.Block;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.DispenserBlock;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockDispenseEvent;
import org.bukkit.util.Vector;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.item.ItemStack;

public class ShearsDispenseItemBehavior extends OptionalDispenseItemBehavior
{
    @Override
    protected ItemStack execute(final BlockSource blockSource, final ItemStack item) {
        final ServerLevel serverLevel = blockSource.level();
        final Block bukkitBlock = CraftBlock.at(serverLevel, blockSource.pos());
        final CraftItemStack craftItem = CraftItemStack.asCraftMirror(item);
        final BlockDispenseEvent event = new BlockDispenseEvent(bukkitBlock, craftItem.clone(), new Vector(0, 0, 0));
        serverLevel.getCraftServer().getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            this.setSuccess(false);
            return item;
        }
        if (!event.getItem().equals(craftItem)) {
            final ItemStack eventStack = CraftItemStack.asNMSCopy(event.getItem());
            final DispenseItemBehavior dispenseBehavior = DispenserBlock.getDispenseBehavior(blockSource, eventStack);
            if (dispenseBehavior != DispenseItemBehavior.NOOP && dispenseBehavior != this) {
                dispenseBehavior.dispense(blockSource, eventStack);
                return item;
            }
        }
        if (!serverLevel.isClientSide()) {
            final BlockPos blockPos = blockSource.pos().relative(blockSource.state().getValue(DispenserBlock.FACING));
            this.setSuccess(tryShearBeehive(serverLevel, item, blockPos) || tryShearEntity(serverLevel, blockPos, item, bukkitBlock, craftItem));
            if (this.isSuccess()) {
                item.hurtAndBreak(1, serverLevel, null, item1 -> {});
            }
        }
        return item;
    }
    
    private static boolean tryShearBeehive(final ServerLevel level, final ItemStack stack, final BlockPos pos) {
        final BlockState blockState = level.getBlockState(pos);
        if (blockState.is(BlockTags.BEEHIVES, blockStateBase -> blockStateBase.hasProperty(BeehiveBlock.HONEY_LEVEL) && blockStateBase.getBlock() instanceof BeehiveBlock)) {
            final int honeyLevelValue = blockState.getValue((Property<Integer>)BeehiveBlock.HONEY_LEVEL);
            if (honeyLevelValue >= 5) {
                level.playSound(null, pos, SoundEvents.BEEHIVE_SHEAR, SoundSource.BLOCKS, 1.0f, 1.0f);
                BeehiveBlock.dropHoneycomb(level, stack, blockState, level.getBlockEntity(pos), null, pos);
                ((BeehiveBlock)blockState.getBlock()).releaseBeesAndResetHoneyLevel(level, blockState, pos, null, BeehiveBlockEntity.BeeReleaseStatus.BEE_RELEASED);
                level.gameEvent(null, GameEvent.SHEAR, pos);
                return true;
            }
        }
        return false;
    }
    
    private static boolean tryShearEntity(final ServerLevel level, final BlockPos pos, final ItemStack stack, final Block bukkitBlock, final CraftItemStack craftItem) {
        for (final Entity entity : level.getEntitiesOfClass(Entity.class, new AABB(pos), (Predicate<? super Entity>)EntitySelector.NO_SPECTATORS)) {
            if (entity.shearOffAllLeashConnections(null)) {
                return true;
            }
            if (!(entity instanceof Shearable)) {
                continue;
            }
            final Shearable shearable = (Shearable)entity;
            if (!shearable.readyForShearing()) {
                continue;
            }
            final BlockShearEntityEvent event = CraftEventFactory.callBlockShearEntityEvent(entity, bukkitBlock, craftItem, shearable.generateDefaultDrops(level, stack));
            if (event.isCancelled()) {
                continue;
            }
            shearable.shear(level, SoundSource.BLOCKS, stack, CraftItemStack.asNMSCopy(event.getDrops()));
            level.gameEvent(null, GameEvent.SHEAR, pos);
            return true;
        }
        return false;
    }
}
