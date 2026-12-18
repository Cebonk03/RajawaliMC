// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item.consumable;

import java.util.function.Function;
import io.papermc.paper.util.MCUtil;
import org.bukkit.craftbukkit.potion.CraftPotionUtil;
import org.bukkit.potion.PotionEffect;
import java.util.List;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;

record PaperApplyStatusEffects(ApplyStatusEffectsConsumeEffect internal) implements ConsumeEffect.ApplyStatusEffects, PaperConsumableEffect {
    @Override
    public List<PotionEffect> effects() {
        return MCUtil.transformUnmodifiable((List<?>)this.internal().effects(), (Function<? super Object, ? extends PotionEffect>)CraftPotionUtil::toBukkit);
    }
    
    @Override
    public float probability() {
        return this.internal.probability();
    }
}
