// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.appender.rolling.action;

import org.apache.logging.log4j.core.util.ClockFactory;
import org.apache.logging.log4j.status.StatusLogger;
import org.apache.logging.log4j.core.config.plugins.PluginBuilderFactory;
import java.nio.file.attribute.FileTime;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.time.Duration;
import org.apache.logging.log4j.core.util.Clock;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.config.plugins.Plugin;

@Plugin(name = "IfLastModified", category = "Core", printObject = true)
public final class IfLastModified implements PathCondition
{
    private static final Logger LOGGER;
    private static final Clock CLOCK;
    private final Duration age;
    private final PathCondition[] nestedConditions;
    
    private IfLastModified(final Duration age, final PathCondition[] nestedConditions) {
        this.age = Objects.requireNonNull(age, "age");
        this.nestedConditions = PathCondition.copy(nestedConditions);
    }
    
    @Deprecated
    public org.apache.logging.log4j.core.appender.rolling.action.Duration getAge() {
        return org.apache.logging.log4j.core.appender.rolling.action.Duration.ofMillis(this.age.toMillis());
    }
    
    public List<PathCondition> getNestedConditions() {
        return Collections.unmodifiableList((List<? extends PathCondition>)Arrays.asList((T[])this.nestedConditions));
    }
    
    @Override
    public boolean accept(final Path basePath, final Path relativePath, final BasicFileAttributes attrs) {
        final FileTime fileTime = attrs.lastModifiedTime();
        final long millis = fileTime.toMillis();
        final long ageMillis = IfLastModified.CLOCK.currentTimeMillis() - millis;
        final boolean result = ageMillis >= this.age.toMillis();
        final String match = result ? ">=" : "<";
        final String accept = result ? "ACCEPTED" : "REJECTED";
        IfLastModified.LOGGER.trace("IfLastModified {}: {} ageMillis '{}' {} '{}'", accept, relativePath, ageMillis, match, this.age);
        if (result) {
            return IfAll.accept(this.nestedConditions, basePath, relativePath, attrs);
        }
        return result;
    }
    
    @Override
    public void beforeFileTreeWalk() {
        IfAll.beforeFileTreeWalk(this.nestedConditions);
    }
    
    @Deprecated
    public static IfLastModified createAgeCondition(final org.apache.logging.log4j.core.appender.rolling.action.Duration age, final PathCondition... pathConditions) {
        return newBuilder().setAge(Duration.ofMillis(age.toMillis())).setNestedConditions(pathConditions).build();
    }
    
    @Override
    public String toString() {
        final String nested = (this.nestedConditions.length == 0) ? "" : (" AND " + Arrays.toString(this.nestedConditions));
        return "IfLastModified(age=" + this.age + nested + ")";
    }
    
    @PluginBuilderFactory
    public static IfLastModified.Builder newBuilder() {
        return new IfLastModified.Builder();
    }
    
    static {
        LOGGER = StatusLogger.getLogger();
        CLOCK = ClockFactory.getClock();
    }
}
