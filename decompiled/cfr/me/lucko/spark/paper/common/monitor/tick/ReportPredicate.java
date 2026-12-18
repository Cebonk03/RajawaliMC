/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.monitor.tick;

import net.kyori.adventure.text.Component;

public interface ReportPredicate {
    public boolean shouldReport(double var1, double var3, double var5);

    public Component monitoringStartMessage();

    public static final class DurationGt
    implements ReportPredicate {
        private final double threshold;

        public DurationGt(double threshold) {
            this.threshold = threshold;
        }

        @Override
        public boolean shouldReport(double duration, double increaseFromAvg, double percentageChange) {
            if (increaseFromAvg <= 0.0) {
                return false;
            }
            return duration > this.threshold;
        }

        @Override
        public Component monitoringStartMessage() {
            return Component.text("Starting now, any ticks with duration >" + this.threshold + " will be reported.");
        }
    }

    public static final class PercentageChangeGt
    implements ReportPredicate {
        private final double threshold;

        public PercentageChangeGt(double threshold) {
            this.threshold = threshold;
        }

        @Override
        public boolean shouldReport(double duration, double increaseFromAvg, double percentageChange) {
            if (increaseFromAvg <= 0.0) {
                return false;
            }
            return percentageChange > this.threshold;
        }

        @Override
        public Component monitoringStartMessage() {
            return Component.text("Starting now, any ticks with >" + this.threshold + "% increase in duration compared to the average will be reported.");
        }
    }
}

