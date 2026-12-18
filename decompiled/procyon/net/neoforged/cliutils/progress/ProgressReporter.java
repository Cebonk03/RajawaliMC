// 
// Decompiled by Procyon v0.6.0
// 

package net.neoforged.cliutils.progress;

import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLConnection;
import java.io.PrintStream;
import java.text.DecimalFormat;

public class ProgressReporter implements ProgressManager
{
    public static final String MODIFIER_KEY = "progressmanager";
    public static final String ENABLED_PROPERTY = "net.neoforged.progressmanager.enabled";
    private static final DecimalFormat TWO_DECIMALS;
    protected final boolean enabled;
    protected final PrintStream output;
    
    public ProgressReporter(final boolean enabled, final PrintStream output) {
        this.enabled = enabled;
        this.output = output;
    }
    
    public static ProgressReporter getDefault() {
        return new ProgressReporter(Boolean.getBoolean("net.neoforged.progressmanager.enabled"), System.err);
    }
    
    @Override
    public void setMaxProgress(final int maxProgress) {
        this.write(ProgressActionType.MAX_PROGRESS, String.valueOf(maxProgress));
    }
    
    @Override
    public void setProgress(final int progress) {
        this.write(ProgressActionType.PROGRESS, String.valueOf(progress));
    }
    
    @Override
    public void setPercentageProgress(final double progress) {
        this.write(ProgressActionType.PROGRESS, ProgressReporter.TWO_DECIMALS.format(progress) + "%");
    }
    
    @Override
    public void setStep(final String name) {
        this.write(ProgressActionType.STEP, name);
    }
    
    @Override
    public void setIndeterminate(final boolean indeterminate) {
        this.write(ProgressActionType.INDETERMINATE, String.valueOf(indeterminate));
    }
    
    protected void write(final ProgressActionType type, final String value) {
        if (!this.enabled) {
            return;
        }
        try {
            this.output.println(String.format("\u001b[%s;%s %s", "progressmanager", type.identifier, value));
        }
        catch (final Exception exception) {
            exception.printStackTrace(System.err);
            System.err.println("Failed to write progress: " + exception);
        }
    }
    
    public InputStream wrapDownload(final URLConnection connection) throws IOException {
        connection.connect();
        this.setMaxProgress(connection.getContentLength());
        return this.wrapDownload(connection.getInputStream());
    }
    
    public InputStream wrapDownload(final InputStream in) {
        return new FilterInputStream(in) {
            private int nread = 0;
            
            @Override
            public int read() throws IOException {
                final int c = this.in.read();
                if (c >= 0) {
                    ProgressReporter.this.setProgress(++this.nread);
                }
                return c;
            }
            
            @Override
            public int read(final byte[] b) throws IOException {
                final int nr = this.in.read(b);
                if (nr > 0) {
                    ProgressReporter.this.setProgress(this.nread += nr);
                }
                return nr;
            }
            
            @Override
            public int read(final byte[] b, final int off, final int len) throws IOException {
                final int nr = this.in.read(b, off, len);
                if (nr > 0) {
                    ProgressReporter.this.setProgress(this.nread += nr);
                }
                return nr;
            }
            
            @Override
            public long skip(final long n) throws IOException {
                final long nr = this.in.skip(n);
                if (nr > 0L) {
                    ProgressReporter.this.setProgress(this.nread += (int)nr);
                }
                return nr;
            }
        };
    }
    
    static {
        TWO_DECIMALS = new DecimalFormat("#.00");
    }
}
