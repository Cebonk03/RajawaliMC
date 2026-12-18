// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft;

import java.util.Locale;
import com.mojang.logging.LogUtils;
import java.util.concurrent.CompletionException;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.charset.StandardCharsets;
import net.minecraft.util.FileUtil;
import java.time.temporal.TemporalAccessor;
import java.time.ZonedDateTime;
import org.apache.commons.io.IOUtils;
import java.io.Writer;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Iterator;
import org.apache.commons.lang3.ArrayUtils;
import java.util.function.Supplier;
import org.bukkit.craftbukkit.CraftCrashReport;
import io.papermc.paper.util.StacktraceDeobfuscator;
import com.google.common.collect.Lists;
import java.nio.file.Path;
import java.util.List;
import java.time.format.DateTimeFormatter;
import org.slf4j.Logger;

public class CrashReport
{
    private static final Logger LOGGER;
    private static final DateTimeFormatter DATE_TIME_FORMATTER;
    private final String title;
    private final Throwable exception;
    private final List<CrashReportCategory> details;
    private Path saveFile;
    private boolean trackingStackTrace;
    private StackTraceElement[] uncategorizedStackTrace;
    private final SystemReport systemReport;
    
    public CrashReport(final String title, final Throwable exception) {
        this.details = (List<CrashReportCategory>)Lists.newArrayList();
        this.trackingStackTrace = true;
        this.uncategorizedStackTrace = new StackTraceElement[0];
        this.systemReport = new SystemReport();
        StacktraceDeobfuscator.INSTANCE.deobfuscateThrowable(exception);
        this.title = title;
        this.exception = exception;
        this.systemReport.setDetail("CraftBukkit Information", new CraftCrashReport());
    }
    
    public String getTitle() {
        return this.title;
    }
    
    public Throwable getException() {
        return this.exception;
    }
    
    public String getDetails() {
        final StringBuilder stringBuilder = new StringBuilder();
        this.getDetails(stringBuilder);
        return stringBuilder.toString();
    }
    
    public void getDetails(final StringBuilder builder) {
        if ((this.uncategorizedStackTrace == null || this.uncategorizedStackTrace.length <= 0) && !this.details.isEmpty()) {
            this.uncategorizedStackTrace = ArrayUtils.subarray(this.details.get(0).getStacktrace(), 0, 1);
        }
        if (this.uncategorizedStackTrace != null && this.uncategorizedStackTrace.length > 0) {
            builder.append("-- Head --\n");
            builder.append("Thread: ").append(Thread.currentThread().getName()).append("\n");
            builder.append("Stacktrace:\n");
            for (final StackTraceElement stackTraceElement : this.uncategorizedStackTrace) {
                builder.append("\t").append("at ").append(stackTraceElement);
                builder.append("\n");
            }
            builder.append("\n");
        }
        for (final CrashReportCategory crashReportCategory : this.details) {
            crashReportCategory.getDetails(builder);
            builder.append("\n\n");
        }
        this.systemReport.appendToCrashReportString(builder);
    }
    
    public String getExceptionMessage() {
        StringWriter stringWriter = null;
        PrintWriter printWriter = null;
        Throwable throwable = this.exception;
        if (throwable.getMessage() == null) {
            if (throwable instanceof NullPointerException) {
                throwable = new NullPointerException(this.title);
            }
            else if (throwable instanceof StackOverflowError) {
                throwable = new StackOverflowError(this.title);
            }
            else if (throwable instanceof OutOfMemoryError) {
                throwable = new OutOfMemoryError(this.title);
            }
            throwable.setStackTrace(this.exception.getStackTrace());
        }
        String var4;
        try {
            stringWriter = new StringWriter();
            printWriter = new PrintWriter(stringWriter);
            throwable.printStackTrace(printWriter);
            var4 = stringWriter.toString();
        }
        finally {
            IOUtils.closeQuietly(stringWriter);
            IOUtils.closeQuietly(printWriter);
        }
        return var4;
    }
    
