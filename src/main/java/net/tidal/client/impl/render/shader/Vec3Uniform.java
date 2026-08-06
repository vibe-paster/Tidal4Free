package net.tidal.client.impl.render.shader;

import net.minecraft.client.gl.ShaderProgram;

public class Vec3Uniform extends Uniform<float[]> {
   public Vec3Uniform(String name, float x, float y, float z) {
      super(name, new float[]{x, y, z});
   }

   public void applyUniform(ShaderProgram program) {
      program.getUniform(this.getName()).method_1249(((float[])this.getValue())[0], ((float[])this.getValue())[1], ((float[])this.getValue())[2]);
   }
}
