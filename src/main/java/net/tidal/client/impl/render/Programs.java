package net.tidal.client.impl.render;

import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.gl.Defines;
import net.minecraft.client.gl.ShaderProgramDefinition;
import net.minecraft.client.gl.ShaderProgramKey;
import net.minecraft.client.render.RenderPhase;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;

public class Programs {
   public static final RenderPhase.ShaderProgram GLINT_PROGRAM;
   public static final ShaderProgramKey GUI_FILL_KEY;
   public static final RenderPhase.ShaderProgram GUI_FILL_PROGRAM;
   public static final ShaderProgramKey LIGHTMAP_KEY;
   public static final ShaderProgramDefinition LIGHTMAP_PROGRAM;

   private static ShaderProgramDefinition.Uniform uniform(String name, String type, int count, Float... values) {
      return new ShaderProgramDefinition.Uniform(name, type, count, Arrays.asList(values));
   }

   static {
      GLINT_PROGRAM = new RenderPhase.ShaderProgram(new ShaderProgramKey(Identifier.of("tidal", "core/glint"), VertexFormats.POSITION_TEXTURE_COLOR, Defines.EMPTY));
      GUI_FILL_KEY = new ShaderProgramKey(Identifier.of("tidal", "core/gui_fill"), VertexFormats.POSITION_COLOR, Defines.EMPTY);
      GUI_FILL_PROGRAM = new RenderPhase.ShaderProgram(GUI_FILL_KEY);
      LIGHTMAP_KEY = new ShaderProgramKey(Identifier.of("tidal", "lightmap"), VertexFormats.BLIT_SCREEN, Defines.EMPTY);
      LIGHTMAP_PROGRAM = new ShaderProgramDefinition(Identifier.ofVanilla("core/blit_screen"), Identifier.of("tidal", "core/lightmap"), Lists.newArrayList(), List.of(uniform("AmbientLightFactor", "float", 1, 1.0F), uniform("SkyFactor", "float", 1, 1.0F), uniform("BlockFactor", "float", 1, 1.0F), uniform("UseBrightLightmap", "int", 1, 0.0F), uniform("SkyLightColor", "float", 3, 1.0F, 1.0F, 1.0F), uniform("NightVisionFactor", "float", 1, 0.0F), uniform("DarknessScale", "float", 1, 0.0F), uniform("DarkenWorldFactor", "float", 1, 0.0F), uniform("BrightnessFactor", "float", 1, 1.0F), uniform("CustomLightColor", "float", 3, 1.0F, 1.0F, 1.0F), uniform("CustomLightStrength", "float", 1, 1.0F)), Defines.EMPTY);
   }
}
