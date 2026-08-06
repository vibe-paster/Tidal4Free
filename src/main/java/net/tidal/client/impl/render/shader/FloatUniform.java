package net.tidal.client.impl.render.shader;

import net.minecraft.client.gl.GlUniform;
import net.minecraft.client.gl.ShaderProgram;

public class FloatUniform extends Uniform<Float> {
   public FloatUniform(String name, float value) {
      super(name, value);
   }

   public void applyUniform(ShaderProgram program) {
      GlUniform uniform = program.getUniform(this.getName());
      if (uniform != null) {
         uniform.method_1251((Float)this.getValue());
      }

   }
}
