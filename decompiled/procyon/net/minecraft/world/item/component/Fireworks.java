// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import net.minecraft.network.codec.ByteBufCodecs;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import net.minecraft.world.item.Item;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import java.util.List;

record Fireworks(int flightDuration, List<FireworkExplosion> explosions) implements TooltipProvider {
    public static final int MAX_EXPLOSIONS = 256;
    public static final Codec<Fireworks> CODEC;
    public static final StreamCodec<ByteBuf, Fireworks> STREAM_CODEC;
    
    public Fireworks {
        if (explosions.size() > 256) {
            throw new IllegalArgumentException("Got " + explosions.size() + " explosions, but maximum is 256");
        }
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (this != obj) {
            if (obj instanceof final Fireworks fireworks) {
                if (this.flightDuration == fireworks.flightDuration && this.explosions.equals(fireworks.explosions)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    public int hashCode() {
        return this.flightDuration * 31 + this.explosions.hashCode();
    }
    
    @Override
    public void addToTooltip(final Item.TooltipContext context, final Consumer<Component> tooltipAdder, final TooltipFlag flag, final DataComponentGetter componentGetter) {
        if (this.flightDuration > 0) {
            tooltipAdder.accept(Component.translatable("item.minecraft.firework_rocket.flight").append(CommonComponents.SPACE).append(String.valueOf(this.flightDuration)).withStyle(ChatFormatting.GRAY));
        }
        FireworkExplosion fireworkExplosion = null;
        int i = 0;
        for (final FireworkExplosion fireworkExplosion2 : this.explosions) {
            if (fireworkExplosion == null) {
                fireworkExplosion = fireworkExplosion2;
                i = 1;
            }
            else if (fireworkExplosion.equals(fireworkExplosion2)) {
                ++i;
            }
            else {
                addExplosionTooltip(tooltipAdder, fireworkExplosion, i);
                fireworkExplosion = fireworkExplosion2;
                i = 1;
            }
        }
        if (fireworkExplosion != null) {
            addExplosionTooltip(tooltipAdder, fireworkExplosion, i);
        }
    }
    
    private static void addExplosionTooltip(final Consumer<Component> tooltipAdder, final FireworkExplosion explosion, final int count) {
        final Component name = explosion.shape().getName();
        if (count == 1) {
            tooltipAdder.accept(Component.translatable("item.minecraft.firework_rocket.single_star", name).withStyle(ChatFormatting.GRAY));
        }
        else {
            tooltipAdder.accept(Component.translatable("item.minecraft.firework_rocket.multiple_stars", count, name).withStyle(ChatFormatting.GRAY));
        }
        explosion.addAdditionalTooltip(component -> tooltipAdder.accept(Component.literal("  ").append(component)));
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(ExtraCodecs.UNSIGNED_BYTE.optionalFieldOf("flight_duration", 0).forGetter(Fireworks::flightDuration), FireworkExplosion.CODEC.sizeLimitedListOf(256).optionalFieldOf("explosions", List.of()).forGetter(Fireworks::explosions)).apply(instance, Fireworks::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, Integer>)ByteBufCodecs.VAR_INT, Fireworks::flightDuration, (StreamCodec<? super ByteBuf, List>)FireworkExplosion.STREAM_CODEC.apply((StreamCodec.CodecOperation<ByteBuf, FireworkExplosion, T2>)ByteBufCodecs.list(256)), Fireworks::explosions, Fireworks::new);
    }
}
