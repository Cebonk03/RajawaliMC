/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.adventure.providers;

import io.papermc.paper.adventure.providers.ClickCallbackProviderImpl;
import java.util.function.Predicate;

final class ClickCallbackProviderImpl$CallbackManager$$Lambda
implements Predicate {
    private static transient /* synthetic */ String AwhUZCLzaq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ClickCallbackProviderImpl$CallbackManager$$Lambda() {
    }

    public boolean test(Object object) {
        return ClickCallbackProviderImpl.CallbackManager.lambda$handleQueue$0((ClickCallbackProviderImpl.StoredCallback)object);
    }
}

