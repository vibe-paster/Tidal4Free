package net.tidal.loader.mixin;

import java.io.IOException;
import java.io.InputStream;
import net.fabricmc.loader.impl.launch.knot.MixinServiceKnot;

public final class MixinServiceExt extends MixinServiceKnot {
   public byte[] getClassBytes(String name, boolean runTransformers) throws ClassNotFoundException, IOException {
      byte[] bytes;
      return (bytes = (byte[])this.getInternalClassBytes(name)) != null ? bytes : super.getClassBytes(name, runTransformers);
   }

   public InputStream getResourceAsStream(String name) {
      InputStream is;
      return (is = (InputStream)this.getInternalInputStream(name)) != null ? is : super.getResourceAsStream(name);
   }

   private native Object getInternalClassBytes(Object var1);

   private native Object getInternalInputStream(Object var1);
}
