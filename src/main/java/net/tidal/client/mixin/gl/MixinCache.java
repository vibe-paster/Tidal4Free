package net.tidal.client.mixin.gl;

import net.minecraft.client.gl.CompiledShader;
import net.minecraft.client.gl.Defines;
import net.minecraft.client.gl.ShaderLoader;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.ShaderProgramDefinition;
import net.minecraft.client.gl.ShaderProgramKey;
import net.minecraft.client.gl.CompiledShader.Type;
import net.minecraft.util.Identifier;
import net.tidal.client.impl.render.Programs;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ShaderLoader.Cache.class})
public abstract class MixinCache {
   @Shadow
   protected abstract CompiledShader method_63522(Identifier var1, CompiledShader.Type var2, Defines var3) throws ShaderLoader.LoadException;

   @Inject(
      method = {"loadProgram"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void hookLoadProgram(ShaderProgramKey key, CallbackInfoReturnable<ShaderProgram> cir) {
      if (key == Programs.LIGHTMAP_KEY) {
         cir.cancel();
         ShaderProgramDefinition lightmapDefinition = Programs.LIGHTMAP_PROGRAM;
         Defines defines = lightmapDefinition.defines().withMerged(key.defines());

         try {
            CompiledShader compiledShader = this.method_63522(lightmapDefinition.vertex(), Type.VERTEX, defines);
            CompiledShader compiledShader2 = this.method_63522(lightmapDefinition.fragment(), Type.FRAGMENT, defines);
            cir.setReturnValue(ShaderLoader.createProgram(key, lightmapDefinition, compiledShader, compiledShader2));
         } catch (ShaderLoader.LoadException e) {
            e.printStackTrace();
         }
      }

   }
}
