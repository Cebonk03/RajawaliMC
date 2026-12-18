// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ItemLike;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.tags.BlockTags;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.core.component.DataComponents;

public class PotionItem extends Item
{
    public PotionItem(final Properties properties) {
        super(properties);
    }
    
    @Override
    public ItemStack getDefaultInstance() {
        final ItemStack itemStack = super.getDefaultInstance();
        itemStack.set(DataComponents.POTION_CONTENTS, new PotionContents(Potions.WATER));
        return itemStack;
    }
    
    @Override
    public InteractionResult useOn(final UseOnContext context) {
        final Level level = context.getLevel();
        final BlockPos clickedPos = context.getClickedPos();
        final Player player = context.getPlayer();
        final ItemStack itemInHand = context.getItemInHand();
        final PotionContents potionContents = itemInHand.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
        final BlockState blockState = level.getBlockState(clickedPos);
        if (context.getClickedFace() == Direction.DOWN || !blockState.is(BlockTags.CONVERTABLE_TO_MUD) || !potionContents.is(Potions.WATER)) {
            return InteractionResult.PASS;
        }
        if (!CraftEventFactory.callEntityChangeBlockEvent(player, clickedPos, Blocks.MUD.defaultBlockState())) {
            if (itemInHand.getCount() > 1 || player.hasInfiniteMaterials()) {
                player.containerMenu.sendAllDataToRemote();
            }
            else {
                player.containerMenu.forceHeldSlot(context.getHand());
            }
            return InteractionResult.PASS;
        }
        level.playSound(null, clickedPos, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 1.0f, 1.0f);
        player.setItemInHand(context.getHand(), ItemUtils.createFilledResult(itemInHand, player, new ItemStack(Items.GLASS_BOTTLE)));
        if (!level.isClientSide()) {
            final ServerLevel serverLevel = (ServerLevel)level;
            for (int i = 0; i < 5; ++i) {
                serverLevel.sendParticles(ParticleTypes.SPLASH, clickedPos.getX() + level.random.nextDouble(), clickedPos.getY() + 1, clickedPos.getZ() + level.random.nextDouble(), 1, 0.0, 0.0, 0.0, 1.0);
            }
        }
        level.playSound(null, clickedPos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0f, 1.0f);
        level.gameEvent(null, GameEvent.FLUID_PLACE, clickedPos);
        level.setBlockAndUpdate(clickedPos, Blocks.MUD.defaultBlockState());
        return InteractionResult.SUCCESS;
    }
    
    @Override
    public Component getName(final ItemStack stack) {
        final PotionContents potionContents = stack.get((DataComponentType<? extends PotionContents>)DataComponents.POTION_CONTENTS);
        return (potionContents != null) ? potionContents.getName(super.descriptionId + ".effect.") : super.getName(stack);
    }
}
