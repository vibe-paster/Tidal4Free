package net.tidal.client.api.font;

import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.chars.Char2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.awt.Color;
import java.awt.Font;
import java.io.Closeable;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import lombok.Generated;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.tidal.client.impl.imixin.IDrawContext;
import net.tidal.client.impl.module.client.FontModule;
import net.tidal.client.impl.module.client.SocialsModule;
import net.tidal.client.impl.module.client.ThemeModule;
import net.tidal.client.impl.module.misc.NameProtectModule;
import net.tidal.client.impl.render.ColorUtil;
import org.apache.commons.lang3.mutable.Mutable;
import org.apache.commons.lang3.mutable.MutableObject;
import org.joml.Matrix4f;

public final class FontRenderer implements Closeable {
   private String name;
   private Font font;
   private final float size;
   private int scale;
   private int lastScale;
   private final ObjectList<GlyphCache> caches;
   private final Char2ObjectArrayMap<Glyph> glyphs;
   private final Map<Identifier, ObjectList<CharLocation>> cache;
   private static final float[][] GLOW_OFFSETS = buildGlowOffsets();
   private static final String HEX_CHARS = "0123456789abcdef";

   public FontRenderer(InputStream inputStream, float size) {
      this(inputStream, size, FontStyle.PLAIN);
   }

   public FontRenderer(InputStream inputStream, float size, FontStyle style) {
      this.caches = new ObjectArrayList();
      this.glyphs = new Char2ObjectArrayMap();
      this.cache = new Object2ObjectOpenHashMap();

      try {
         this.font = Font.createFont(0, inputStream).deriveFont(style.getAwtStyle(), size);
      } catch (Throwable t) {
         t.printStackTrace();
         this.font = new Font("Verdana", style.getAwtStyle(), Math.round(size));
      }

      this.size = size;
      this.createFont(this.font, size);
   }

   public FontRenderer(String name, float size) {
      this(name, size, FontStyle.PLAIN);
   }

   public FontRenderer(String name, float size, FontStyle style) {
      this.caches = new ObjectArrayList();
      this.glyphs = new Char2ObjectArrayMap();
      this.cache = new Object2ObjectOpenHashMap();
      this.name = name;
      this.font = new Font(name, style.getAwtStyle(), Math.round(size));
      this.size = size;
      this.createFont(this.font, size);
   }

   public static String stripControlCodes(String text) {
      StringBuilder out = new StringBuilder(text.length());

      for(int i = 0; i < text.length(); ++i) {
         char c = text.charAt(i);
         if (c == 167 && i + 1 < text.length() && text.charAt(i + 1) == 'j') {
            ++i;
            int remaining = text.length() - (i + 1);
            int skip = Math.min(8, remaining);
            i += skip;
         } else if (c == 167 && i + 1 < text.length()) {
            ++i;
         } else {
            out.append(c);
         }
      }

      return out.toString();
   }

   private void createFont(Font font, float size) {
      this.lastScale = (int)MinecraftClient.getInstance().getWindow().getScaleFactor();
      this.scale = this.lastScale;
      this.font = font.deriveFont(size * (float)this.scale);
   }

   public void drawStringWithShadow(MatrixStack stack, String text, double x, double y, int color) {
      float shadowOffset = (Float)FontModule.INSTANCE.getShadowOffset().getValue();
      this.drawString(stack, (VertexConsumerProvider)null, text, x + (double)shadowOffset, y + (double)shadowOffset, color, true);
      this.drawString(stack, (VertexConsumerProvider)null, text, x, y, color, false);
   }

   public void drawGlowStringWithShadow(DrawContext context, String text, double x, double y, int color, float glowRadius, float glowIntensity) {
      this.drawGlowHalo(context.getMatrices(), ((IDrawContext)context).getVertexConsumerProvider(), text, (float)x, (float)y, color, glowRadius, glowIntensity);
      this.drawStringWithShadow(context, text, x, y, color);
   }

   public void drawGlowStringWithShadow(MatrixStack stack, String text, double x, double y, int color, float glowRadius, float glowIntensity) {
      this.drawGlowHalo(stack, (VertexConsumerProvider)null, text, (float)x, (float)y, color, glowRadius, glowIntensity);
      this.drawStringWithShadow(stack, text, x, y, color);
   }

