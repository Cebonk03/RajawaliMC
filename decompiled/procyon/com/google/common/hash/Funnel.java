// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.hash;

import com.google.common.annotations.Beta;
import com.google.errorprone.annotations.DoNotMock;
import java.io.Serializable;

@DoNotMock("Implement with a lambda")
@Beta
public interface Funnel<T> extends Serializable
{
    void funnel(@ParametricNullness final T from, final PrimitiveSink into);
}
