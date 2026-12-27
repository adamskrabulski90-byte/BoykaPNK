package pl.p20n4kclient.settings;

import java.util.Locale;

public final class FloatSetting extends ModuleSetting {
   private final float min;
   private final float max;
   private final float step;
   private final String suffix;
   private final boolean percentage;
   private final boolean integerDisplay;
   private float value;

   public FloatSetting(String var1, String var2, String var3, float var4, float var5, float var6, float var7, String var8, boolean var9, boolean var10) {
      super(var1, var2, var3);
      this.min = var4;
      this.max = var5;
      this.step = var6;
      this.suffix = var8;
      this.percentage = var9;
      this.integerDisplay = var10;
      this.setValue(var7);
   }

   public float getValue() {
      return this.value;
   }

   public float getMin() {
      return this.min;
   }

   public float getMax() {
      return this.max;
   }

   public float getNormalized() {
      return this.max <= this.min ? 0.0F : (this.value - this.min) / (this.max - this.min);
   }

   public void setFromNormalized(float var1) {
      float var2 = Math.max(0.0F, Math.min(1.0F, var1));
      this.setValue(this.min + var2 * (this.max - this.min));
   }

   public void setValue(float var1) {
      float var2 = Math.max(this.min, Math.min(this.max, var1));
      if (this.step > 0.0F) {
         var2 = (float)Math.round((var2 - this.min) / this.step) * this.step + this.min;
         var2 = Math.max(this.min, Math.min(this.max, var2));
      }

      this.value = var2;
   }

   public String formatValue() {
      if (this.percentage) {
         int var2 = Math.round(this.value * 100.0F);
         return var2 + this.suffix;
      } else if (this.integerDisplay) {
         int var1 = Math.round(this.value);
         return var1 + this.suffix;
      } else {
         String var10000 = String.format(Locale.US, "%.2f", this.value).replaceAll("0+$", "").replaceAll("\\.$", "");
         return var10000 + this.suffix;
      }
   }
}
