// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level;

import java.util.Optional;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;

public interface Spawner
{
    void setEntityId(final EntityType<?> p0, final RandomSource p1);
    
    default void appendHoverText(final TypedEntityData<BlockEntityType<?>> entityData, final Consumer<Component> tooltipAdder, final String spawnDataKey) {
        final Component spawnEntityDisplayName = getSpawnEntityDisplayName(entityData, spawnDataKey);
        if (spawnEntityDisplayName != null) {
            tooltipAdder.accept(spawnEntityDisplayName);
        }
        else {
            tooltipAdder.accept(CommonComponents.EMPTY);
            tooltipAdder.accept(Component.translatable("block.minecraft.spawner.desc1").withStyle(ChatFormatting.GRAY));
            tooltipAdder.accept(CommonComponents.space().append(Component.translatable("block.minecraft.spawner.desc2").withStyle(ChatFormatting.BLUE)));
        }
    }
    
    default Component getSpawnEntityDisplayName(final TypedEntityData<BlockEntityType<?>> entityData, final String spawnDataKey) {
        return (entityData == null) ? null : entityData.getUnsafe().getCompound(spawnDataKey).flatMap(compoundTag -> compoundTag.getCompound("entity")).flatMap(compoundTag -> compoundTag.read("id", EntityType.CODEC)).map(entityType -> Component.translatable(entityType.getDescriptionId()).withStyle(ChatFormatting.GRAY)).orElse(null);
    }
}
