// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft;

import java.util.Objects;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Iterator;
import io.papermc.paper.util.StacktraceDeobfuscator;
import net.minecraft.core.SectionPos;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelHeightAccessor;
import java.util.Locale;
import com.google.common.collect.Lists;
import java.util.List;

public class CrashReportCategory
{
    private final String title;
    private final List<Entry> entries;
    private StackTraceElement[] stackTrace;
    
    public CrashReportCategory(final String title) {
        this.entries = (List<Entry>)Lists.newArrayList();
        this.stackTrace = new StackTraceElement[0];
        this.title = title;
    }
    
    public static String formatLocation(final double x, final double y, final double z) {
        return String.format(Locale.ROOT, "%.2f,%.2f,%.2f", x, y, z);
    }
    
    public static String formatLocation(final LevelHeightAccessor level, final double x, final double y, final double z) {
        return String.format(Locale.ROOT, "%.2f,%.2f,%.2f - %s", x, y, z, formatLocation(level, BlockPos.containing(x, y, z)));
    }
    
    public static String formatLocation(final LevelHeightAccessor level, final BlockPos pos) {
        return formatLocation(level, pos.getX(), pos.getY(), pos.getZ());
    }
    
    public static String formatLocation(final LevelHeightAccessor level, final int x, final int y, final int z) {
        final StringBuilder stringBuilder = new StringBuilder();
        try {
            stringBuilder.append(String.format(Locale.ROOT, "World: (%d,%d,%d)", x, y, z));
        }
        catch (final Throwable var19) {
            stringBuilder.append("(Error finding world loc)");
        }
        stringBuilder.append(", ");
        try {
            final int sectionPosX = SectionPos.blockToSectionCoord(x);
            final int sectionPosY = SectionPos.blockToSectionCoord(y);
            final int sectionPosZ = SectionPos.blockToSectionCoord(z);
            final int i = x & 0xF;
            final int i2 = y & 0xF;
            final int i3 = z & 0xF;
            final int blockPosX = SectionPos.sectionToBlockCoord(sectionPosX);
            final int minY = level.getMinY();
            final int blockPosZ = SectionPos.sectionToBlockCoord(sectionPosZ);
            final int i4 = SectionPos.sectionToBlockCoord(sectionPosX + 1) - 1;
            final int maxY = level.getMaxY();
            final int i5 = SectionPos.sectionToBlockCoord(sectionPosZ + 1) - 1;
            stringBuilder.append(String.format(Locale.ROOT, "Section: (at %d,%d,%d in %d,%d,%d; chunk contains blocks %d,%d,%d to %d,%d,%d)", i, i2, i3, sectionPosX, sectionPosY, sectionPosZ, blockPosX, minY, blockPosZ, i4, maxY, i5));
        }
        catch (final Throwable var20) {
            stringBuilder.append("(Error finding chunk loc)");
        }
        stringBuilder.append(", ");
        try {
            final int sectionPosX = x >> 9;
            final int sectionPosY = z >> 9;
            final int sectionPosZ = sectionPosX << 5;
            final int i = sectionPosY << 5;
            final int i2 = (sectionPosX + 1 << 5) - 1;
            final int i3 = (sectionPosY + 1 << 5) - 1;
            final int blockPosX = sectionPosX << 9;
            final int minY = level.getMinY();
            final int blockPosZ = sectionPosY << 9;
            final int i4 = (sectionPosX + 1 << 9) - 1;
            final int maxY = level.getMaxY();
            final int i5 = (sectionPosY + 1 << 9) - 1;
            stringBuilder.append(String.format(Locale.ROOT, "Region: (%d,%d; contains chunks %d,%d to %d,%d, blocks %d,%d,%d to %d,%d,%d)", sectionPosX, sectionPosY, sectionPosZ, i, i2, i3, blockPosX, minY, blockPosZ, i4, maxY, i5));
        }
        catch (final Throwable var21) {
            stringBuilder.append("(Error finding world loc)");
        }
        return stringBuilder.toString();
    }
    
