/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server;

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import joptsimple.OptionSet;
import net.minecraft.server.Main;
import net.minecraft.server.Services;
import net.minecraft.server.WorldStem;
import net.minecraft.server.dedicated.DedicatedServerSettings;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.world.level.storage.LevelStorageSource;

final class Main$$Lambda
implements Function {
    private final OptionSet arg$1;
    private final AtomicReference arg$2;
    private final LevelStorageSource.LevelStorageAccess arg$3;
    private final PackRepository arg$4;
    private final WorldStem arg$5;
    private final DedicatedServerSettings arg$6;
    private final Services arg$7;
    private static transient /* synthetic */ String imvtqoSVOK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Main$$Lambda(OptionSet optionSet, AtomicReference atomicReference, LevelStorageSource.LevelStorageAccess levelStorageAccess, PackRepository packRepository, WorldStem worldStem, DedicatedServerSettings dedicatedServerSettings, Services services) {
        this.arg$1 = optionSet;
        this.arg$2 = atomicReference;
        this.arg$3 = levelStorageAccess;
        this.arg$4 = packRepository;
        this.arg$5 = worldStem;
        this.arg$6 = dedicatedServerSettings;
        this.arg$7 = services;
    }

    public Object apply(Object object) {
        return Main.lambda$main$2(this.arg$1, this.arg$2, this.arg$3, this.arg$4, this.arg$5, this.arg$6, this.arg$7, (Thread)object);
    }
}