   private void drawGlowHalo(MatrixStack stack, VertexConsumerProvider vertexConsumerProvider, String text, float x, float y, int color, float glowRadius, float glowIntensity) {
      if (!(glowRadius <= 0.0F) && !(glowIntensity <= 0.0F)) {
         if (!text.isEmpty()) {
            float gr = (float)(color >> 16 & 255) / 255.0F;
            float gg = (float)(color >> 8 & 255) / 255.0F;
            float gb = (float)(color & 255) / 255.0F;
            float baseAlpha = (float)(color >> 24 & 255) / 255.0F;

            for(float[] sample : GLOW_OFFSETS) {
               float dx = sample[0] * glowRadius;
               float dy = sample[1] * glowRadius;
               float alpha = baseAlpha * glowIntensity * sample[2];
               this.drawString(stack, vertexConsumerProvider, text, x + dx, y + dy, gr, gg, gb, alpha, 1.0F);
            }

         }
      }
   }

   private static float[][] buildGlowOffsets() {
      List<float[]> offsets = new ArrayList();
      int rings = 4;

      for(int i = 1; i <= rings; ++i) {
         float radius = (float)i / (float)rings;
         float weight = 0.32F * (float)Math.exp((double)(-(radius * radius) / 0.35F));
         int points = 4 + i * 2;
         addGlowRing(offsets, points, radius, weight);
      }

      return (float[][])offsets.toArray(new float[0][]);
   }

   private static void addGlowRing(List<float[]> offsets, int points, float radius, float weight) {
      for(int i = 0; i < points; ++i) {
         double angle = (Math.PI * 2D) * (double)i / (double)points;
         offsets.add(new float[]{(float)Math.cos(angle) * radius, (float)Math.sin(angle) * radius, weight});
      }

   }

   public void drawString(MatrixStack stack, String text, double x, double y, int color) {
      this.drawString(stack, (VertexConsumerProvider)null, text, x, y, color, false);
   }

   public void drawStringWithShadow(DrawContext context, String text, double x, double y, int color) {
      float shadowOffset = (Float)FontModule.INSTANCE.getShadowOffset().getValue();
      this.drawString(context.getMatrices(), ((IDrawContext)context).getVertexConsumerProvider(), text, x + (double)shadowOffset, y + (double)shadowOffset, color, true);
      this.drawString(context.getMatrices(), ((IDrawContext)context).getVertexConsumerProvider(), text, x, y, color, false);
   }

   public void drawString(DrawContext context, String text, double x, double y, int color) {
      this.drawString(context.getMatrices(), ((IDrawContext)context).getVertexConsumerProvider(), text, x, y, color, false);
   }

   private void drawString(MatrixStack stack, VertexConsumerProvider vertexConsumerProvider, String text, double x, double y, int color, boolean shadow) {
      float brightnessMultiplier = shadow ? 0.25F : 1.0F;
      float r = (float)(color >> 16 & 255) / 255.0F * brightnessMultiplier;
      float g = (float)(color >> 8 & 255) / 255.0F * brightnessMultiplier;
      float b = (float)(color & 255) / 255.0F * brightnessMultiplier;
      float a = (float)(color >> 24 & 255) / 255.0F;
      this.drawString(stack, vertexConsumerProvider, text, (float)x, (float)y, r, g, b, a, brightnessMultiplier);
   }

   public void drawString(MatrixStack stack, VertexConsumerProvider vertexConsumerProvider, String text, float x, float y, float r, float g, float b, float a, float brightnessMultiplier) {
      if (NameProtectModule.INSTANCE.isEnabled()) {
         String username = MinecraftClient.getInstance().getSession().getUsername();
         if (text.contains(username)) {
            text = text.replace(username, (CharSequence)NameProtectModule.INSTANCE.getAliasConfig().getValue());
         }
      }

      int currentScale = (int)MinecraftClient.getInstance().getWindow().getScaleFactor();
      if (currentScale != this.lastScale) {
         this.close();
         this.createFont(this.font, this.size);
      }

      float r2 = r;
      float g2 = g;
      float b2 = b;
      stack.push();
      y -= 3.0F;
      stack.translate(x + (float)(Integer)FontModule.INSTANCE.getTranslate().getValue(), y + (float)(Integer)FontModule.INSTANCE.getShift().getValue(), 0.0F);
      stack.scale(1.0F / (float)this.scale, 1.0F / (float)this.scale, 1.0F);
      RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
      char[] chars = text.toCharArray();
      float xOffset = 0.0F;
      float yOffset = 0.0F;
      boolean formatting = false;
      int lineStart = 0;
      this.glyphs.clear();
      synchronized(this.cache) {
         for(Mutable<Integer> index = new MutableObject(0); (Integer)index.getValue() < chars.length; index.setValue((Integer)index.getValue() + 1)) {
            char c = chars[(Integer)index.getValue()];
            if (formatting) {
               formatting = false;
               if (c == 'r') {
                  r2 = r;
                  g2 = g;
                  b2 = b;
               } else {
                  int colorCode = this.getColorFromCode(text, index, c);
                  int[] col = ColorUtil.getRGBColorValues(colorCode);
                  r2 = (float)col[0] / 255.0F * brightnessMultiplier;
                  g2 = (float)col[1] / 255.0F * brightnessMultiplier;
                  b2 = (float)col[2] / 255.0F * brightnessMultiplier;
               }
            } else if (c == 167) {
               formatting = true;
            } else {
               Glyph glyph = (Glyph)this.glyphs.computeIfAbsent(c, (g1) -> this.getGlyphFromChar(g1));
               if (glyph != null) {
                  if (glyph.value() != ' ') {
                     Identifier i1 = glyph.owner().getId();
                     CharLocation entry = new CharLocation(xOffset, yOffset, r2, g2, b2, glyph);
                     ((ObjectList)this.cache.computeIfAbsent(i1, (integer) -> new ObjectArrayList())).add(entry);
                  }

                  xOffset += (float)glyph.width();
               }
            }
         }

         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();

         for(Identifier identifier : this.cache.keySet()) {
            List<CharLocation> locations = (List)this.cache.get(identifier);
            if ((Boolean)FontModule.INSTANCE.getAntiAlias().getValue()) {
               AbstractTexture texture = MinecraftClient.getInstance().getTextureManager().getTexture(identifier);
               if (texture != null) {
                  texture.setFilter(true, true);
               }
            }

            RenderSystem.setShaderTexture(0, identifier);
            this.drawGlyphs(stack, vertexConsumerProvider, locations, identifier, a);
         }

         RenderSystem.disableBlend();
         this.cache.clear();
      }

      stack.pop();
   }

