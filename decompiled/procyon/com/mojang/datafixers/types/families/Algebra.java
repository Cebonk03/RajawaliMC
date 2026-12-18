// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.datafixers.types.families;

import com.mojang.datafixers.RewriteResult;

public interface Algebra
{
    RewriteResult<?, ?> apply(final int p0);
    
    String toString(final int p0);
}
