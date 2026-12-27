package pl.p20n4kclient.modules;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import pl.p20n4kclient.P20n4kClientState;

public final class FriendManager {
   private static final Map<String, String> FRIENDS = new LinkedHashMap();

   private FriendManager() {
   }

   public static synchronized boolean isFriend(String var0) {
      return var0 != null && !var0.isBlank() ? FRIENDS.containsKey(var0.trim().toLowerCase(Locale.ROOT)) : false;
   }

   public static boolean isFriend(net.minecraft.entity.Entity var0) {
      boolean var10000;
      if (var0 instanceof net.minecraft.entity.player.PlayerEntity var1) {
         if (isFriend(var1.getGameProfile().getName())) {
            var10000 = true;
            return var10000;
         }
      }

      var10000 = false;
      return var10000;
   }

   public static boolean isFriendHighlighted(net.minecraft.entity.Entity var0) {
      return P20n4kClientState.FRIENDS.isEnabled() && P20n4kClientState.FRIENDS_GREEN.getValue() && isFriend(var0);
   }

   public static boolean shouldProtect(net.minecraft.entity.Entity var0) {
      return P20n4kClientState.FRIENDS.isEnabled() && P20n4kClientState.FRIENDS_PROTECT.getValue() && isFriend(var0);
   }

   public static synchronized boolean addFriend(String var0) {
      if (var0 == null) {
         return false;
      } else {
         String var1 = var0.trim();
         if (var1.isEmpty()) {
            return false;
         } else {
            String var2 = var1.toLowerCase(Locale.ROOT);
            if (FRIENDS.containsKey(var2)) {
               return false;
            } else {
               FRIENDS.put(var2, var1);
               return true;
            }
         }
      }
   }

   public static synchronized boolean removeFriend(String var0) {
      if (var0 != null && !var0.isBlank()) {
         return FRIENDS.remove(var0.trim().toLowerCase(Locale.ROOT)) != null;
      } else {
         return false;
      }
   }

   public static synchronized boolean toggleFriend(String var0) {
      if (isFriend(var0)) {
         removeFriend(var0);
         return false;
      } else {
         addFriend(var0);
         return true;
      }
   }

   public static synchronized void setFriends(List<String> var0) {
      FRIENDS.clear();
      if (var0 != null) {
         for(String var2 : var0) {
            addFriend(var2);
         }

      }
   }

   public static synchronized List<String> getFriends() {
      return new ArrayList(FRIENDS.values());
   }

   public static synchronized void clear() {
      FRIENDS.clear();
   }
}
