// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.waypoints;

import net.minecraft.network.codec.ByteBufCodecs;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.core.Registry;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.entity.LivingEntity;
import java.util.Optional;
import net.minecraft.resources.ResourceKey;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public interface Waypoint
{
    public static final int MAX_RANGE = 60000000;
    public static final AttributeModifier WAYPOINT_TRANSMIT_RANGE_HIDE_MODIFIER = new AttributeModifier(Identifier.withDefaultNamespace("waypoint_transmit_range_hide"), -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    
    default Item.Properties addHideAttribute(final Item.Properties properties) {
        return properties.component(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.builder().add(Attributes.WAYPOINT_TRANSMIT_RANGE, Waypoint.WAYPOINT_TRANSMIT_RANGE_HIDE_MODIFIER, EquipmentSlotGroup.HEAD, ItemAttributeModifiers.Display.hidden()).build());
    }
    
    public static class Icon
    {
        public static final Codec<Icon> CODEC;
        public static final StreamCodec<ByteBuf, Icon> STREAM_CODEC;
        public static final Icon NULL;
        public ResourceKey<WaypointStyleAsset> style;
        public Optional<Integer> color;
        
        public Icon() {
            this.style = WaypointStyleAssets.DEFAULT;
            this.color = Optional.empty();
        }
        
        private Icon(final ResourceKey<WaypointStyleAsset> style, final Optional<Integer> color) {
            this.style = WaypointStyleAssets.DEFAULT;
            this.color = Optional.empty();
            this.style = style;
            this.color = color;
        }
        
        public boolean hasData() {
            return this.style != WaypointStyleAssets.DEFAULT || this.color.isPresent();
        }
        
        public Icon cloneAndAssignStyle(final LivingEntity entity) {
            final ResourceKey<WaypointStyleAsset> overrideStyle = this.getOverrideStyle();
            final Optional<Integer> optional = this.color.or(() -> Optional.ofNullable(entity.getTeam()).map(playerTeam -> playerTeam.getColor().getColor()).map(integer -> (integer == 0) ? -13619152 : integer));
            return (overrideStyle == this.style && optional.isEmpty()) ? this : new Icon(overrideStyle, optional);
        }
        
        public void copyFrom(final Icon icon) {
            this.color = icon.color;
            this.style = icon.style;
        }
        
        private ResourceKey<WaypointStyleAsset> getOverrideStyle() {
            return (this.style != WaypointStyleAssets.DEFAULT) ? this.style : WaypointStyleAssets.DEFAULT;
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(ResourceKey.codec((ResourceKey<? extends Registry<Object>>)WaypointStyleAssets.ROOT_ID).fieldOf("style").forGetter(icon -> icon.style), ExtraCodecs.RGB_COLOR_CODEC.optionalFieldOf("color").forGetter(icon -> icon.color)).apply(instance, Icon::new));
            STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, ResourceKey<Object>>)ResourceKey.streamCodec((ResourceKey<? extends Registry<Object>>)WaypointStyleAssets.ROOT_ID), icon -> icon.style, ByteBufCodecs.optional(ByteBufCodecs.RGB_COLOR), icon -> icon.color, Icon::new);
            NULL = new Icon();
        }
    }
}