    public CrashReportCategory setDetail(final String name, final CrashReportDetail<String> detail) {
        try {
            this.setDetail(name, detail.call());
        }
        catch (final Throwable var4) {
            this.setDetailError(name, var4);
        }
        return this;
    }
    
    public CrashReportCategory setDetail(final String sectionName, final Object value) {
        this.entries.add(new Entry(sectionName, value));
        return this;
    }
    
    public void setDetailError(final String sectionName, final Throwable throwable) {
        this.setDetail(sectionName, throwable);
    }
    
    public int fillInStackTrace(final int size) {
        final StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        if (stackTrace.length <= 0) {
            return 0;
        }
        System.arraycopy(stackTrace, 3 + size, this.stackTrace = new StackTraceElement[stackTrace.length - 3 - size], 0, this.stackTrace.length);
        this.stackTrace = StacktraceDeobfuscator.INSTANCE.deobfuscateStacktrace(this.stackTrace);
        return this.stackTrace.length;
    }
    
    public boolean validateStackTrace(final StackTraceElement s1, final StackTraceElement s2) {
        if (this.stackTrace.length == 0 || s1 == null) {
            return false;
        }
        final StackTraceElement stackTraceElement = this.stackTrace[0];
        if (stackTraceElement.isNativeMethod() != s1.isNativeMethod() || !stackTraceElement.getClassName().equals(s1.getClassName()) || !stackTraceElement.getFileName().equals(s1.getFileName()) || !stackTraceElement.getMethodName().equals(s1.getMethodName())) {
            return false;
        }
        if (s2 != null != this.stackTrace.length > 1) {
            return false;
        }
        if (s2 != null && !this.stackTrace[1].equals(s2)) {
            return false;
        }
        this.stackTrace[0] = s1;
        return true;
    }
    
    public void trimStacktrace(final int amount) {
        final StackTraceElement[] stackTraceElements = new StackTraceElement[this.stackTrace.length - amount];
        System.arraycopy(this.stackTrace, 0, stackTraceElements, 0, stackTraceElements.length);
        this.stackTrace = stackTraceElements;
    }
    
    public void getDetails(final StringBuilder builder) {
        builder.append("-- ").append(this.title).append(" --\n");
        builder.append("Details:");
        for (final Entry entry : this.entries) {
            builder.append("\n\t");
            builder.append(entry.getKey());
            builder.append(": ");
            builder.append(entry.getValue());
        }
        if (this.stackTrace != null && this.stackTrace.length > 0) {
            builder.append("\nStacktrace:");
            for (final StackTraceElement stackTraceElement : this.stackTrace) {
                builder.append("\n\tat ");
                builder.append(stackTraceElement);
            }
        }
    }
    
    public StackTraceElement[] getStacktrace() {
        return this.stackTrace;
    }
    
    public static void populateBlockDetails(final CrashReportCategory category, final LevelHeightAccessor level, final BlockPos pos, final BlockState state) {
        final String name = "Block";
        Objects.requireNonNull(state);
        category.setDetail(name, state::toString);
        populateBlockLocationDetails(category, level, pos);
    }
    
    public static CrashReportCategory populateBlockLocationDetails(final CrashReportCategory category, final LevelHeightAccessor level, final BlockPos pos) {
        return category.setDetail("Block location", () -> formatLocation(level, pos));
    }
    
    static class Entry
    {
        private final String key;
        private final String value;
        
        public Entry(final String key, final Object value) {
            this.key = key;
            if (value == null) {
                this.value = "~~NULL~~";
            }
            else if (value instanceof final Throwable throwable) {
                this.value = "~~ERROR~~ " + throwable.getClass().getSimpleName() + ": " + throwable.getMessage();
            }
            else {
                this.value = value.toString();
            }
        }
        
        public String getKey() {
            return this.key;
        }
        
        public String getValue() {
            return this.value;
        }
    }
}
