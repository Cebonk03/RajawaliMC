/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.block.bed;

import io.papermc.paper.block.bed.BedEnterProblem;
import java.util.Optional;
import java.util.ServiceLoader;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
interface BedEnterActionBridge {
    public static BedEnterActionBridge instance() {
        final class Holder {
            static final Optional<BedEnterActionBridge> INSTANCE = ServiceLoader.load(BedEnterActionBridge.class, BedEnterActionBridge.class.getClassLoader()).findFirst();
            private static transient /* synthetic */ String CkpyCouzzU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            Holder() {
            }
        }
        return Holder.INSTANCE.orElseThrow();
    }

    public BedEnterProblem createTooFarAwayProblem();

    public BedEnterProblem createObstructedProblem();

    public BedEnterProblem createNotSafeProblem();

    public BedEnterProblem createExplosionProblem();

    public BedEnterProblem createOtherProblem();
}

