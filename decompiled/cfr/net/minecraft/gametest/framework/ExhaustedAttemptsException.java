/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.gametest.framework;

import net.minecraft.gametest.framework.GameTestInfo;

class ExhaustedAttemptsException
extends Throwable {
    private static transient /* synthetic */ String jvBAVpTOeG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ExhaustedAttemptsException(int madeAttempts, int successfulAttempts, GameTestInfo testInfo) {
        super("Not enough successes: " + successfulAttempts + " out of " + madeAttempts + " attempts. Required successes: " + testInfo.requiredSuccesses() + ". max attempts: " + testInfo.maxAttempts() + ".", testInfo.getError());
    }
}

