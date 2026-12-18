// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.context.ContextKey;
import java.util.Set;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import net.minecraft.world.level.storage.loot.LootContext;
import com.mojang.serialization.MapCodec;

public class FillPlayerHead extends LootItemConditionalFunction
{
    public static final MapCodec<FillPlayerHead> CODEC;
    private final LootContext.EntityTarget entityTarget;
    
    public FillPlayerHead(final List<LootItemCondition> predicates, final LootContext.EntityTarget entityTarget) {
        super(predicates);
        this.entityTarget = entityTarget;
    }
    
    @Override
    public LootItemFunctionType<FillPlayerHead> getType() {
        return LootItemFunctions.FILL_PLAYER_HEAD;
    }
    
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return (Set<ContextKey<?>>)Set.of(this.entityTarget.contextParam());
    }
    
    public ItemStack run(final ItemStack stack, final LootContext context) {
        if (stack.is(Items.PLAYER_HEAD)) {
            final Player optionalParameter = context.getOptionalParameter(this.entityTarget.contextParam());
            if (optionalParameter instanceof Player) {
                final Player player = optionalParameter;
                stack.set(DataComponents.PROFILE, ResolvableProfile.createResolved(player.getGameProfile()));
            }
        }
        return stack;
    }
    
    public static Builder<?> fillPlayerHead(final LootContext.EntityTarget entityTarget) {
        return LootItemConditionalFunction.simpleBuilder(list -> new FillPlayerHead(list, entityTarget));
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> LootItemConditionalFunction.commonFields((RecordCodecBuilder.Instance<LootItemConditionalFunction>)instance).and((App<RecordCodecBuilder.Mu<LootItemConditionalFunction>, LootContext.EntityTarget>)LootContext.EntityTarget.CODEC.fieldOf("entity").forGetter(fillPlayerHead -> fillPlayerHead.entityTarget)).apply(instance, FillPlayerHead::new));
    }
}
