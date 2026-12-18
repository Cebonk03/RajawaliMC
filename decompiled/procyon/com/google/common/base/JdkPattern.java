// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.base;

import com.google.common.annotations.J2ktIncompatible;
import java.util.regex.Pattern;
import com.google.common.annotations.GwtIncompatible;
import java.io.Serializable;

@GwtIncompatible
final class JdkPattern extends CommonPattern implements Serializable
{
    private final Pattern pattern;
    @J2ktIncompatible
    private static final long serialVersionUID = 0L;
    
    JdkPattern(final Pattern pattern) {
        this.pattern = Preconditions.checkNotNull(pattern);
    }
    
    @Override
    public CommonMatcher matcher(final CharSequence t) {
        return (CommonMatcher)new JdkPattern.JdkMatcher(this.pattern.matcher(t));
    }
    
    @Override
    public String pattern() {
        return this.pattern.pattern();
    }
    
    @Override
    public int flags() {
        return this.pattern.flags();
    }
    
    @Override
    public String toString() {
        return this.pattern.toString();
    }
}
