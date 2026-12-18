// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.templatesystem.rule.blockentity;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.serialization.MapCodec;

public interface RuleBlockEntityModifierType<P extends RuleBlockEntityModifier>
{
    public static final RuleBlockEntityModifierType<Clear> CLEAR = register("clear", Clear.CODEC);
    public static final RuleBlockEntityModifierType<Passthrough> PASSTHROUGH = register("passthrough", Passthrough.CODEC);
    public static final RuleBlockEntityModifierType<AppendStatic> APPEND_STATIC = register("append_static", AppendStatic.CODEC);
    public static final RuleBlockEntityModifierType<AppendLoot> APPEND_LOOT = register("append_loot", AppendLoot.CODEC);
    
    MapCodec<P> codec();
    
    default <P extends RuleBlockEntityModifier> RuleBlockEntityModifierType<P> register(final String name, final MapCodec<P> codec) {
        return Registry.register(BuiltInRegistries.RULE_BLOCK_ENTITY_MODIFIER, name, () -> codec);
    }
}
