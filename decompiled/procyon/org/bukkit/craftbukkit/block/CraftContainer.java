// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.block.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import io.papermc.paper.adventure.PaperAdventure;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import net.minecraft.advancements.criterion.ItemPredicate;
import net.minecraft.advancements.criterion.DataComponentMatchers;
import java.util.Collections;
import net.minecraft.advancements.criterion.MinMaxBounds;
import net.minecraft.core.component.DataComponentExactPredicate;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import java.util.function.Function;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.LockCode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Container;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;

public abstract class CraftContainer<T extends BaseContainerBlockEntity> extends CraftBlockEntityState<T> implements Container
{
    public CraftContainer(final World world, final T blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftContainer(final CraftContainer<T> state, final Location location) {
        super(state, location);
    }
    
    @Override
    public boolean isLocked() {
        return this.getSnapshot().lockKey != LockCode.NO_LOCK;
    }
    
    @Override
    public String getLock() {
        final Optional<? extends Component> customName = (Optional<? extends Component>)this.getSnapshot().lockKey.predicate().components().exact().asPatch().get((DataComponentType<?>)DataComponents.CUSTOM_NAME);
        return (customName != null) ? customName.map((Function<? super Component, ? extends String>)CraftChatMessage::fromComponent).orElse("") : "";
    }
    
    @Override
    public void setLock(final String key) {
        if (key == null) {
            this.getSnapshot().lockKey = LockCode.NO_LOCK;
        }
        else {
            final DataComponentExactPredicate predicate = DataComponentExactPredicate.builder().expect(DataComponents.CUSTOM_NAME, CraftChatMessage.fromStringOrNull(key)).build();
            this.getSnapshot().lockKey = new LockCode(new ItemPredicate(Optional.empty(), MinMaxBounds.Ints.ANY, new DataComponentMatchers(predicate, Collections.emptyMap())));
        }
    }
    
    @Override
    public void setLockItem(final ItemStack key) {
        if (key == null) {
            this.getSnapshot().lockKey = LockCode.NO_LOCK;
        }
        else {
            this.getSnapshot().lockKey = new LockCode(CraftItemStack.asCriterionConditionItem(key));
        }
    }
    
    @Override
    public net.kyori.adventure.text.Component customName() {
        final T blockEntity = this.getSnapshot();
        return blockEntity.hasCustomName() ? PaperAdventure.asAdventure(blockEntity.getCustomName()) : null;
    }
    
    @Override
    public void customName(final net.kyori.adventure.text.Component customName) {
        this.getSnapshot().name = ((customName != null) ? PaperAdventure.asVanilla(customName) : null);
    }
    
    @Override
    public String getCustomName() {
        final T container = this.getSnapshot();
        return (container.name != null) ? CraftChatMessage.fromComponent(container.getCustomName()) : null;
    }
    
    @Override
    public void setCustomName(final String name) {
        this.getSnapshot().name = CraftChatMessage.fromStringOrNull(name);
    }
    
    public void applyTo(final T blockEntity) {
        super.applyTo(blockEntity);
        if (this.getSnapshot().name == null) {
            blockEntity.name = null;
        }
    }
    
    @Override
    public abstract CraftContainer<T> copy();
    
    @Override
    public abstract CraftContainer<T> copy(final Location p0);
}
