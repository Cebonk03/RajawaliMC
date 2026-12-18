/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.locale;

import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.locale.DeprecatedTranslationsInfo;

final class DeprecatedTranslationsInfo$$Lambda
implements BiConsumer {
    private final Map arg$1;
    private static transient /* synthetic */ String wbaJBMYpbj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DeprecatedTranslationsInfo$$Lambda(Map map) {
        this.arg$1 = map;
    }

    public void accept(Object object, Object object2) {
        DeprecatedTranslationsInfo.lambda$applyToMap$2(this.arg$1, (String)object, (String)object2);
    }
}

