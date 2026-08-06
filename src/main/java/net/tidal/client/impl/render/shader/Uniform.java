package net.tidal.client.impl.render.shader;

import lombok.Generated;
import net.minecraft.client.gl.ShaderProgram;

public abstract class Uniform<T> {
   private final String name;
   private T value;

   protected Uniform(String name, T value) {
      this.name = name;
      this.value = value;
   }

   public abstract void applyUniform(ShaderProgram var1);

   @Generated
   public String getName() {
      return this.name;
   }

   @Generated
   public T getValue() {
      return this.value;
   }

   @Generated
   public void setValue(T value) {
      this.value = value;
   }
}
