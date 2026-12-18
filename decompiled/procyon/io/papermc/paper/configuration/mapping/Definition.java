// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.mapping;

import io.leangen.geantyref.TypeToken;
import java.lang.annotation.Annotation;

record Definition<A extends Annotation, T, F>(Class<A> annotation, TypeToken<T> type, F factory) {
    public Definition(final Class<A> annotation, final Class<T> type, final F factory) {
        this(annotation, (TypeToken<T>)TypeToken.get((Class)type), factory);
    }
}
