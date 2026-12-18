// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.entity.LivingEntity;
import java.util.Optional;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.component.InstrumentComponent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.ItemLike;
import net.minecraft.core.Holder;

public class InstrumentItem extends Item
{
    public InstrumentItem(final Properties properties) {
        super(properties);
    }
    
    public static ItemStack create(final Item item, final Holder<Instrument> instrument) {
        final ItemStack itemStack = new ItemStack(item);
        itemStack.set(DataComponents.INSTRUMENT, new InstrumentComponent(instrument));
        return itemStack;
    }
    
    @Override
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        final Optional<? extends Holder<Instrument>> instrument = this.getInstrument(itemInHand, player.registryAccess());
        if (instrument.isPresent()) {
            final Instrument instrument2 = ((Holder)instrument.get()).value();
            player.startUsingItem(hand);
            play(level, player, instrument2);
            player.getCooldowns().addCooldown(itemInHand, Mth.floor(instrument2.useDuration() * 20.0f));
            player.awardStat(Stats.ITEM_USED.get(this));
            return InteractionResult.CONSUME;
        }
        return InteractionResult.FAIL;
    }
    
    @Override
    public int getUseDuration(final ItemStack stack, final LivingEntity entity) {
        final Optional<Holder<Instrument>> instrument = this.getInstrument(stack, entity.registryAccess());
        return instrument.map(holder -> Mth.floor(holder.value().useDuration() * 20.0f)).orElse(0);
    }
    
    private Optional<Holder<Instrument>> getInstrument(final ItemStack stack, final HolderLookup.Provider registries) {
        final InstrumentComponent instrumentComponent = stack.get((DataComponentType<? extends InstrumentComponent>)DataComponents.INSTRUMENT);
        return (instrumentComponent != null) ? instrumentComponent.unwrap(registries) : Optional.empty();
    }
    
    @Override
    public ItemUseAnimation getUseAnimation(final ItemStack stack) {
        return ItemUseAnimation.TOOT_HORN;
    }
    
    private static void play(final Level level, final Player player, final Instrument instrument) {
        final SoundEvent soundEvent = instrument.soundEvent().value();
        final float f = instrument.range() / 16.0f;
        level.playSound(player, player, soundEvent, SoundSource.RECORDS, f, 1.0f);
        level.gameEvent(GameEvent.INSTRUMENT_PLAY, player.position(), GameEvent.Context.of(player));
    }
}
