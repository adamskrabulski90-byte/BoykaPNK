package pl.p20n4kclient;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.p20n4kclient.modules.AhkScriptLogic;
import pl.p20n4kclient.modules.SpotifyLogic;

public class P20n4kClientMod implements ClientModInitializer {
   public static final String MOD_ID = "p20n4kclient";
   public static final String CLIENT_NAME = "p20n4k client";
   public static final Logger LOGGER = LoggerFactory.getLogger("p20n4kclient");

   public void onInitializeClient() {
      P20n4kConfig.load();
      AhkScriptLogic.reloadFromDisk(false);
      SpotifyLogic.onClientTick();
      LOGGER.info("p20n4k client 1.20.1 initialized (TikTok: p20n4k | YouTube: p20n4k).");
   }
}
