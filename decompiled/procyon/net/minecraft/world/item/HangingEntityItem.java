// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.ChatFormatting;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import java.util.function.Consumer;
import net.minecraft.world.item.component.TooltipDisplay;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Block;
import java.util.Optional;
import net.minecraft.world.level.Level;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.gameevent.GameEvent;
import org.bukkit.event.Event;
import org.bukkit.event.hanging.HangingPlaceEvent;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.entity.Hanging;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.entity.Player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.GlowItemFrame;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.decoration.painting.Painting;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.network.chat.Component;

public class HangingEntityItem extends Item
{
    private static final Component TOOLTIP_RANDOM_VARIANT;
    private final EntityType<? extends HangingEntity> type;
    
    public HangingEntityItem(final EntityType<? extends HangingEntity> type, final Properties properties) {
        super(properties);
        this.type = type;
    }
    
    @Override
    public InteractionResult useOn(final UseOnContext context) {
        final BlockPos clickedPos = context.getClickedPos();
        final Direction clickedFace = context.getClickedFace();
        final BlockPos blockPos = clickedPos.relative(clickedFace);
        final net.minecraft.world.entity.player.Player player = context.getPlayer();
        final ItemStack itemInHand = context.getItemInHand();
        if (player != null && !this.mayPlace(player, clickedFace, itemInHand, blockPos)) {
            return InteractionResult.FAIL;
        }
        final Level level = context.getLevel();
        HangingEntity hangingEntity;
        if (this.type == EntityType.PAINTING) {
            final Optional<Painting> optional = Painting.create(level, blockPos, clickedFace);
            if (optional.isEmpty()) {
                return InteractionResult.CONSUME;
            }
            hangingEntity = optional.get();
        }
        else if (this.type == EntityType.ITEM_FRAME) {
            hangingEntity = new ItemFrame(level, blockPos, clickedFace);
        }
        else {
            if (this.type != EntityType.GLOW_ITEM_FRAME) {
                return InteractionResult.SUCCESS;
            }
            hangingEntity = new GlowItemFrame(level, blockPos, clickedFace);
        }
        EntityType.createDefaultStackConfig(level, itemInHand, player).accept(hangingEntity);
        if (hangingEntity.survives()) {
            if (!level.isClientSide()) {
                final Player bukkitPlayer = (player == null) ? null : ((Player)player.getBukkitEntity());
                final Block blockClicked = CraftBlock.at(level, blockPos);
                final BlockFace blockFace = CraftBlock.notchToBlockFace(clickedFace);
                final EquipmentSlot hand = CraftEquipmentSlot.getHand(context.getHand());
                final HangingPlaceEvent event = new HangingPlaceEvent((Hanging)hangingEntity.getBukkitEntity(), bukkitPlayer, blockClicked, blockFace, hand, CraftItemStack.asBukkitCopy(itemInHand));
                level.getCraftServer().getPluginManager().callEvent(event);
                if (event.isCancelled()) {
                    if (player != null) {
                        player.containerMenu.sendAllDataToRemote();
                    }
                    return InteractionResult.FAIL;
                }
                hangingEntity.playPlacementSound();
                level.gameEvent(player, GameEvent.ENTITY_PLACE, hangingEntity.position());
                level.addFreshEntity(hangingEntity);
            }
            itemInHand.shrink(1);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.CONSUME;
    }
    
    protected boolean mayPlace(final net.minecraft.world.entity.player.Player player, final Direction direction, final ItemStack hangingEntityStack, final BlockPos pos) {
        return !direction.getAxis().isVertical() && player.mayUseItemAt(pos, direction, hangingEntityStack);
    }
    
    @Override
    public void appendHoverText(final ItemStack stack, final TooltipContext context, final TooltipDisplay tooltipDisplay, final Consumer<Component> tooltipAdder, final TooltipFlag flag) {
        if (this.type == EntityType.PAINTING && tooltipDisplay.shows(DataComponents.PAINTING_VARIANT)) {
            final Holder<PaintingVariant> holder = stack.get((DataComponentType<? extends Holder<PaintingVariant>>)DataComponents.PAINTING_VARIANT);
            if (holder != null) {
                holder.value().title().ifPresent(tooltipAdder);
                holder.value().author().ifPresent(tooltipAdder);
                tooltipAdder.accept(Component.translatable("painting.dimensions", holder.value().width(), holder.value().height()));
            }
            else if (flag.isCreative()) {
                tooltipAdder.accept(HangingEntityItem.TOOLTIP_RANDOM_VARIANT);
            }
        }
    }
    
    static {
        TOOLTIP_RANDOM_VARIANT = Component.translatable("painting.random").withStyle(ChatFormatting.GRAY);
    }
}
