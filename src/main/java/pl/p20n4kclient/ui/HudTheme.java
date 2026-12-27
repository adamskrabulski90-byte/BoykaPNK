package pl.p20n4kclient.ui;

public enum HudTheme {
   NEON_CYBER("Neon Cyber", -6467875, -16718337),
   HYPER_PINK("Hyper Pink", -53613, -8704833),
   SUNSET("Sunset Gold", -41346, -11930),
   TOXIC_ACID("Toxic Acid", -12976364, -16714284),
   AURORA_RGB("Aurora RGB", -16714284, -45715),
   CRIMSON("Crimson", -54700, -29630),
   EMERALD("Emerald", -16725933, -9834322),
   FROST("Frost", -14059009, -8333057),
   PODZIEMIA("Podziemia", -1710101, -54715);

   private final String displayName;
   private final int primaryColor;
   private final int secondaryColor;

   private HudTheme(String var3, int var4, int var5) {
      this.displayName = var3;
      this.primaryColor = var4;
      this.secondaryColor = var5;
   }

   public String getDisplayName() {
      return this.displayName;
   }

   public int getPrimaryColor() {
      return this.primaryColor;
   }

   public int getSecondaryColor() {
      return this.secondaryColor;
   }

   public HudTheme next() {
      HudTheme[] var1 = values();
      return var1[(this.ordinal() + 1) % var1.length];
   }

   public int interpolate(float var1) {
      float var2 = Math.max(0.0F, Math.min(1.0F, var1));
      int var3 = this.primaryColor >>> 24 & 255;
      int var4 = this.primaryColor >>> 16 & 255;
      int var5 = this.primaryColor >>> 8 & 255;
      int var6 = this.primaryColor & 255;
      int var7 = this.secondaryColor >>> 24 & 255;
      int var8 = this.secondaryColor >>> 16 & 255;
      int var9 = this.secondaryColor >>> 8 & 255;
      int var10 = this.secondaryColor & 255;
      int var11 = Math.round((float)var3 + (float)(var7 - var3) * var2);
      int var12 = Math.round((float)var4 + (float)(var8 - var4) * var2);
      int var13 = Math.round((float)var5 + (float)(var9 - var5) * var2);
      int var14 = Math.round((float)var6 + (float)(var10 - var6) * var2);
      return var11 << 24 | var12 << 16 | var13 << 8 | var14;
   }

   // $FF: synthetic method
   private static HudTheme[] $values() {
      return new HudTheme[]{NEON_CYBER, HYPER_PINK, SUNSET, TOXIC_ACID, AURORA_RGB, CRIMSON, EMERALD, FROST, PODZIEMIA};
   }
}
