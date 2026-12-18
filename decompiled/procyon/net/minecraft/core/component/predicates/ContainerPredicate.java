// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.component.predicates;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentType;
import com.mojang.serialization.Codec;
import net.minecraft.advancements.criterion.ItemPredicate;
import net.minecraft.world.item.ItemStack;
import net.minecraft.advancements.criterion.CollectionPredicate;
import java.util.Optional;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.advancements.criterion.SingleComponentItemPredicate;

record ContainerPredicate(Optional<CollectionPredicate<ItemStack, ItemPredicate>> items) implements SingleComponentItemPredicate<ItemContainerContents> {
    public static final Codec<ContainerPredicate> CODEC;
    
    @Override
    public DataComponentType<ItemContainerContents> componentType() {
        return DataComponents.CONTAINER;
    }
    
    @Override
    public boolean matches(final ItemContainerContents value) {
        return !this.items.isPresent() || this.items.get().test(value.nonEmptyItems());
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(CollectionPredicate.codec(ItemPredicate.CODEC).optionalFieldOf("items").forGetter(ContainerPredicate::items)).apply(instance, ContainerPredicate::new));
    }
}
