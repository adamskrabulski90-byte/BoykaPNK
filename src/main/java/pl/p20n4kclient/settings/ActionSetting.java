package pl.p20n4kclient.settings;

public final class ActionSetting extends ModuleSetting {
   private final String buttonLabel;
   private final Runnable action;

   public ActionSetting(String var1, String var2, String var3, String var4, Runnable var5) {
      super(var1, var2, var3);
      this.buttonLabel = var4;
      this.action = var5;
   }

   public String getButtonLabel() {
      return this.buttonLabel;
   }

   public void trigger() {
      if (this.action != null) {
         this.action.run();
      }

   }
}
