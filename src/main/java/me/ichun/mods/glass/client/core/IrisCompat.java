package me.ichun.mods.glass.client.core;

import java.lang.reflect.Method;

/**
 * Soft Iris integration (no compile-time dependency).
 *
 * While an Iris shader pack is active, Iris replaces every unmapped pipeline's shaders and skips the draw
 * ("no Iris shader mapping for pipeline ..."), so the feed could never be shown. Feed passes are therefore
 * disabled while a pack is in use, which also avoids paying for passes nobody can see.
 */
public class IrisCompat {
   private static boolean resolved;
   private static Object api;
   private static Method inUse;

   public static boolean shaderPackActive() {
      if (!resolved) {
         resolved = true;
         try {
            Class<?> apiClass = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            api = apiClass.getMethod("getInstance").invoke(null);
            inUse = apiClass.getMethod("isShaderPackInUse");
         } catch (Throwable t) {
            api = null; // Iris not installed (or API changed): behave as if no pack is active
         }
      }

      if (api == null || inUse == null) {
         return false;
      }

      try {
         return (Boolean)inUse.invoke(api);
      } catch (Throwable t) {
         return false;
      }
   }
}
