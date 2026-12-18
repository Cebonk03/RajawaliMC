/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jspecify.annotations.Nullable;

public interface Spawner {
    public void setEntityId(EntityType<?> var1, RandomSource var2);

    public static void appendHoverText(@Nullable TypedEntityData<BlockEntityType<?>> entityData, Consumer<Component> tooltipAdder, String spawnDataKey) {
        Component spawnEntityDisplayName = Spawner.getSpawnEntityDisplayName(entityData, spawnDataKey);
        if (spawnEntityDisplayName != null) {
            tooltipAdder.accept(spawnEntityDisplayName);
        } else {
            tooltipAdder.accept(CommonComponents.EMPTY);
            tooltipAdder.accept(Component.translatable("block.minecraft.spawner.desc1").withStyle(ChatFormatting.GRAY));
            tooltipAdder.accept(CommonComponents.space().append(Component.translatable("block.minecraft.spawner.desc2").withStyle(ChatFormatting.BLUE)));
        }
    }

    public static @Nullable Component getSpawnEntityDisplayName(@Nullable TypedEntityData<BlockEntityType<?>> entityData, String spawnDataKey) {
        return entityData == null ? null : (Component)entityData.getUnsafe().getCompound(spawnDataKey).flatMap(compoundTag -> compoundTag.getCompound("entity")).flatMap(compoundTag -> compoundTag.read("id", EntityType.CODEC)).map(entityType -> Component.translatable(entityType.getDescriptionId()).withStyle(ChatFormatting.GRAY)).orElse(null);
    }
}

