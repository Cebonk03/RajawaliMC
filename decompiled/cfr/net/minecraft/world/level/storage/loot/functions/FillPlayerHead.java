/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Set;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class FillPlayerHead
extends LootItemConditionalFunction {
    public static final MapCodec<FillPlayerHead> CODEC = RecordCodecBuilder.mapCodec(instance -> FillPlayerHead.commonFields(instance).and(((MapCodec)LootContext.EntityTarget.CODEC.fieldOf("entity")).forGetter(fillPlayerHead -> fillPlayerHead.entityTarget)).apply((Applicative<FillPlayerHead, ?>)instance, FillPlayerHead::new));
    private final LootContext.EntityTarget entityTarget;
    private static transient /* synthetic */ String NsjaTzpRpM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public FillPlayerHead(List<LootItemCondition> predicates, LootContext.EntityTarget entityTarget) {
        super(predicates);
        this.entityTarget = entityTarget;
    }

    public LootItemFunctionType<FillPlayerHead> getType() {
        return LootItemFunctions.FILL_PLAYER_HEAD;
    }

    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return Set.of(this.entityTarget.contextParam());
    }

    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        Entity entity;
        if (stack.is(Items.PLAYER_HEAD) && (entity = context.getOptionalParameter(this.entityTarget.contextParam())) instanceof Player) {
            Player player = (Player)entity;
            stack.set(DataComponents.PROFILE, ResolvableProfile.createResolved(player.getGameProfile()));
        }
        return stack;
    }

    public static LootItemConditionalFunction.Builder<?> fillPlayerHead(LootContext.EntityTarget entityTarget) {
        return FillPlayerHead.simpleBuilder(list -> new FillPlayerHead((List<LootItemCondition>)list, entityTarget));
    }
}

