package net.tidal.client.impl.module.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.ColorConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.event.render.RenderWorldEvent;
import net.tidal.client.impl.render.ColorUtil;
import net.tidal.client.impl.render.Easing;
import net.tidal.eventbus.annotation.EventListener;
import org.joml.Matrix4f;

public class JumpCircleModule extends Toggleable {
   Config<Boolean> onlySelf = (new BooleanConfig.Builder("OnlySelf")).setDescription("Only shows a ring for your own jumps, not other players'").setDefaultValue(true).build();
   Config<Boolean> easeOut = (new BooleanConfig.Builder("EaseOut")).setDescription("Eases the ring's growth instead of expanding at a constant rate").setDefaultValue(true).build();
   Config<Float> rotateSpeed = (new NumberConfig.Builder("RotateSpeed")).setMin(0.5F).setMax(5.0F).setDefaultValue(2.0F).setDescription("How fast the ring rotates").build();
   Config<Float> circleScale = (new NumberConfig.Builder("CircleScale")).setMin(0.5F).setMax(5.0F).setDefaultValue(1.0F).setDescription("Size of the ring").build();
   Config<Color> circleColor = (new ColorConfig.Builder("CircleColor")).setRgb(-922746881).setTransparency(true).setDescription("Color of the ring").build();
   Config<Boolean> bounce = (new BooleanConfig.Builder("Bounce")).setDescription("Adds a bounce effect to the ring").setDefaultValue(false).build();
   Config<Float> bounceHeight = (new NumberConfig.Builder("BounceHeight")).setMin(0.1F).setMax(1.0F).setDefaultValue(0.2F).setVisible(() -> this.bounce.getValue()).setDescription("Height of the bounce").build();
   Config<Float> bounceSpeed = (new NumberConfig.Builder("BounceSpeed")).setMin(0.1F).setMax(5.0F).setDefaultValue(1.0F).setVisible(() -> this.bounce.getValue()).setDescription("Speed of the bounce animation").build();
   private final List<PlayerEntity> grounded = new ArrayList();
   private final List<Circle> circles = new ArrayList();
   private static final int SEGMENTS = 32;
   private static final float INNER_RADIUS_RATIO = 0.8F;

   public JumpCircleModule() {
      super("JumpCircle", "Leaves a ring wherever a player jumped from", GuiCategory.RENDER);
   }

   public void onDisable() {
      this.grounded.clear();
      this.circles.clear();
   }

   @EventListener
   public void onTick(TickEvent.Pre event) {
      if (!this.checkNull()) {
         for(PlayerEntity player : mc.world.method_18456()) {
            if (!this.grounded.contains(player) && player.method_24828() && (player == mc.player || !(Boolean)this.onlySelf.getValue())) {
               this.grounded.add(player);
            }
         }

         long now = System.currentTimeMillis();
         this.grounded.removeIf((playerx) -> {
            if (playerx.method_24828()) {
               return false;
            } else {
               this.circles.add(new Circle(new Vec3d(playerx.method_23317(), Math.floor(playerx.method_23318()) + 0.001, playerx.method_23321()), now));
               return true;
            }
         });
         long lifetime = this.lifetimeMs();
         this.circles.removeIf((circle) -> now - circle.startMs() > lifetime);
      }
   }

   @EventListener
   public void onRenderWorld(RenderWorldEvent.Post event) {
      if (!this.circles.isEmpty()) {
         MatrixStack matrices = event.getMatrixStack();
         Vec3d camera = mc.gameRenderer.getCamera().getPos();
         long now = System.currentTimeMillis();
         long lifetime = this.lifetimeMs();
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableDepthTest();
         RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);

         for(Circle circle : this.circles) {
            long elapsedMs = now - circle.startMs();
            float rawProgress = MathHelper.clamp((float)elapsedMs / (float)lifetime, 0.0F, 1.0F);
            float growProgress = (Boolean)this.easeOut.getValue() ? (float)Easing.SMOOTH_STEP.ease(Math.min((double)1.0F, (double)rawProgress * (double)2.5F)) : Math.min(1.0F, rawProgress * 1.5F);
            float alpha = 1.0F - rawProgress;
            float outerRadius = growProgress * (Float)this.circleScale.getValue();
            float innerRadius = outerRadius * 0.8F;
            float bounceOffset = 0.0F;
            if ((Boolean)this.bounce.getValue()) {
               float bounceTime = (float)elapsedMs * (Float)this.bounceSpeed.getValue() / 1000.0F;
               bounceOffset = (float)(Math.sin((double)bounceTime * Math.PI) * (double)(Float)this.bounceHeight.getValue() * (double)Math.max(0.0F, 1.0F - rawProgress));
            }

            float yaw = (float)elapsedMs * (Float)this.rotateSpeed.getValue() * 0.1F;
            matrices.push();
            matrices.translate(circle.pos().x - camera.x, circle.pos().y - camera.y + (double)bounceOffset, circle.pos().z - camera.z);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(yaw));
            Matrix4f matrix = matrices.peek().getPositionMatrix();
            BufferBuilder builder = Tessellator.getInstance().begin(DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);
            int innerColor = ColorUtil.withTransparency(this.circleColor.getValue(), alpha);
            int outerColor = ColorUtil.withTransparency(this.circleColor.getValue(), 0.0F);

            for(int i = 0; i <= 32; ++i) {
               double angle = (double)i * Math.PI * (double)2.0F / (double)32.0F;
               float cos = (float)Math.cos(angle);
               float sin = (float)Math.sin(angle);
               builder.method_22918(matrix, cos * outerRadius, 0.0F, sin * outerRadius).color(outerColor);
               builder.method_22918(matrix, cos * innerRadius, 0.0F, sin * innerRadius).color(innerColor);
            }

            BuiltBuffer built = builder.endNullable();
            if (built != null) {
               BufferRenderer.drawWithGlobalProgram(built);
            }

            matrices.pop();
         }

         RenderSystem.enableDepthTest();
         RenderSystem.disableBlend();
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      }
   }

   private long lifetimeMs() {
      return (Boolean)this.easeOut.getValue() ? 5000L : 6000L;
   }

   private static record Circle(Vec3d pos, long startMs) {
   }
}
