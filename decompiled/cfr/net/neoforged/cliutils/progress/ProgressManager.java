/*
 * Decompiled with CFR 0.152.
 */
package net.neoforged.cliutils.progress;

public interface ProgressManager {
    public void setMaxProgress(int var1);

    public void setProgress(int var1);

    public void setPercentageProgress(double var1);

    public void setStep(String var1);

    public void setIndeterminate(boolean var1);
}

