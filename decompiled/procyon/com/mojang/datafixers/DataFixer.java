// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.datafixers;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;

public interface DataFixer
{
     <T> Dynamic<T> update(final DSL.TypeReference p0, final Dynamic<T> p1, final int p2, final int p3);
    
    Schema getSchema(final int p0);
}
