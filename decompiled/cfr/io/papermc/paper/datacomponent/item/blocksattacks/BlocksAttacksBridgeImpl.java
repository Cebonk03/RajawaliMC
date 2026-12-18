/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item.blocksattacks;

import io.papermc.paper.datacomponent.item.blocksattacks.BlocksAttacksBridge;
import io.papermc.paper.datacomponent.item.blocksattacks.DamageReduction;
import io.papermc.paper.datacomponent.item.blocksattacks.ItemDamageFunction;
import io.papermc.paper.datacomponent.item.blocksattacks.PaperDamageReduction;
import io.papermc.paper.datacomponent.item.blocksattacks.PaperItemDamageFunction;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class BlocksAttacksBridgeImpl
implements BlocksAttacksBridge {
    private static transient /* synthetic */ String qTZIwTSzOz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public DamageReduction.Builder blocksAttacksDamageReduction() {
        return new PaperDamageReduction.BuilderImpl();
    }

    @Override
    public ItemDamageFunction.Builder blocksAttacksItemDamageFunction() {
        return new PaperItemDamageFunction.BuilderImpl();
    }
}

