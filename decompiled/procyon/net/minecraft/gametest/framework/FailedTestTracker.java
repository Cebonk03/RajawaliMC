// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gametest.framework;

import com.google.common.collect.Sets;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import java.util.Set;

public class FailedTestTracker
{
    private static final Set<Holder.Reference<GameTestInstance>> LAST_FAILED_TESTS;
    
    public static Stream<Holder.Reference<GameTestInstance>> getLastFailedTests() {
        return FailedTestTracker.LAST_FAILED_TESTS.stream();
    }
    
    public static void rememberFailedTest(final Holder.Reference<GameTestInstance> test) {
        FailedTestTracker.LAST_FAILED_TESTS.add(test);
    }
    
    public static void forgetFailedTests() {
        FailedTestTracker.LAST_FAILED_TESTS.clear();
    }
    
    static {
        LAST_FAILED_TESTS = Sets.newHashSet();
    }
}
