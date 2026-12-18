package net.minecraft.world.attribute;

// $VF: synthetic class
final class WeatherAttributes$$Lambda implements EnvironmentAttributeLayer.TimeBased {
   private final WeatherAttributes.WeatherAccess arg$1;
   private final EnvironmentAttributeMap.Entry arg$2;
   private final EnvironmentAttribute arg$3;
   private final EnvironmentAttributeMap.Entry arg$4;

   private WeatherAttributes$$Lambda(
      WeatherAttributes.WeatherAccess var1, EnvironmentAttributeMap.Entry var2, EnvironmentAttribute var3, EnvironmentAttributeMap.Entry var4
   ) {
      this.arg$1 = var1;
      this.arg$2 = var2;
      this.arg$3 = var3;
      this.arg$4 = var4;
   }

   @Override
   public Object applyTimeBased(Object var1, int var2) {
      return WeatherAttributes.lambda$addLayer$0(this.arg$1, this.arg$2, this.arg$3, this.arg$4, var1, var2);
   }
}
