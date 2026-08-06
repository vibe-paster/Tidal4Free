package net.tidal.client.impl.render.shader;

import net.minecraft.client.gl.ShaderProgram;

public class Vec4Uniform extends Uniform<float[]> {
   public Vec4Uniform(String name, float r, float g, float b, float a) {
      super(name, new float[]{r, g, b, a});
   }

   public void applyUniform(ShaderProgram program) {
      program.getUniform(this.getName()).method_35657(((float[])this.getValue())[0], ((float[])this.getValue())[1], ((float[])this.getValue())[2], ((float[])this.getValue())[3]);
   }
}
