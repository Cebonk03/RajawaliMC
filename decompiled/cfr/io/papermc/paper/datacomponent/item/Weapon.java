/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import io.papermc.paper.datacomponent.item.ItemComponentTypesBridge;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface Weapon {
    public static Builder weapon() {
        return ItemComponentTypesBridge.bridge().weapon();
    }

    public int itemDamagePerAttack();

    public float disableBlockingForSeconds();

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface Builder
    extends DataComponentBuilder<Weapon> {
        public Builder itemDamagePerAttack(int var1);

        public Builder disableBlockingForSeconds(float var1);
    }
}

