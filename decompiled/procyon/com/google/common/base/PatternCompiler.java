// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.base;

import com.google.errorprone.annotations.RestrictedApi;
import com.google.common.annotations.GwtIncompatible;

@GwtIncompatible
interface PatternCompiler
{
    @RestrictedApi(explanation = "PatternCompiler is an implementation detail of com.google.common.base", allowedOnPath = ".*/com/google/common/base/.*")
    CommonPattern compile(final String pattern);
    
    @RestrictedApi(explanation = "PatternCompiler is an implementation detail of com.google.common.base", allowedOnPath = ".*/com/google/common/base/.*")
    boolean isPcreLike();
}
