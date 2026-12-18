/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.providers.number;

import java.util.function.BiFunction;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.loot.providers.number.StorageValue;

final class StorageValue$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String PHkvxNiocQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private StorageValue$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new StorageValue((Identifier)object, (NbtPathArgument.NbtPath)object2);
    }
}

