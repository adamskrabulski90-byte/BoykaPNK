package pl.p20n4kclient.settings;

import java.util.function.Function;

public final class EnumSetting<T extends Enum<T>> extends ModuleSetting {
   private final Class<T> enumClass;
   private final Function<T, String> labelProvider;
   private T value;

   public EnumSetting(String var1, String var2, String var3, Class<T> var4, T var5, Function<T, String> var6) {
      super(var1, var2, var3);
      this.enumClass = var4;
      this.value = var5;
      this.labelProvider = var6;
   }

   public T getValue() {
      return this.value;
   }

   public void setValue(T var1) {
      if (var1 != null) {
         this.value = var1;
      }

   }

   public void setByName(String var1) {
      if (var1 != null) {
         try {
            this.value = Enum.valueOf(this.enumClass, var1);
         } catch (IllegalArgumentException var3) {
         }

      }
   }

   public T cycle() {
      Enum[] var1 = (Enum[])this.enumClass.getEnumConstants();
      int var2 = (this.value.ordinal() + 1) % var1.length;
      this.value = (T)var1[var2];
      return this.value;
   }

   public String getDisplayLabel() {
      return (String)this.labelProvider.apply(this.value);
   }
}
