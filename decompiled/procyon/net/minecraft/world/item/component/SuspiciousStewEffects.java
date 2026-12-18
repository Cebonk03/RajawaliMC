// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.core.Holder;
import net.minecraft.network.codec.ByteBufCodecs;
import java.util.function.Function;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.effect.MobEffectInstance;
import java.util.ArrayList;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import net.minecraft.world.item.Item;
import net.minecraft.network.protocol.game.ClientboundRemoveMobEffectPacket;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.level.ServerPlayer;
import java.util.Iterator;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.util.Util;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import java.util.List;

record SuspiciousStewEffects(List<Entry> effects) implements ConsumableListener, TooltipProvider {
    public static final SuspiciousStewEffects EMPTY;
    public static final int DEFAULT_DURATION = 160;
    public static final Codec<SuspiciousStewEffects> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, SuspiciousStewEffects> STREAM_CODEC;
    
    public SuspiciousStewEffects withEffectAdded(final Entry entry) {
        return new SuspiciousStewEffects(Util.copyAndAdd(this.effects, entry));
    }
    
    @Override
    public void onConsume(final Level level, final LivingEntity entity, final ItemStack stack, final Consumable consumable) {
        for (final Entry entry : this.effects) {
            entity.addEffect(entry.createEffectInstance());
        }
    }
    
    @Override
    public void cancelUsingItem(final ServerPlayer player, final ItemStack stack, final List<Packet<? super ClientGamePacketListener>> collectedPackets) {
        for (final Entry entry : this.effects) {
            collectedPackets.add(new ClientboundRemoveMobEffectPacket(player.getId(), entry.effect()));
        }
    }
    
    @Override
    public void addToTooltip(final Item.TooltipContext context, final Consumer<Component> tooltipAdder, final TooltipFlag flag, final DataComponentGetter componentGetter) {
        if (flag.isCreative()) {
            final List<MobEffectInstance> list = new ArrayList<MobEffectInstance>();
            for (final Entry entry : this.effects) {
                list.add(entry.createEffectInstance());
            }
            PotionContents.addPotionTooltip(list, tooltipAdder, 1.0f, context.tickRate());
        }
    }
    
    static {
        EMPTY = new SuspiciousStewEffects(List.of());
        CODEC = Entry.CODEC.listOf().xmap((Function<? super List<Entry>, ? extends SuspiciousStewEffects>)SuspiciousStewEffects::new, (Function<? super SuspiciousStewEffects, ? extends List<Entry>>)SuspiciousStewEffects::effects);
        STREAM_CODEC = Entry.STREAM_CODEC.apply(ByteBufCodecs.list()).map((Function<? super List<Entry>, ? extends SuspiciousStewEffects>)SuspiciousStewEffects::new, (Function<? super SuspiciousStewEffects, ? extends List<Entry>>)SuspiciousStewEffects::effects);
    }
    
    record Entry(Holder<MobEffect> effect, int duration) {
        public static final Codec<Entry> CODEC;
        public static final StreamCodec<RegistryFriendlyByteBuf, Entry> STREAM_CODEC;
        
        public MobEffectInstance createEffectInstance() {
            return new MobEffectInstance(this.effect, this.duration);
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(MobEffect.CODEC.fieldOf("id").forGetter(Entry::effect), Codec.INT.lenientOptionalFieldOf("duration", 160).forGetter(Entry::duration)).apply(instance, Entry::new));
            STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Holder<MobEffect>>)MobEffect.STREAM_CODEC, Entry::effect, (StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT, Entry::duration, Entry::new);
        }
    }
}