    public String getFriendlyReport(final ReportType type, final List<String> links) {
        final StringBuilder stringBuilder = new StringBuilder();
        type.appendHeader(stringBuilder, links);
        stringBuilder.append("Time: ");
        stringBuilder.append(CrashReport.DATE_TIME_FORMATTER.format(ZonedDateTime.now()));
        stringBuilder.append("\n");
        stringBuilder.append("Description: ");
        stringBuilder.append(this.title);
        stringBuilder.append("\n\n");
        stringBuilder.append(this.getExceptionMessage());
        stringBuilder.append("\n\nA detailed walkthrough of the error, its code path and all known details is as follows:\n");
        for (int i = 0; i < 87; ++i) {
            stringBuilder.append("-");
        }
        stringBuilder.append("\n\n");
        this.getDetails(stringBuilder);
        return stringBuilder.toString();
    }
    
    public String getFriendlyReport(final ReportType type) {
        return this.getFriendlyReport(type, List.of());
    }
    
    public Path getSaveFile() {
        return this.saveFile;
    }
    
    public boolean saveToFile(final Path path, final ReportType type, final List<String> links) {
        if (this.saveFile != null) {
            return false;
        }
        try {
            if (path.getParent() != null) {
                FileUtil.createDirectoriesSafe(path.getParent());
            }
            try (final Writer bufferedWriter = Files.newBufferedWriter(path, StandardCharsets.UTF_8, new OpenOption[0])) {
                bufferedWriter.write(this.getFriendlyReport(type, links));
            }
            this.saveFile = path;
            return true;
        }
        catch (final Throwable var9) {
            CrashReport.LOGGER.error("Could not save crash report to {}", path, var9);
            return false;
        }
    }
    
    public boolean saveToFile(final Path path, final ReportType type) {
        return this.saveToFile(path, type, List.of());
    }
    
    public SystemReport getSystemReport() {
        return this.systemReport;
    }
    
    public CrashReportCategory addCategory(final String name) {
        return this.addCategory(name, 1);
    }
    
    public CrashReportCategory addCategory(final String categoryName, final int stacktraceLength) {
        final CrashReportCategory crashReportCategory = new CrashReportCategory(categoryName);
        if (this.trackingStackTrace) {
            final int i = crashReportCategory.fillInStackTrace(stacktraceLength);
            final StackTraceElement[] stackTrace = this.exception.getStackTrace();
            StackTraceElement stackTraceElement = null;
            StackTraceElement stackTraceElement2 = null;
            final int i2 = stackTrace.length - i;
            if (i2 < 0) {
                CrashReport.LOGGER.error("Negative index in crash report handler ({}/{})", (Object)stackTrace.length, i);
            }
            if (stackTrace != null && 0 <= i2 && i2 < stackTrace.length) {
                stackTraceElement = stackTrace[i2];
                if (stackTrace.length + 1 - i < stackTrace.length) {
                    stackTraceElement2 = stackTrace[stackTrace.length + 1 - i];
                }
            }
            this.trackingStackTrace = crashReportCategory.validateStackTrace(stackTraceElement, stackTraceElement2);
            if (stackTrace != null && stackTrace.length >= i && 0 <= i2 && i2 < stackTrace.length) {
                System.arraycopy(stackTrace, 0, this.uncategorizedStackTrace = new StackTraceElement[i2], 0, this.uncategorizedStackTrace.length);
            }
            else {
                this.trackingStackTrace = false;
            }
        }
        this.details.add(crashReportCategory);
        return crashReportCategory;
    }
    
    public static CrashReport forThrowable(Throwable cause, final String description) {
        while (cause instanceof CompletionException && cause.getCause() != null) {
            cause = cause.getCause();
        }
        CrashReport report;
        if (cause instanceof final ReportedException reportedException) {
            report = reportedException.getReport();
        }
        else {
            report = new CrashReport(description, cause);
        }
        return report;
    }
    
    public static void preload() {
        new CrashReport("Don't panic!", new Throwable()).getFriendlyReport(ReportType.CRASH);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", Locale.ROOT);
    }
}
