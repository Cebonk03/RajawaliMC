// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gametest.framework;

import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Consumer;
import java.util.Objects;
import com.google.common.collect.Lists;
import java.util.Collection;

public class MultipleTestTracker
{
    private static final char NOT_STARTED_TEST_CHAR = ' ';
    private static final char ONGOING_TEST_CHAR = '_';
    private static final char SUCCESSFUL_TEST_CHAR = '+';
    private static final char FAILED_OPTIONAL_TEST_CHAR = 'x';
    private static final char FAILED_REQUIRED_TEST_CHAR = 'X';
    private final Collection<GameTestInfo> tests;
    private final Collection<GameTestListener> listeners;
    
    public MultipleTestTracker() {
        this.tests = (Collection<GameTestInfo>)Lists.newArrayList();
        this.listeners = (Collection<GameTestListener>)Lists.newArrayList();
    }
    
    public MultipleTestTracker(final Collection<GameTestInfo> testInfos) {
        this.tests = (Collection<GameTestInfo>)Lists.newArrayList();
        this.listeners = (Collection<GameTestListener>)Lists.newArrayList();
        this.tests.addAll(testInfos);
    }
    
    public void addTestToTrack(final GameTestInfo testInfo) {
        this.tests.add(testInfo);
        final Collection<GameTestListener> listeners = this.listeners;
        Objects.requireNonNull(testInfo);
        listeners.forEach(testInfo::addListener);
    }
    
    public void addListener(final GameTestListener testListener) {
        this.listeners.add(testListener);
        this.tests.forEach(testInfo -> testInfo.addListener(testListener));
    }
    
    public void addFailureListener(final Consumer<GameTestInfo> onFail) {
        this.addListener(new GameTestListener(this) {
            @Override
            public void testStructureLoaded(final GameTestInfo testInfo) {
            }
            
            @Override
            public void testPassed(final GameTestInfo test, final GameTestRunner runner) {
            }
            
            @Override
            public void testFailed(final GameTestInfo test, final GameTestRunner runner) {
                onFail.accept(test);
            }
            
            @Override
            public void testAddedForRerun(final GameTestInfo oldTest, final GameTestInfo newTest, final GameTestRunner runner) {
            }
        });
    }
    
    public int getFailedRequiredCount() {
        return (int)this.tests.stream().filter(GameTestInfo::hasFailed).filter(GameTestInfo::isRequired).count();
    }
    
    public int getFailedOptionalCount() {
        return (int)this.tests.stream().filter(GameTestInfo::hasFailed).filter(GameTestInfo::isOptional).count();
    }
    
    public int getDoneCount() {
        return (int)this.tests.stream().filter(GameTestInfo::isDone).count();
    }
    
    public boolean hasFailedRequired() {
        return this.getFailedRequiredCount() > 0;
    }
    
    public boolean hasFailedOptional() {
        return this.getFailedOptionalCount() > 0;
    }
    
    public Collection<GameTestInfo> getFailedRequired() {
        return this.tests.stream().filter(GameTestInfo::hasFailed).filter(GameTestInfo::isRequired).collect((Collector<? super GameTestInfo, ?, Collection<GameTestInfo>>)Collectors.toList());
    }
    
    public Collection<GameTestInfo> getFailedOptional() {
        return this.tests.stream().filter(GameTestInfo::hasFailed).filter(GameTestInfo::isOptional).collect((Collector<? super GameTestInfo, ?, Collection<GameTestInfo>>)Collectors.toList());
    }
    
    public int getTotalCount() {
        return this.tests.size();
    }
    
    public boolean isDone() {
        return this.getDoneCount() == this.getTotalCount();
    }
    
    public String getProgressBar() {
        final StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append('[');
        this.tests.forEach(testInfo -> {
            if (!testInfo.hasStarted()) {
                stringBuffer.append(' ');
            }
            else if (testInfo.hasSucceeded()) {
                stringBuffer.append('+');
            }
            else if (testInfo.hasFailed()) {
                stringBuffer.append(testInfo.isRequired() ? 'X' : 'x');
            }
            else {
                stringBuffer.append('_');
            }
            return;
        });
        stringBuffer.append(']');
        return stringBuffer.toString();
    }
    
    @Override
    public String toString() {
        return this.getProgressBar();
    }
    
    public void remove(final GameTestInfo gameTestInfo) {
        this.tests.remove(gameTestInfo);
    }
}