   private void drawGlyphs(MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, List<CharLocation> locations, Identifier identifier, float opacity) {
      Matrix4f matrix4f = matrixStack.peek().getPositionMatrix();
      Tessellator tessellator = Tessellator.getInstance();
      BufferBuilder bufferBuilder;
      if (vertexConsumerProvider == null) {
         bufferBuilder = tessellator.begin(DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
      } else {
         bufferBuilder = (BufferBuilder)vertexConsumerProvider.getBuffer(RenderLayer.getGuiTextured(identifier));
      }

      for(CharLocation charLocation : locations) {
         float xo = charLocation.x;
         float yo = charLocation.y;
         float cr = charLocation.r;
         float cg = charLocation.g;
         float cb = charLocation.b;
         Glyph glyph = charLocation.glyph;
         GlyphCache owner = glyph.owner();
         float w = (float)glyph.width();
         float h = (float)glyph.height();
         float u1 = (float)glyph.textureWidth() / (float)owner.getWidth();
         float v1 = (float)glyph.textureHeight() / (float)owner.getHeight();
         float u2 = (float)(glyph.textureWidth() + glyph.width()) / (float)owner.getWidth();
         float v2 = (float)(glyph.textureHeight() + glyph.height()) / (float)owner.getHeight();
         bufferBuilder.method_22918(matrix4f, xo + 0.0F, yo + h, 0.0F).texture(u1, v2).color(cr, cg, cb, opacity);
         bufferBuilder.method_22918(matrix4f, xo + w, yo + h, 0.0F).texture(u2, v2).color(cr, cg, cb, opacity);
         bufferBuilder.method_22918(matrix4f, xo + w, yo + 0.0F, 0.0F).texture(u2, v1).color(cr, cg, cb, opacity);
         bufferBuilder.method_22918(matrix4f, xo + 0.0F, yo + 0.0F, 0.0F).texture(u1, v1).color(cr, cg, cb, opacity);
      }

      if (vertexConsumerProvider == null) {
         BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
      }

   }

   public int getStringWidth(String text) {
      if (NameProtectModule.INSTANCE.isEnabled()) {
         String username = MinecraftClient.getInstance().getSession().getUsername();
         if (text.contains(username)) {
            text = text.replace(username, (CharSequence)NameProtectModule.INSTANCE.getAliasConfig().getValue());
         }
      }

      char[] c = stripControlCodes(text).toCharArray();
      float currentLine = 0.0F;
      float maxPreviousLines = 0.0F;
      boolean formatting = false;

      for(char c1 : c) {
         if (c1 == '\n') {
            maxPreviousLines = Math.max(currentLine, maxPreviousLines);
            currentLine = 0.0F;
         } else if (formatting) {
            formatting = false;
         } else if (c1 == 167) {
            formatting = true;
         } else {
            Glyph glyph = (Glyph)this.glyphs.computeIfAbsent(c1, (g1) -> this.getGlyphFromChar(g1));
            float w = glyph == null ? 0.0F : (float)glyph.width();
            currentLine += w / (float)this.scale;
         }
      }

      return Math.round(Math.max(currentLine, maxPreviousLines));
   }

   public float getFontHeight() {
      return this.size;
   }

   public Glyph getGlyphFromChar(char c) {
      ObjectListIterator var2 = this.caches.iterator();

      while(var2.hasNext()) {
         GlyphCache map = (GlyphCache)var2.next();
         if (map.contains(c)) {
            return map.getGlyph(c);
         }
      }

      int base = 256 * (int)Math.floor((double)c / (double)256.0F);
      GlyphCache glyphCache = new GlyphCache((char)base, (char)(base + 256), this.font, this.getGlyphIdentifier(), 5, (Boolean)FontModule.INSTANCE.getAntiAlias().getValue(), (Boolean)FontModule.INSTANCE.getFractionalMetrics().getValue());
      this.caches.add(glyphCache);
      return glyphCache.getGlyph(c);
   }

   public void close() {
      try {
         ObjectListIterator var1 = this.caches.iterator();

         while(var1.hasNext()) {
            GlyphCache cache1 = (GlyphCache)var1.next();
            cache1.clear();
         }

         this.caches.clear();
         this.glyphs.clear();
      } catch (Exception e) {
         e.printStackTrace();
      }

   }

   public Identifier getGlyphIdentifier() {
      return Identifier.of("tidal", "font/storage/" + this.generateRandomHex(32));
   }

   public String generateRandomHex(int length) {
      StringBuilder hexString = new StringBuilder(length);

      for(int i = 0; i < length; ++i) {
         int index = ThreadLocalRandom.current().nextInt("0123456789abcdef".length());
         hexString.append("0123456789abcdef".charAt(index));
      }

      return hexString.toString();
   }

   private int getColorFromCode(String str, Mutable<Integer> index, char code) {
      int var10000;
      switch (code) {
         case '0':
            int var28 = Color.BLACK.getRGB();
            var10000 = var28;
            break;
         case '1':
            int var27 = -16777046;
            var10000 = var27;
            break;
         case '2':
            int var26 = -16733696;
            var10000 = var26;
            break;
         case '3':
            int var25 = -16733526;
            var10000 = var25;
            break;
         case '4':
            int var24 = -5636096;
            var10000 = var24;
            break;
         case '5':
            int var23 = -5635926;
            var10000 = var23;
            break;
         case '6':
            short var22 = -22016;
            var10000 = var22;
            break;
         case '7':
            int var21 = -5592406;
            var10000 = var21;
            break;
         case '8':
            int var20 = -11184811;
            var10000 = var20;
            break;
         case '9':
            int var19 = -11184641;
            var10000 = var19;
            break;
         case ':':
         case ';':
         case '<':
         case '=':
         case '>':
         case '?':
         case '@':
         case 'A':
         case 'B':
         case 'C':
         case 'D':
         case 'E':
         case 'F':
         case 'G':
         case 'H':
         case 'I':
         case 'J':
         case 'K':
         case 'L':
         case 'M':
         case 'N':
         case 'O':
         case 'P':
         case 'Q':
         case 'R':
         case 'S':
         case 'T':
         case 'U':
         case 'V':
         case 'W':
         case 'X':
         case 'Y':
         case 'Z':
         case '[':
         case '\\':
         case ']':
         case '^':
         case '_':
         case '`':
         case 'i':
         default:
            byte var29 = -1;
            var10000 = var29;
            break;
         case 'a':
            int var18 = -11141291;
            var10000 = var18;
            break;
         case 'b':
            int var17 = -11141121;
            var10000 = var17;
            break;
         case 'c':
            int var16 = -43691;
            var10000 = var16;
            break;
         case 'd':
            int var15 = -43521;
            var10000 = var15;
            break;
         case 'e':
            short var14 = -171;
            var10000 = var14;
            break;
         case 'f':
            byte var13 = -1;
            var10000 = var13;
            break;
         case 'g':
            int var12 = ThemeModule.INSTANCE.getPrimaryColor().getRGB();
            var10000 = var12;
            break;
         case 'h':
            int var11 = SocialsModule.INSTANCE.getFriendsColor().getRGB();
            var10000 = var11;
            break;
         case 'j':
            int start = (Integer)index.getValue() + 2;
            int end = Math.min(start + 8, str.length());
            String hex = str.substring(start, end);

            int var10;
            try {
               index.setValue(end - 2);
               var10 = (int)Long.parseLong(hex, 16);
            } catch (NumberFormatException var9) {
               var10 = -1;
               var10000 = var10;
               return var10000;
            }

            var10000 = var10;
      }

      return var10000;
   }

   @Generated
   public String getName() {
      return this.name;
   }

   public static record CharLocation(float x, float y, float r, float g, float b, Glyph glyph) {
   }
}
