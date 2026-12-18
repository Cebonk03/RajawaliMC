/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.predicates;

import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.util.Util;
import net.minecraft.world.level.storage.loot.predicates.CompositeLootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditions;

public class AnyOfCondition
extends CompositeLootItemCondition {
    public static final MapCodec<AnyOfCondition> CODEC = AnyOfCondition.createCodec(AnyOfCondition::new);
    private static transient /* synthetic */ String ZdHnDhwdBZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    AnyOfCondition(List<LootItemCondition> conditions) {
        super(conditions, Util.anyOf(conditions));
    }

    @Override
    public LootItemConditionType getType() {
        return LootItemConditions.ANY_OF;
    }

    public static Builder anyOf(LootItemCondition.Builder ... conditions) {
        return new Builder(conditions);
    }

    public static class Builder
    extends CompositeLootItemCondition.Builder {
        private static transient /* synthetic */ String kfdnvKgIqJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public Builder(LootItemCondition.Builder ... conditions) {
            super(conditions);
        }

        @Override
        public Builder or(LootItemCondition.Builder condition) {
            this.addTerm(condition);
            return this;
        }

        @Override
        protected LootItemCondition create(List<LootItemCondition> conditions) {
            return new AnyOfCondition(conditions);
        }
    }
}

