// 
// Decompiled by Procyon v0.6.0
// 

package co.aikar.timings;

import org.jetbrains.annotations.NotNull;
import co.aikar.util.JSONUtil;
import java.util.List;

class TimingData
{
    private final int id;
    private int count;
    private int lagCount;
    private long totalTime;
    private long lagTotalTime;
    private int curTickCount;
    private long curTickTotal;
    
    TimingData(final int id) {
        this.count = 0;
        this.lagCount = 0;
        this.totalTime = 0L;
        this.lagTotalTime = 0L;
        this.curTickCount = 0;
        this.curTickTotal = 0L;
        this.id = id;
    }
    
    private TimingData(final TimingData data) {
        this.count = 0;
        this.lagCount = 0;
        this.totalTime = 0L;
        this.lagTotalTime = 0L;
        this.curTickCount = 0;
        this.curTickTotal = 0L;
        this.id = data.id;
        this.totalTime = data.totalTime;
        this.lagTotalTime = data.lagTotalTime;
        this.count = data.count;
        this.lagCount = data.lagCount;
    }
    
    void add(final long diff) {
        ++this.curTickCount;
        this.curTickTotal += diff;
    }
    
    void processTick(final boolean violated) {
        this.totalTime += this.curTickTotal;
        this.count += this.curTickCount;
        if (violated) {
            this.lagTotalTime += this.curTickTotal;
            this.lagCount += this.curTickCount;
        }
        this.curTickTotal = 0L;
        this.curTickCount = 0;
    }
    
    void reset() {
        this.count = 0;
        this.lagCount = 0;
        this.curTickTotal = 0L;
        this.curTickCount = 0;
        this.totalTime = 0L;
        this.lagTotalTime = 0L;
    }
    
    @Override
    protected TimingData clone() {
        return new TimingData(this);
    }
    
    @NotNull
    List<Object> export() {
        final List<Object> list = JSONUtil.toArray(this.id, this.count, this.totalTime);
        if (this.lagCount > 0) {
            list.add(this.lagCount);
            list.add(this.lagTotalTime);
        }
        return list;
    }
    
    boolean hasData() {
        return this.count > 0;
    }
    
    long getTotalTime() {
        return this.totalTime;
    }
    
    int getCurTickCount() {
        return this.curTickCount;
    }
    
    void setCurTickCount(final int curTickCount) {
        this.curTickCount = curTickCount;
    }
    
    long getCurTickTotal() {
        return this.curTickTotal;
    }
    
    void setCurTickTotal(final long curTickTotal) {
        this.curTickTotal = curTickTotal;
    }
}
