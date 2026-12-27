package pl.p20n4kclient.settings;

public final class BooleanSetting extends ModuleSetting {
   private boolean value;

   public BooleanSetting(String var1, String var2, String var3, boolean var4) {
      super(var1, var2, var3);
      this.value = var4;
   }

   public boolean getValue() {
      return this.value;
   }

   public void setValue(boolean var1) {
      this.value = var1;
   }

   public boolean toggle() {
      this.value = !this.value;
      return this.value;
   }
}
