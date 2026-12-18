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
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.advancements.criterion.SingleComponentItemPredicate;

record BundlePredicate(Optional<CollectionPredicate<ItemStack, ItemPredicate>> items) implements SingleComponentItemPredicate<BundleContents> {
    public static final Codec<BundlePredicate> CODEC;
    
    @Override
    public DataComponentType<BundleContents> componentType() {
        return DataComponents.BUNDLE_CONTENTS;
    }
    
    @Override
    public boolean matches(final BundleContents value) {
        return !this.items.isPresent() || this.items.get().test(value.items());
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(CollectionPredicate.codec(ItemPredicate.CODEC).optionalFieldOf("items").forGetter(BundlePredicate::items)).apply(instance, BundlePredicate::new));
    }
}
