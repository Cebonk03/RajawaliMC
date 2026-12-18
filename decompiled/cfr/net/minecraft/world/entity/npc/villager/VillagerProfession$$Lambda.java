/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.npc.villager;

import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.npc.villager.VillagerProfession;

final class VillagerProfession$$Lambda
implements Predicate {
    private final ResourceKey arg$1;
    private static transient /* synthetic */ String ArQpZOSmpq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private VillagerProfession$$Lambda(ResourceKey resourceKey) {
        this.arg$1 = resourceKey;
    }

    public boolean test(Object object) {
        return VillagerProfession.lambda$register$4(this.arg$1, (Holder)object);
    }
}

