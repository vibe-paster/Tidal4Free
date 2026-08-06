package net.tidal.client.impl.imixin;

@IMixin
public interface IPlayerMoveC2SPacket {
   void setOnGround(boolean var1);

   void setX(double var1);

   void setY(double var1);

   void setZ(double var1);

   void setYaw(float var1);

   void setPitch(float var1);
}
