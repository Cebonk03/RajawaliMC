/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import com.google.common.base.Preconditions;
import io.papermc.paper.registry.HolderableBase;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.animal.nautilus.ZombieNautilusVariant;
import org.bukkit.craftbukkit.CraftRegistry;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftAbstractNautilus;
import org.bukkit.entity.ZombieNautilus;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class CraftZombieNautilus
extends CraftAbstractNautilus
implements ZombieNautilus {
    private static transient /* synthetic */ String ocVJjISfzu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftZombieNautilus(CraftServer server, net.minecraft.world.entity.animal.nautilus.ZombieNautilus entity) {
        super(server, entity);
    }

    @Override
    public net.minecraft.world.entity.animal.nautilus.ZombieNautilus getHandle() {
        return (net.minecraft.world.entity.animal.nautilus.ZombieNautilus)this.entity;
    }

    @Override
    public ZombieNautilus.Variant getVariant() {
        return CraftVariant.minecraftHolderToBukkit(this.getHandle().getVariant());
    }

    @Override
    public void setVariant(ZombieNautilus.Variant variant) {
        Preconditions.checkArgument(variant != null, "variant cannot be null");
        this.getHandle().setVariant(CraftVariant.bukkitToMinecraftHolder(variant));
    }

    public static class CraftVariant
    extends HolderableBase<ZombieNautilusVariant>
    implements ZombieNautilus.Variant {
        private static transient /* synthetic */ String rRrNkWpHJu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public static ZombieNautilus.Variant minecraftHolderToBukkit(Holder<ZombieNautilusVariant> minecraft) {
            return (ZombieNautilus.Variant)CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.ZOMBIE_NAUTILUS_VARIANT);
        }

        public static Holder<ZombieNautilusVariant> bukkitToMinecraftHolder(ZombieNautilus.Variant bukkit) {
            return CraftRegistry.bukkitToMinecraftHolder(bukkit);
        }

        public CraftVariant(Holder<ZombieNautilusVariant> holder) {
            super(holder);
        }
    }
}

