package net.tidal.client.impl.imixin;

import net.minecraft.client.render.Camera;
import net.minecraft.client.util.Pool;

public interface IGameRenderer {
   Pool getPool();

   float invokeGetFov(Camera var1, float var2, boolean var3);
}
