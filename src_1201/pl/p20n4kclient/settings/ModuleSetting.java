package pl.p20n4kclient.settings;

public abstract class ModuleSetting {
   private final String id;
   private final String name;
   private final String description;

   protected ModuleSetting(String var1, String var2, String var3) {
      this.id = var1;
      this.name = var2;
      this.description = var3;
   }

   public String getId() {
      return this.id;
   }

   public String getName() {
      return this.name;
   }

   public String getDescription() {
      return this.description;
   }
}
