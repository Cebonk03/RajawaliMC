// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.dialog.body;

import com.mojang.datafixers.util.Function6;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.world.item.ItemStack;

record ItemBody(ItemStack item, Optional<PlainMessage> description, boolean showDecorations, boolean showTooltip, int width, int height) implements DialogBody {
    public static final MapCodec<ItemBody> MAP_CODEC;
    
    @Override
    public MapCodec<ItemBody> mapCodec() {
        return ItemBody.MAP_CODEC;
    }
    
    static {
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ItemStack.STRICT_CODEC.fieldOf("item").forGetter(ItemBody::item), PlainMessage.CODEC.optionalFieldOf("description").forGetter(ItemBody::description), Codec.BOOL.optionalFieldOf("show_decorations", true).forGetter(ItemBody::showDecorations), Codec.BOOL.optionalFieldOf("show_tooltip", true).forGetter(ItemBody::showTooltip), ExtraCodecs.intRange(1, 256).optionalFieldOf("width", 16).forGetter(ItemBody::width), ExtraCodecs.intRange(1, 256).optionalFieldOf("height", 16).forGetter(ItemBody::height)).apply(instance, ItemBody::new));
    }
}
