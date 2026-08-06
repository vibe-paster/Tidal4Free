package net.tidal.client.impl.render;

import java.util.OptionalDouble;
import java.util.function.BiFunction;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderPhase;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.RenderLayer.MultiPhaseParameters;
import net.minecraft.client.render.RenderPhase.Cull;
import net.minecraft.client.render.RenderPhase.DepthTest;
import net.minecraft.client.render.RenderPhase.ShaderProgram;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.util.Identifier;
import net.minecraft.util.TriState;
import net.minecraft.util.Util;

public class Layers {
   public static Identifier GLINT = Identifier.of("tidal", "textures/shine.png");
   public static final RenderLayer.MultiPhase QUADS_GLINT;
   public static final RenderLayer.MultiPhase QUADS;
   public static final RenderLayer.MultiPhase GUI_FILL;
   public static final RenderLayer.MultiPhase LINES;
   public static final BiFunction<Identifier, Boolean, RenderLayer> ENTITY;
   public static final BiFunction<Identifier, Boolean, RenderLayer> CRYSTALS;
   public static final RenderLayer SNOW;

   static {
      QUADS_GLINT = RenderLayer.of("tidal_quads_glint", VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS, 1536, false, true, MultiPhaseParameters.builder().program(Programs.GLINT_PROGRAM).texture(new RenderPhase.Texture(GLINT, TriState.DEFAULT, false)).texturing(RenderPhases.GLINT).transparency(RenderPhase.GLINT_TRANSPARENCY).overlay(RenderPhase.ENABLE_OVERLAY_COLOR).depthTest(DepthTest.field_21346).cull(Cull.field_21345).build(false));
      QUADS = RenderLayer.of("tidal_quads", VertexFormats.POSITION_COLOR, DrawMode.QUADS, 1536, false, true, MultiPhaseParameters.builder().program(RenderPhase.POSITION_COLOR_PROGRAM).transparency(RenderPhase.TRANSLUCENT_TRANSPARENCY).depthTest(DepthTest.field_21346).cull(RenderPhase.DISABLE_CULLING).build(false));
      GUI_FILL = RenderLayer.of("tidal_gui_fill", VertexFormats.POSITION_COLOR, DrawMode.QUADS, 256, false, true, MultiPhaseParameters.builder().program(Programs.GUI_FILL_PROGRAM).transparency(RenderPhase.TRANSLUCENT_TRANSPARENCY).depthTest(DepthTest.field_21346).cull(RenderPhase.DISABLE_CULLING).build(false));
      LINES = RenderLayer.of("tidal_lines", VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES, 1536, false, true, MultiPhaseParameters.builder().program(RenderPhase.POSITION_COLOR_PROGRAM).transparency(RenderPhase.TRANSLUCENT_TRANSPARENCY).lineWidth(new RenderPhase.LineWidth(OptionalDouble.of((double)1.5F))).depthTest(DepthTest.field_21346).cull(Cull.field_21345).build(false));
      ENTITY = Util.memoize((texture, affectsOutline) -> {
         RenderLayer.MultiPhaseParameters multiPhaseParameters = MultiPhaseParameters.builder().program(RenderPhase.ENTITY_TRANSLUCENT_PROGRAM).texture(new RenderPhase.Texture(texture, TriState.DEFAULT, false)).transparency(RenderLayer.field_21370).lightmap(RenderLayer.field_21383).overlay(RenderLayer.field_21385).depthTest(RenderPhase.ALWAYS_DEPTH_TEST).cull(Cull.field_21345).build(affectsOutline);
         return RenderLayer.of("tidal_entity", VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL, DrawMode.QUADS, 1536, true, true, multiPhaseParameters);
      });
      CRYSTALS = Util.memoize((texture, affectsOutline) -> {
         RenderLayer.MultiPhaseParameters multiPhaseParameters = MultiPhaseParameters.builder().program(RenderPhase.ENTITY_TRANSLUCENT_PROGRAM).texture(new RenderPhase.Texture(texture, TriState.FALSE, false)).transparency(RenderPhase.TRANSLUCENT_TRANSPARENCY).cull(Cull.field_21345).lightmap(RenderLayer.field_21383).overlay(RenderLayer.field_21385).depthTest(RenderPhase.ALWAYS_DEPTH_TEST).build(affectsOutline);
         return RenderLayer.of("entity_cutout_no_cull", VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL, DrawMode.QUADS, 1536, true, true, multiPhaseParameters);
      });
      SNOW = RenderLayer.of("tidal_snow", VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS, 256, false, false, MultiPhaseParameters.builder().program(ShaderProgram.field_53128).texture(new RenderPhase.Texture(Identifier.of("tidal", "textures/snowflake.png"), TriState.FALSE, false)).transparency(RenderPhase.TRANSLUCENT_TRANSPARENCY).build(false));
   }
}
