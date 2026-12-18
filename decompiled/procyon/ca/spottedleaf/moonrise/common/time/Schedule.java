// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.common.time;

public final class Schedule
{
    private long lastPeriod;
    
    public Schedule(final long firstPeriod) {
        this.lastPeriod = firstPeriod;
    }
    
    public void setLastPeriod(final long value) {
        this.lastPeriod = value;
    }
    
    public long getLastPeriod() {
        return this.lastPeriod;
    }
    
    public long getPeriodsAhead(final long periodLength, final long time) {
        final long difference = time - this.lastPeriod;
        final long ret = Math.abs(difference) / periodLength;
        return (difference >= 0L) ? ret : (-ret);
    }
    
    public long getDeadline(final long periodLength) {
        return this.lastPeriod + periodLength;
    }
    
    public void setNextPeriod(final long nextPeriod, final long periodLength) {
        this.lastPeriod = nextPeriod - periodLength;
    }
    
    public void advanceBy(final long periods, final long periodLength) {
        this.lastPeriod += periods * periodLength;
    }
    
    public void setPeriodsAhead(final long periodsToBeAhead, final long periodLength, final long time) {
        final long periodsAhead = this.getPeriodsAhead(periodLength, time);
        final long periodsToAdd = periodsToBeAhead - periodsAhead;
        this.lastPeriod -= periodsToAdd * periodLength;
    }
}
