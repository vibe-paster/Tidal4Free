package net.tidal.client.impl.module.render;

import java.awt.Color;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import lombok.Generated;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.projectile.thrown.ExperienceBottleEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.ColorConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.ConfigGroup;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.render.RenderWorldEvent;
import net.tidal.client.impl.module.impl.TargetingModule;
import net.tidal.client.impl.render.ColorUtil;
import net.tidal.client.impl.render.Easing;
import net.tidal.client.impl.render.Interpolation;
import net.tidal.client.impl.render.animation.Animation;
import net.tidal.eventbus.annotation.EventListener;

public class ESPModule extends TargetingModule {
   public Config<Boolean> items = (new BooleanConfig.Builder("Items")).setDefaultValue(true).setDescription("Target Items").build();
   public Config<Void> targetConfig;
   public Config<Boolean> fillConfig;
   public Config<Float> range;
   public Config<Color> color;
   private final Map<Entity, FadingBox> renderList;

   public ESPModule() {
      super("ESP", "Highlights entities", GuiCategory.RENDER);
      this.targetConfig = (new ConfigGroup.Builder("Target")).addAll(this.targetPlayers, this.targetHostiles, this.targetPassives, this.items).build();
      this.fillConfig = (new BooleanConfig.Builder("Fill")).setDescription("Fills in the box").setDefaultValue(true).build();
      this.range = (new NumberConfig.Builder("Range")).setMin(0.0F).setDefaultValue(30.0F).setMax(250.0F).setDescription("If entity is within this range we render them").build();
      this.color = (new ColorConfig.Builder("Color")).setRgb(-1).setTransparency(true).build();
      this.renderList = new HashMap();
   }

   @EventListener
   public void onRender(RenderWorldEvent.Post event) {
      if (!this.checkNull()) {
         Set<Entity> current = new HashSet();

         for(Entity entity : mc.world.getEntities()) {
            if (this.isValid(entity)) {
               current.add(entity);
               if (!this.renderList.containsKey(entity)) {
                  FadingBox box = new FadingBox();
                  box.getAnimation().setState(true);
                  this.renderList.put(entity, box);
               }
            }
         }

         this.renderList.keySet().removeIf((e) -> !current.contains(e));

         for(Map.Entry<Entity, FadingBox> entry : this.renderList.entrySet()) {
            Entity entity = (Entity)entry.getKey();
            if (Managers.RENDER.isVisible(entity.method_5829())) {
               ((FadingBox)entry.getValue()).setEntity(entity, event.getTickDelta());
               ((FadingBox)entry.getValue()).render(event.getMatrixStack(), entity.isAlive(), this.color.getValue());
            }
         }

      }
   }

   public boolean isValid(Entity entity) {
      if ((double)MathHelper.square((Float)this.range.getValue()) < entity.squaredDistanceTo(mc.player)) {
         return false;
      } else {
         return !(entity instanceof ExperienceBottleEntity) && !(entity instanceof ItemEntity) ? super.isValid(entity) : (Boolean)this.items.getValue();
      }
   }

   private class FadingBox {
      private final Animation animation;
      private Box bb;

      private FadingBox() {
         this.animation = new Animation(false, 500.0F, Easing.LINEAR);
      }

      public void setEntity(Entity entity, float tickDelta) {
         if (entity != null) {
            Vec3d vec = Interpolation.getRenderPosition(entity, tickDelta);
            this.bb = entity.getDimensions(entity.getPose()).getBoxAt(vec);
         }
      }

      public void render(MatrixStack matrices, boolean shouldRender, Color color) {
         this.animation.setState(shouldRender);
         if (this.bb != null && !(this.animation.getFactor() < 0.01)) {
            if ((Boolean)ESPModule.this.fillConfig.getValue()) {
               Managers.RENDER.renderBox(matrices, this.bb, ColorUtil.withTransparency(color.getRGB(), (float)((double)((float)color.getAlpha() / 255.0F) * this.animation.getFactor())));
            }

            Managers.RENDER.renderBoundingBox(matrices, this.bb, ColorUtil.withTransparency((new Color(color.getRGB(), false)).getRGB(), (float)((double)0.8F * this.animation.getFactor())));
         } else {
            this.bb = null;
         }
      }

      @Generated
      public Animation getAnimation() {
         return this.animation;
      }

      @Generated
      public Box getBb() {
         return this.bb;
      }
   }
}
