// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.saveddata.maps;

import net.minecraft.network.codec.ByteBufCodecs;
import java.util.function.Function;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.MapPostProcessing;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.item.TooltipFlag;
import java.util.function.Consumer;
import net.minecraft.world.item.Item;
import net.minecraft.network.chat.Component;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.world.item.component.TooltipProvider;

record MapId(int id) implements TooltipProvider {
    public static final Codec<MapId> CODEC;
    public static final StreamCodec<ByteBuf, MapId> STREAM_CODEC;
    private static final Component LOCKED_TEXT;
    
    public String key() {
        return "map_" + this.id;
    }
    
    @Override
    public void addToTooltip(final Item.TooltipContext context, final Consumer<Component> tooltipAdder, final TooltipFlag flag, final DataComponentGetter componentGetter) {
        final MapItemSavedData mapItemSavedData = context.mapData(this);
        if (mapItemSavedData == null) {
            tooltipAdder.accept(Component.translatable("filled_map.unknown").withStyle(ChatFormatting.GRAY));
        }
        else {
            final MapPostProcessing mapPostProcessing = componentGetter.get((DataComponentType<? extends MapPostProcessing>)DataComponents.MAP_POST_PROCESSING);
            if (componentGetter.get((DataComponentType<?>)DataComponents.CUSTOM_NAME) == null && mapPostProcessing == null) {
                tooltipAdder.accept(Component.translatable("filled_map.id", this.id).withStyle(ChatFormatting.GRAY));
            }
            if (mapItemSavedData.locked || mapPostProcessing == MapPostProcessing.LOCK) {
                tooltipAdder.accept(MapId.LOCKED_TEXT);
            }
            if (flag.isAdvanced()) {
                final int i = (mapPostProcessing == MapPostProcessing.SCALE) ? 1 : 0;
                final int min = Math.min(mapItemSavedData.scale + i, 4);
                tooltipAdder.accept(Component.translatable("filled_map.scale", 1 << min).withStyle(ChatFormatting.GRAY));
                tooltipAdder.accept(Component.translatable("filled_map.level", min, 4).withStyle(ChatFormatting.GRAY));
            }
        }
    }
    
    static {
        CODEC = Codec.INT.xmap((Function<? super Object, ? extends MapId>)MapId::new, (Function<? super MapId, ?>)MapId::id);
        STREAM_CODEC = ByteBufCodecs.VAR_INT.map((Function<? super Integer, ? extends MapId>)MapId::new, (Function<? super MapId, ? extends Integer>)MapId::id);
        LOCKED_TEXT = Component.translatable("filled_map.locked").withStyle(ChatFormatting.GRAY);
    }
}
