package pl.p20n4kclient;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class P20n4kActivationLogic {
   public static final long LOCKOUT_DURATION_MS = 60000L;
   private static final int ROUNDS = 5000;
   private static volatile long lockoutUntilMs = 0L;
   private static volatile int wrongAttempts = 0;
   private static final int[] K_MASK = new int[]{165, 92, 51, 145, 231, 40, 79, 210, 25, 134, 116, 11, 110, 179, 154, 85};
   private static final int[] S_DATA = new int[]{223, 109, 250, 197, 105, 58, 232, 177, 205, 143, 43, 233, 37, 43, 135, 149};
   private static final int[] D_DATA = new int[]{31, 217, 89, 74, 190, 152, 20, 106, 100, 57, 32, 70, 137, 106, 101, 206, 212, 80, 255, 161, 161, 22, 71, 147, 147, 43, 144, 42, 245, 39, 203, 140};

   private P20n4kActivationLogic() {
   }

   public static int recordWrongAttempt() {
      ++wrongAttempts;
      if (wrongAttempts == 1) {
         lockoutUntilMs = System.currentTimeMillis() + 60000L;
      }

      return wrongAttempts;
   }

   public static void triggerWrongAttemptLockout() {
      lockoutUntilMs = System.currentTimeMillis() + 60000L;
   }

   public static void clearLockout() {
      lockoutUntilMs = 0L;
      wrongAttempts = 0;
   }

   public static void resetAfterSecondFail() {
      lockoutUntilMs = 0L;
      wrongAttempts = 0;
   }

   public static int getWrongAttempts() {
      return wrongAttempts;
   }

   public static void restoreState(long var0, int var2) {
      wrongAttempts = Math.max(0, Math.min(2, var2));
      restoreLockoutUntil(var0);
   }

   public static void restoreLockoutUntil(long var0) {
      long var2 = System.currentTimeMillis();
      if (var0 > var2) {
         lockoutUntilMs = Math.min(var0, var2 + 60000L);
      } else {
         lockoutUntilMs = 0L;
      }

   }

   public static long getLockoutUntilMs() {
      return getRemainingLockoutMs() > 0L ? lockoutUntilMs : 0L;
   }

   public static long getRemainingLockoutMs() {
      long var0 = lockoutUntilMs - System.currentTimeMillis();
      if (var0 <= 0L) {
         lockoutUntilMs = 0L;
         return 0L;
      } else {
         return Math.min(60000L, var0);
      }
   }

   public static boolean isLockedOut() {
      return getRemainingLockoutMs() > 0L;
   }

   public static boolean isValidCode(String var0) {
      if (var0 == null) {
         return false;
      } else {
         String var1 = var0.trim();
         if (var1.isEmpty()) {
            return false;
         } else {
            byte[] var2 = unmask(S_DATA);
            byte[] var3 = unmask(D_DATA);
            byte[] var4 = deriveDigest(var1.getBytes(StandardCharsets.UTF_8), var2);
            return constantTimeEquals(var4, var3);
         }
      }
   }

   public static String computeMachineToken() {
      try {
         MessageDigest var0 = MessageDigest.getInstance("SHA-256");
         var0.update(unmask(D_DATA));
         String var10000 = System.getProperty("user.name", "");
         String var1 = var10000 + "|" + System.getProperty("user.home", "") + "|" + System.getProperty("os.name", "");
         var0.update(var1.getBytes(StandardCharsets.UTF_8));
         var0.update(unmask(S_DATA));
         return toHex(var0.digest());
      } catch (NoSuchAlgorithmException var2) {
         return "";
      }
   }

   public static boolean isValidMachineToken(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         String var1 = computeMachineToken();
         return !var1.isEmpty() && constantTimeEquals(var0.getBytes(StandardCharsets.UTF_8), var1.getBytes(StandardCharsets.UTF_8));
      } else {
         return false;
      }
   }

   private static byte[] deriveDigest(byte[] var0, byte[] var1) {
      try {
         MessageDigest var2 = MessageDigest.getInstance("SHA-256");
         byte[] var3 = new byte[var1.length + var0.length];
         System.arraycopy(var1, 0, var3, 0, var1.length);
         System.arraycopy(var0, 0, var3, var1.length, var0.length);
         var3 = var2.digest(var3);

         for(int var4 = 0; var4 < 5000; ++var4) {
            byte[] var5 = new byte[var3.length + var1.length];
            System.arraycopy(var3, 0, var5, 0, var3.length);
            System.arraycopy(var1, 0, var5, var3.length, var1.length);
            var3 = var2.digest(var5);
         }

         return var3;
      } catch (NoSuchAlgorithmException var6) {
         return new byte[0];
      }
   }

   private static byte[] unmask(int[] var0) {
      byte[] var1 = new byte[var0.length];

      for(int var2 = 0; var2 < var0.length; ++var2) {
         var1[var2] = (byte)(var0[var2] ^ K_MASK[var2 % K_MASK.length]);
      }

      return var1;
   }

   private static boolean constantTimeEquals(byte[] var0, byte[] var1) {
      if (var0 != null && var1 != null && var0.length == var1.length) {
         int var2 = 0;

         for(int var3 = 0; var3 < var0.length; ++var3) {
            var2 |= var0[var3] ^ var1[var3];
         }

         return var2 == 0;
      } else {
         return false;
      }
   }

   private static String toHex(byte[] var0) {
      StringBuilder var1 = new StringBuilder(var0.length * 2);

      for(byte var5 : var0) {
         var1.append(Character.forDigit(var5 >>> 4 & 15, 16));
         var1.append(Character.forDigit(var5 & 15, 16));
      }

      return var1.toString();
   }
}
