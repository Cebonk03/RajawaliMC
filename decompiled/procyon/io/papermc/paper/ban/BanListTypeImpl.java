// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.ban;

import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Internal
record BanListTypeImpl<T>(Class<T> typeClass) implements BanListType<T> {}
