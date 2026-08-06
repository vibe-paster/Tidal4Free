package net.tidal.client.impl.render.shader;

import net.minecraft.client.gl.ShaderProgram;

public class IntUniform extends Uniform<Integer> {
   public IntUniform(String name, int value) {
      super(name, value);
   }

   public void applyUniform(ShaderProgram program) {
      program.getUniform(this.getName()).method_35649((Integer)this.getValue());
   }
}
