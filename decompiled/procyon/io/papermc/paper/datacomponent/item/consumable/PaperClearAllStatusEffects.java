// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item.consumable;

import net.minecraft.world.item.consume_effects.ClearAllStatusEffectsConsumeEffect;

record PaperClearAllStatusEffects(ClearAllStatusEffectsConsumeEffect internal) implements ConsumeEffect.ClearAllStatusEffects, PaperConsumableEffect {
    public static final ConsumeEffect.ClearAllStatusEffects INSTANCE;
    
    static {
        INSTANCE = new PaperClearAllStatusEffects(ClearAllStatusEffectsConsumeEffect.INSTANCE);
    }
}
