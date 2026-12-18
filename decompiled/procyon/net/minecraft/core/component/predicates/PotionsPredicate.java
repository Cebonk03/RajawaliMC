// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.component.predicates;

import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentType;
import com.mojang.serialization.Codec;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.core.HolderSet;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.advancements.criterion.SingleComponentItemPredicate;

record PotionsPredicate(HolderSet<Potion> potions) implements SingleComponentItemPredicate<PotionContents> {
    public static final Codec<PotionsPredicate> CODEC;
    
    @Override
    public DataComponentType<PotionContents> componentType() {
        return DataComponents.POTION_CONTENTS;
    }
    
    @Override
    public boolean matches(final PotionContents value) {
        final Optional<Holder<Potion>> optional = value.potion();
        return !optional.isEmpty() && this.potions.contains(optional.get());
    }
    
    public static DataComponentPredicate potions(final HolderSet<Potion> potions) {
        return new PotionsPredicate(potions);
    }
    
    static {
        CODEC = RegistryCodecs.homogeneousList((ResourceKey<? extends Registry<Object>>)Registries.POTION).xmap((Function<? super HolderSet<Object>, ? extends PotionsPredicate>)PotionsPredicate::new, (Function<? super PotionsPredicate, ? extends HolderSet<Object>>)PotionsPredicate::potions);
    }
}
