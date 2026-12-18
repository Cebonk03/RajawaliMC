/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server;

import com.google.common.collect.ImmutableMap;
import java.util.function.BiConsumer;
import net.minecraft.advancements.Advancement;
import net.minecraft.resources.Identifier;
import net.minecraft.server.ServerAdvancementManager;

final class ServerAdvancementManager$$Lambda
implements BiConsumer {
    private final ServerAdvancementManager arg$1;
    private final ImmutableMap.Builder arg$2;
    private static transient /* synthetic */ String rulUdkIurr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ServerAdvancementManager$$Lambda(ServerAdvancementManager serverAdvancementManager, ImmutableMap.Builder builder) {
        this.arg$1 = serverAdvancementManager;
        this.arg$2 = builder;
    }

    public void accept(Object object, Object object2) {
        this.arg$1.lambda$apply$0(this.arg$2, (Identifier)object, (Advancement)object2);
    }
}

