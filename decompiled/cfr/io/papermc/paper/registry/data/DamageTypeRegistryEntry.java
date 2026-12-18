/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.data;

import io.papermc.paper.registry.RegistryBuilder;
import org.bukkit.damage.DamageEffect;
import org.bukkit.damage.DamageScaling;
import org.bukkit.damage.DamageType;
import org.bukkit.damage.DeathMessageType;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;

@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface DamageTypeRegistryEntry {
    public String messageId();

    public DamageScaling damageScaling();

    public float exhaustion();

    public DamageEffect damageEffect();

    public DeathMessageType deathMessageType();

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface Builder
    extends DamageTypeRegistryEntry,
    RegistryBuilder<DamageType> {
        @Contract(value="_ -> this", mutates="this")
        public Builder messageId(String var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder exhaustion(float var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder damageScaling(DamageScaling var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder damageEffect(DamageEffect var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder deathMessageType(DeathMessageType var1);
    }
}

