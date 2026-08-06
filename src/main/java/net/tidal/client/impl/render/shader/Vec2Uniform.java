package net.tidal.client.impl.render.shader;

import net.minecraft.client.gl.ShaderProgram;

public class Vec2Uniform extends Uniform<float[]> {
   public Vec2Uniform(String name, float x, float y) {
      super(name, new float[]{x, y});
   }

   public void applyUniform(ShaderProgram program) {
      program.getUniform(this.getName()).method_1255(((float[])this.getValue())[0], ((float[])this.getValue())[1]);
   }
}
