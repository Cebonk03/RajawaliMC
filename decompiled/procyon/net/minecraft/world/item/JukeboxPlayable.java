// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import java.util.function.Function;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.stats.Stats;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Style;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.world.item.component.TooltipProvider;

record JukeboxPlayable(EitherHolder<JukeboxSong> song) implements TooltipProvider {
    public static final Codec<JukeboxPlayable> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, JukeboxPlayable> STREAM_CODEC;
    
    @Override
    public void addToTooltip(final Item.TooltipContext context, final Consumer<Component> tooltipAdder, final TooltipFlag flag, final DataComponentGetter componentGetter) {
        final HolderLookup.Provider provider = context.registries();
        if (provider != null) {
            this.song.unwrap(provider).ifPresent(holder -> {
                final Component component = ComponentUtils.mergeStyles(holder.value().description(), Style.EMPTY.withColor(ChatFormatting.GRAY));
                tooltipAdder.accept(component);
            });
        }
    }
    
    public static InteractionResult tryInsertIntoJukebox(final Level level, final BlockPos pos, final ItemStack stack, final Player player) {
        final JukeboxPlayable jukeboxPlayable = stack.get((DataComponentType<? extends JukeboxPlayable>)DataComponents.JUKEBOX_PLAYABLE);
        if (jukeboxPlayable == null) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        final BlockState blockState = level.getBlockState(pos);
        if (blockState.is(Blocks.JUKEBOX) && !blockState.getValue((Property<Boolean>)JukeboxBlock.HAS_RECORD)) {
            if (!level.isClientSide()) {
                final ItemStack itemStack = stack.consumeAndReturn(1, player);
                final BlockEntity blockEntity = level.getBlockEntity(pos);
                if (blockEntity instanceof final JukeboxBlockEntity jukeboxBlockEntity) {
                    jukeboxBlockEntity.setTheItem(itemStack);
                    level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, blockState));
                }
                player.awardStat(Stats.PLAY_RECORD);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }
    
    static {
        CODEC = EitherHolder.codec(Registries.JUKEBOX_SONG, JukeboxSong.CODEC).xmap((Function<? super EitherHolder<JukeboxSong>, ? extends JukeboxPlayable>)JukeboxPlayable::new, (Function<? super JukeboxPlayable, ? extends EitherHolder<JukeboxSong>>)JukeboxPlayable::song);
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, EitherHolder<JukeboxSong>>)EitherHolder.streamCodec(Registries.JUKEBOX_SONG, JukeboxSong.STREAM_CODEC), JukeboxPlayable::song, JukeboxPlayable::new);
    }
}
