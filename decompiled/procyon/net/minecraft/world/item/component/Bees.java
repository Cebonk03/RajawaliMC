// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import net.minecraft.network.codec.ByteBufCodecs;
import java.util.function.Function;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import net.minecraft.world.item.Item;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import java.util.List;

record Bees(List<BeehiveBlockEntity.Occupant> bees) implements TooltipProvider {
    public static final Codec<Bees> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, Bees> STREAM_CODEC;
    public static final Bees EMPTY;
    
    @Override
    public void addToTooltip(final Item.TooltipContext context, final Consumer<Component> tooltipAdder, final TooltipFlag flag, final DataComponentGetter componentGetter) {
        tooltipAdder.accept(Component.translatable("container.beehive.bees", this.bees.size(), 3).withStyle(ChatFormatting.GRAY));
    }
    
    static {
        CODEC = BeehiveBlockEntity.Occupant.LIST_CODEC.xmap((Function<? super List<BeehiveBlockEntity.Occupant>, ? extends Bees>)Bees::new, (Function<? super Bees, ? extends List<BeehiveBlockEntity.Occupant>>)Bees::bees);
        STREAM_CODEC = BeehiveBlockEntity.Occupant.STREAM_CODEC.apply(ByteBufCodecs.list()).map((Function<? super List<BeehiveBlockEntity.Occupant>, ? extends Bees>)Bees::new, (Function<? super Bees, ? extends List<BeehiveBlockEntity.Occupant>>)Bees::bees);
        EMPTY = new Bees(List.of());
    }
}
