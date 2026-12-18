// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat;

import net.minecraft.world.item.ItemStack;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Consumer;
import java.util.Objects;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.world.entity.EntityType;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.DataResult;
import net.minecraft.util.StringRepresentable;
import java.util.function.Function;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.Codec;

public interface HoverEvent
{
    public static final Codec<HoverEvent> CODEC = Action.CODEC.dispatch("action", (Function<? super HoverEvent, ? extends Action>)HoverEvent::action, action -> action.codec);
    
    Action action();
    
    public enum Action implements StringRepresentable
    {
        SHOW_TEXT("show_text", true, (MapCodec<? extends HoverEvent>)ShowText.CODEC), 
        SHOW_ITEM("show_item", true, (MapCodec<? extends HoverEvent>)ShowItem.CODEC), 
        SHOW_ENTITY("show_entity", true, (MapCodec<? extends HoverEvent>)ShowEntity.CODEC);
        
        public static final Codec<Action> UNSAFE_CODEC;
        public static final Codec<Action> CODEC;
        private final String name;
        private final boolean allowFromServer;
        final MapCodec<? extends HoverEvent> codec;
        
        private Action(final String name, final boolean allowFromServer, final MapCodec<? extends HoverEvent> codec) {
            this.name = name;
            this.allowFromServer = allowFromServer;
            this.codec = codec;
        }
        
        public boolean isAllowedFromServer() {
            return this.allowFromServer;
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
        
        @Override
        public String toString() {
            return "<action " + this.name;
        }
        
        private static DataResult<Action> filterForSerialization(final Action action) {
            return action.isAllowedFromServer() ? DataResult.success(action, Lifecycle.stable()) : DataResult.error(() -> "Action not allowed: " + String.valueOf(action));
        }
        
        static {
            UNSAFE_CODEC = StringRepresentable.fromValues(Action::values);
            CODEC = Action.UNSAFE_CODEC.validate(Action::filterForSerialization);
        }
    }
    
    public static class EntityTooltipInfo
    {
        public static final MapCodec<EntityTooltipInfo> CODEC;
        public final EntityType<?> type;
        public final UUID uuid;
        public final Optional<Component> name;
        private List<Component> linesCache;
        
        public EntityTooltipInfo(final EntityType<?> type, final UUID uuid, final Component name) {
            this(type, uuid, Optional.ofNullable(name));
        }
        
        public EntityTooltipInfo(final EntityType<?> type, final UUID uuid, final Optional<Component> name) {
            this.type = type;
            this.uuid = uuid;
            this.name = name;
        }
        
        public List<Component> getTooltipLines() {
            if (this.linesCache == null) {
                this.linesCache = new ArrayList<Component>();
                final Optional<Component> name = this.name;
                final List<Component> linesCache = this.linesCache;
                Objects.requireNonNull(linesCache);
                name.ifPresent(linesCache::add);
                this.linesCache.add(Component.translatable("gui.entity_tooltip.type", this.type.getDescription()));
                this.linesCache.add(Component.literal(this.uuid.toString()));
            }
            return this.linesCache;
        }
        
        @Override
        public boolean equals(final Object other) {
            if (this == other) {
                return true;
            }
            if (other != null && this.getClass() == other.getClass()) {
                final EntityTooltipInfo entityTooltipInfo = (EntityTooltipInfo)other;
                return this.type.equals(entityTooltipInfo.type) && this.uuid.equals(entityTooltipInfo.uuid) && this.name.equals(entityTooltipInfo.name);
            }
            return false;
        }
        
        @Override
        public int hashCode() {
            int hashCode = this.type.hashCode();
            hashCode = 31 * hashCode + this.uuid.hashCode();
            return 31 * hashCode + this.name.hashCode();
        }
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(BuiltInRegistries.ENTITY_TYPE.byNameCodec().fieldOf("id").forGetter(info -> info.type), UUIDUtil.LENIENT_CODEC.fieldOf("uuid").forGetter(info -> info.uuid), ComponentSerialization.CODEC.optionalFieldOf("name").forGetter(info -> info.name)).apply(instance, EntityTooltipInfo::new));
        }
    }
    
    record ShowEntity(EntityTooltipInfo entity) implements HoverEvent {
        public static final MapCodec<ShowEntity> CODEC;
        
        @Override
        public Action action() {
            return Action.SHOW_ENTITY;
        }
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(EntityTooltipInfo.CODEC.forGetter(ShowEntity::entity)).apply(instance, ShowEntity::new));
        }
    }
    
    record ShowItem(ItemStack item) implements HoverEvent {
        public static final MapCodec<ShowItem> CODEC;
        
        public ShowItem {
            item = item.copy();
        }
        
        @Override
        public Action action() {
            return Action.SHOW_ITEM;
        }
        
        @Override
        public boolean equals(final Object object) {
            if (object instanceof final ShowItem showItem) {
                if (ItemStack.matches(this.item, showItem.item)) {
                    return true;
                }
            }
            return false;
        }
        
        @Override
        public int hashCode() {
            return ItemStack.hashItemAndComponents(this.item);
        }
        
        static {
            CODEC = ItemStack.MAP_CODEC.xmap((Function<? super ItemStack, ? extends ShowItem>)ShowItem::new, (Function<? super ShowItem, ? extends ItemStack>)ShowItem::item);
        }
    }
    
    record ShowText(Component value) implements HoverEvent {
        public static final MapCodec<ShowText> CODEC;
        
        @Override
        public Action action() {
            return Action.SHOW_TEXT;
        }
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ComponentSerialization.CODEC.fieldOf("value").forGetter(ShowText::value)).apply(instance, ShowText::new));
        }
    }
}
