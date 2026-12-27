package pl.p20n4kclient.modules;

public final class PacketSafety {
   private static final int MAX_SAFE_ACTIONS_PER_SECOND = 24;
   private static final long WINDOW_NS = 1000000000L;
   private static final long[] TIMESTAMPS = new long[24];
   private static int head;
   private static int count;

   private PacketSafety() {
   }

   public static synchronized void reset() {
      head = 0;
      count = 0;
   }

   public static synchronized boolean tryConsumeAction(boolean var0) {
      long var1 = System.nanoTime();
      pruneExpired(var1);
      if (var0 && count >= 24) {
         return false;
      } else {
         if (count < 24) {
            int var3 = (head + count) % 24;
            TIMESTAMPS[var3] = var1;
            ++count;
         } else {
            TIMESTAMPS[head] = var1;
            head = (head + 1) % 24;
         }

         return true;
      }
   }

   private static void pruneExpired(long var0) {
      while(count > 0 && var0 - TIMESTAMPS[head] >= 1000000000L) {
         head = (head + 1) % 24;
         --count;
      }

   }
}
