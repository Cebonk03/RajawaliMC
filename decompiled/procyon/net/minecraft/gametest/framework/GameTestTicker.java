// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gametest.framework;

import com.mojang.logging.LogUtils;
import net.minecraft.util.Util;
import com.google.common.collect.Lists;
import java.util.Collection;
import org.slf4j.Logger;

public class GameTestTicker
{
    public static final GameTestTicker SINGLETON;
    private static final Logger LOGGER;
    private final Collection<GameTestInfo> testInfos;
    private GameTestRunner runner;
    private State state;
    
    private GameTestTicker() {
        this.testInfos = (Collection<GameTestInfo>)Lists.newCopyOnWriteArrayList();
        this.state = State.IDLE;
    }
    
    public void add(final GameTestInfo testInfo) {
        this.testInfos.add(testInfo);
    }
    
    public void clear() {
        if (this.state != State.IDLE) {
            this.state = State.HALTING;
        }
        else {
            this.testInfos.clear();
            if (this.runner != null) {
                this.runner.stop();
                this.runner = null;
            }
        }
    }
    
    public void setRunner(final GameTestRunner runner) {
        if (this.runner != null) {
            Util.logAndPauseIfInIde("The runner was already set in GameTestTicker");
        }
        this.runner = runner;
    }
    
    public void tick() {
        if (this.runner != null) {
            this.state = State.RUNNING;
            this.testInfos.forEach(gameTestInfo -> gameTestInfo.tick(this.runner));
            this.testInfos.removeIf(GameTestInfo::isDone);
            final State state = this.state;
            this.state = State.IDLE;
            if (state == State.HALTING) {
                this.clear();
            }
        }
    }
    
    static {
        SINGLETON = new GameTestTicker();
        LOGGER = LogUtils.getLogger();
    }
    
    enum State
    {
        IDLE, 
        RUNNING, 
        HALTING;
    }
}
