package net.tidal.loader;

import java.io.InputStream;
import java.util.List;
import java.util.Set;
import net.tidal.loader.session.UserSession;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public class Loader implements IMixinConfigPlugin {
   private static final Logger LOGGER = LogManager.getLogger("Tidal");
   public static final String VERSION = "r1.0.2";
   public static UserSession SESSION;

   public native void onLoad(String var1);

   public native String getRefMapperConfig();

   public native boolean shouldApplyMixin(String var1, String var2);

   public native void acceptTargets(Set<String> var1, Set<String> var2);

   public native List<String> getMixins();

   public native void preApply(String var1, ClassNode var2, String var3, IMixinInfo var4);

   public native void postApply(String var1, ClassNode var2, String var3, IMixinInfo var4);

   private static native Object performVersionCheck(Object var0);

   public static native Object showErrorWindow(Object var0);

   public static void info(String message) {
      LOGGER.info(String.format("[Tidal] %s", message));
   }

   public static void info(String message, Object... params) {
      LOGGER.info(String.format("[Tidal] %s", message), params);
   }

   public static void error(String message) {
      LOGGER.error(String.format("[Tidal] %s", message));
   }

   public static void error(String message, Object... params) {
      LOGGER.error(String.format("[Tidal] %s", message), params);
   }

   public static InputStream getResource(String name) {
      InputStream is;
      return (is = (InputStream)getResourceInternal(name)) != null ? is : Loader.class.getClassLoader().getResourceAsStream(name);
   }

   private static native Object getResourceInternal(Object var0);

   static {
      info("Loading Tidal...");
   }
}
