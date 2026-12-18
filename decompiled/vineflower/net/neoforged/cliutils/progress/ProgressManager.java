package net.neoforged.cliutils.progress;

public interface ProgressManager {
   void setMaxProgress(int var1);

   void setProgress(int var1);

   void setPercentageProgress(double var1);

   void setStep(String var1);

   void setIndeterminate(boolean var1);
}
