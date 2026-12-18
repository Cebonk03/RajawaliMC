// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.equipment.trim;

import net.minecraft.ChatFormatting;
import net.minecraft.util.Util;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.item.TooltipFlag;
import java.util.function.Consumer;
import net.minecraft.world.item.Item;
import net.minecraft.network.chat.Component;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.world.item.component.TooltipProvider;

record ArmorTrim(Holder<TrimMaterial> material, Holder<TrimPattern> pattern) implements TooltipProvider {
    public static final Codec<ArmorTrim> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, ArmorTrim> STREAM_CODEC;
    private static final Component UPGRADE_TITLE;
    
    @Override
    public void addToTooltip(final Item.TooltipContext context, final Consumer<Component> tooltipAdder, final TooltipFlag flag, final DataComponentGetter componentGetter) {
        tooltipAdder.accept(ArmorTrim.UPGRADE_TITLE);
        tooltipAdder.accept(CommonComponents.space().append(this.pattern.value().copyWithStyle(this.material)));
        tooltipAdder.accept(CommonComponents.space().append(this.material.value().description()));
    }
    
    public Identifier layerAssetId(final String prefix, final ResourceKey<EquipmentAsset> equipmentAssetId) {
        final MaterialAssetGroup.AssetInfo assetInfo = this.material().value().assets().assetId(equipmentAssetId);
        return this.pattern().value().assetId().withPath(string -> prefix + "/" + string + "_" + assetInfo.suffix());
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(TrimMaterial.CODEC.fieldOf("material").forGetter(ArmorTrim::material), TrimPattern.CODEC.fieldOf("pattern").forGetter(ArmorTrim::pattern)).apply(instance, ArmorTrim::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Holder<TrimMaterial>>)TrimMaterial.STREAM_CODEC, ArmorTrim::material, (StreamCodec<? super RegistryFriendlyByteBuf, Holder<TrimPattern>>)TrimPattern.STREAM_CODEC, ArmorTrim::pattern, ArmorTrim::new);
        UPGRADE_TITLE = Component.translatable(Util.makeDescriptionId("item", Identifier.withDefaultNamespace("smithing_template.upgrade"))).withStyle(ChatFormatting.GRAY);
    }
}
