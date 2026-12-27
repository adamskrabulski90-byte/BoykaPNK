package pl.p20n4kclient.ui;

public enum FontStyle {
   SMOOTH("Gładki"),
   MODERN("Nowoczesny"),
   CLASSIC("Klasyczny");

   private final String displayName;

   private FontStyle(String var3) {
      this.displayName = var3;
   }

   public String getDisplayName() {
      return this.displayName;
   }

   public FontStyle next() {
      FontStyle[] var1 = values();
      return var1[(this.ordinal() + 1) % var1.length];
   }

   // $FF: synthetic method
   private static FontStyle[] $values() {
      return new FontStyle[]{SMOOTH, MODERN, CLASSIC};
   }
}
