// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import net.minecraft.network.codec.ByteBufCodecs;
import java.util.function.Function;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import net.minecraft.world.item.Item;
import net.minecraft.network.protocol.game.ClientboundRemoveMobEffectPacket;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;

record OminousBottleAmplifier(int value) implements ConsumableListener, TooltipProvider {
    public static final int EFFECT_DURATION = 120000;
    public static final int MIN_AMPLIFIER = 0;
    public static final int MAX_AMPLIFIER = 4;
    public static final Codec<OminousBottleAmplifier> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, OminousBottleAmplifier> STREAM_CODEC;
    
    @Override
    public void onConsume(final Level level, final LivingEntity entity, final ItemStack stack, final Consumable consumable) {
        entity.addEffect(new MobEffectInstance(MobEffects.BAD_OMEN, 120000, this.value, false, false, true));
    }
    
    @Override
    public void cancelUsingItem(final ServerPlayer player, final ItemStack stack, final List<Packet<? super ClientGamePacketListener>> collectedPackets) {
        collectedPackets.add(new ClientboundRemoveMobEffectPacket(player.getId(), MobEffects.BAD_OMEN));
    }
    
    @Override
    public void addToTooltip(final Item.TooltipContext context, final Consumer<Component> tooltipAdder, final TooltipFlag flag, final DataComponentGetter componentGetter) {
        final List<MobEffectInstance> list = List.of(new MobEffectInstance(MobEffects.BAD_OMEN, 120000, this.value, false, false, true));
        PotionContents.addPotionTooltip(list, tooltipAdder, 1.0f, context.tickRate());
    }
    
    static {
        CODEC = ExtraCodecs.intRange(0, 4).xmap((Function<? super Integer, ? extends OminousBottleAmplifier>)OminousBottleAmplifier::new, (Function<? super OminousBottleAmplifier, ? extends Integer>)OminousBottleAmplifier::value);
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT, OminousBottleAmplifier::value, OminousBottleAmplifier::new);
    }
}
