package pl.p20n4kclient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.option.KeyBinding;
import pl.p20n4kclient.settings.ModuleSetting;

public final class ClientModule {
   private final String id;
   private final String name;
   private final String description;
   private final net.minecraft.client.option.KeyBinding keyBinding;
   private final Runnable onEnable;
   private final Runnable onDisable;
   private final List<ModuleSetting> settings;
   private boolean enabled;
   private boolean keyWasDown;
   private float toggleAnim;
   private float hoverAnim;
   private float clickPulse;

   public ClientModule(String var1, String var2, String var3, net.minecraft.client.option.KeyBinding var4, boolean var5, Runnable var6) {
      this(var1, var2, var3, var4, var5, (Runnable)null, var6);
   }

   public ClientModule(String var1, String var2, String var3, net.minecraft.client.option.KeyBinding var4, boolean var5, Runnable var6, Runnable var7) {
      this.settings = new ArrayList();
      this.id = var1;
      this.name = var2;
      this.description = var3;
      this.keyBinding = var4;
      this.enabled = var5;
      this.toggleAnim = var5 ? 1.0F : 0.0F;
      this.onEnable = var6;
      this.onDisable = var7;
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

   public net.minecraft.client.option.KeyBinding getKeyBinding() {
      return this.keyBinding;
   }

   public <T extends ModuleSetting> T addSetting(T var1) {
      this.settings.add(var1);
      return (T)var1;
   }

   public List<ModuleSetting> getSettings() {
      return Collections.unmodifiableList(this.settings);
   }

   public boolean hasSettings() {
      return !this.settings.isEmpty();
   }

   public boolean isEnabled() {
      return this.enabled && P20n4kClientState.isActivated();
   }

   public boolean isRawEnabled() {
      return this.enabled;
   }

   public void setEnabled(boolean var1) {
      if (this.enabled != var1) {
         this.enabled = var1;
         this.clickPulse = 1.0F;
         if (var1 && this.onEnable != null) {
            this.onEnable.run();
         } else if (!var1 && this.onDisable != null) {
            this.onDisable.run();
         }

      }
   }

   public boolean toggle() {
      this.setEnabled(!this.enabled);
      return this.enabled;
   }

   public void triggerClickPulse() {
      this.clickPulse = 1.0F;
   }

   public float updateToggleAnim(float var1) {
      float var2 = this.enabled ? 1.0F : 0.0F;
      float var3 = 1.0F - (float)Math.exp((double)-16.0F * (double)var1);
      this.toggleAnim += (var2 - this.toggleAnim) * var3;
      if (Math.abs(var2 - this.toggleAnim) < 0.005F) {
         this.toggleAnim = var2;
      }

      return this.toggleAnim;
   }

   public float updateHoverAnim(boolean var1, float var2) {
      float var3 = var1 ? 1.0F : 0.0F;
      float var4 = 1.0F - (float)Math.exp((double)-18.0F * (double)var2);
      this.hoverAnim += (var3 - this.hoverAnim) * var4;
      return this.hoverAnim;
   }

   public float updateClickPulse(float var1) {
      if (this.clickPulse <= 0.005F) {
         this.clickPulse = 0.0F;
         return 0.0F;
      } else {
         float var2 = (float)Math.exp((double)-10.0F * (double)var1);
         this.clickPulse *= var2;
         return this.clickPulse;
      }
   }

   public boolean isKeyWasDown() {
      return this.keyWasDown;
   }

   public void setKeyWasDown(boolean var1) {
      this.keyWasDown = var1;
   }

   public String getBoundKeyShortLabel() {
      return this.keyBinding.isUnbound() ? "BRAK" : this.keyBinding.getBoundKeyLocalizedText().getString().toUpperCase();
   }
}
