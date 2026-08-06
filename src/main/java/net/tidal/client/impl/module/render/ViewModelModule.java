package net.tidal.client.impl.module.render;

import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Hand;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.config.ToggleableConfigGroup;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.event.render.item.RenderHeldItemEvent;
import net.tidal.eventbus.annotation.EventListener;
import org.joml.Quaternionf;

public class ViewModelModule extends Toggleable {
   Config<Float> xTranslate = (new NumberConfig.Builder("X-Translate")).setMin(-5.0F).setMax(5.0F).setDefaultValue(0.0F).setDescription("Translation for the X-Axis").build();
   Config<Float> yTranslate = (new NumberConfig.Builder("Y-Translate")).setMin(-5.0F).setMax(5.0F).setDefaultValue(0.0F).setDescription("Translation for the Y-Axis").build();
   Config<Float> zTranslate = (new NumberConfig.Builder("Z-Translate")).setMin(-5.0F).setMax(5.0F).setDefaultValue(0.0F).setDescription("Translation for the Z-Axis").build();
   Config<Boolean> translateGroup;
   Config<Float> xSize;
   Config<Float> ySize;
   Config<Float> zSize;
   Config<Boolean> sizeGroup;
   Config<Float> xScale;
   Config<Float> yScale;
   Config<Float> zScale;
   Config<Boolean> scaleGroup;
   Config<Float> xRotate;
   Config<Float> yRotate;
   Config<Float> zRotate;
   Config<Boolean> rotationGroup;
   Config<Float> mainX;
   Config<Float> mainY;
   Config<Boolean> mainhandGroup;
   Config<Float> offhandX;
   Config<Float> offhandY;
   Config<Boolean> offhandGroup;
   Config<Float> eatingY;
   Config<Integer> eatingDuration;

   public ViewModelModule() {
      super("ViewModel", "Changes the hand viewmodel", GuiCategory.RENDER);
      this.translateGroup = (new ToggleableConfigGroup.Builder("Translation")).addAll(this.xTranslate, this.yTranslate, this.zTranslate).setDefaultValue(true).build();
      this.xSize = (new NumberConfig.Builder("X-Size")).setMin(-5.0F).setMax(5.0F).setDefaultValue(1.0F).setDescription("Size for the X-Axis").build();
      this.ySize = (new NumberConfig.Builder("Y-Size")).setMin(-5.0F).setMax(5.0F).setDefaultValue(1.0F).setDescription("Size for the X-Axis").build();
      this.zSize = (new NumberConfig.Builder("Z-Size")).setMin(-5.0F).setMax(5.0F).setDefaultValue(1.0F).setDescription("Size for the X-Axis").build();
      this.sizeGroup = (new ToggleableConfigGroup.Builder("Size")).addAll(this.xSize, this.ySize, this.zSize).setDefaultValue(true).build();
      this.xScale = (new NumberConfig.Builder("X-Scale")).setMin(-5.0F).setMax(5.0F).setDefaultValue(1.0F).setDescription("Scale for the X-Axis").build();
      this.yScale = (new NumberConfig.Builder("Y-Scale")).setMin(-5.0F).setMax(5.0F).setDefaultValue(1.0F).setDescription("Scale for the Y-Axis").build();
      this.zScale = (new NumberConfig.Builder("Z-Scale")).setMin(-5.0F).setMax(5.0F).setDefaultValue(1.0F).setDescription("Scale for the Z-Axis").build();
      this.scaleGroup = (new ToggleableConfigGroup.Builder("Scale")).addAll(this.xScale, this.yScale, this.zScale).setDefaultValue(true).build();
      this.xRotate = (new NumberConfig.Builder("X-Rotation")).setMin(-5.0F).setMax(5.0F).setDefaultValue(0.0F).setDescription("Rotation for the X-Axis").build();
      this.yRotate = (new NumberConfig.Builder("Y-Rotation")).setMin(-5.0F).setMax(5.0F).setDefaultValue(0.0F).setDescription("Rotation for the Y-Axis").build();
      this.zRotate = (new NumberConfig.Builder("Z-Rotation")).setMin(-5.0F).setMax(5.0F).setDefaultValue(0.0F).setDescription("Rotation for the Z-Axis").build();
      this.rotationGroup = (new ToggleableConfigGroup.Builder("Rotation")).addAll(this.xRotate, this.yRotate, this.zRotate).setDefaultValue(true).build();
      this.mainX = (new NumberConfig.Builder("MainHand-X")).setMin(-5.0F).setMax(5.0F).setDefaultValue(0.0F).setDescription("Translation for Mainhand X").build();
      this.mainY = (new NumberConfig.Builder("MainHand-Y")).setMin(-5.0F).setMax(5.0F).setDefaultValue(0.0F).setDescription("Translation for Mainhand Y").build();
      this.mainhandGroup = (new ToggleableConfigGroup.Builder("Mainhand")).addAll(this.mainX, this.mainY).setDefaultValue(true).build();
      this.offhandX = (new NumberConfig.Builder("Offhand-X")).setMin(-5.0F).setMax(5.0F).setDefaultValue(0.0F).setDescription("Translation for Offhand X").build();
      this.offhandY = (new NumberConfig.Builder("Offhand-Y")).setMin(-5.0F).setMax(5.0F).setDefaultValue(0.0F).setDescription("Translation for Offhand Y").build();
      this.offhandGroup = (new ToggleableConfigGroup.Builder("Offhand")).addAll(this.offhandX, this.offhandY).setDefaultValue(true).build();
      this.eatingY = (new NumberConfig.Builder("EatingFactor")).setMin(0.1F).setMax(1.0F).setDefaultValue(1.0F).setDescription("Eating factor in y-direction").build();
      this.eatingDuration = (new NumberConfig.Builder("EatingDuration")).setMin(1).setMax(10).setDefaultValue(4).setDescription("Eating duration length").build();
   }

   @EventListener
   public void onRenderFirstPerson_EquipProgress(RenderHeldItemEvent.EquipProgress event) {
      float handY = this.getHandY(event.getHand());
      if (handY != -1000.0F) {
         event.cancel();
         event.setHeight(handY);
      }
   }

   @EventListener
   public void onRenderFirstPerson_SwingProgress(RenderHeldItemEvent.HandSwing event) {
      float swingProgress = this.getHandX(event.getHand());
      if (swingProgress != -1000.0F) {
         event.cancel();
         event.setSwingProgress(swingProgress);
      }
   }

   @EventListener
   public void onRenderFirstPerson_Scaling(RenderHeldItemEvent.Scaling event) {
      MatrixStack matrices = event.getMatrixStack();
      if ((Boolean)this.scaleGroup.getValue()) {
         matrices.scale((Float)this.xScale.getValue(), (Float)this.yScale.getValue(), (Float)this.zScale.getValue());
      }

      if ((Boolean)this.rotationGroup.getValue()) {
         matrices.multiply(new Quaternionf((Float)this.xRotate.getValue(), (Float)this.yRotate.getValue(), (Float)this.zRotate.getValue(), 1.0F));
      }

   }

   @EventListener
   public void onRenderFirstPerson_Translation(RenderHeldItemEvent.Translation event) {
      if ((Boolean)this.translateGroup.getValue()) {
         MatrixStack matrices = event.getMatrixStack();
         matrices.translate((Float)this.xTranslate.getValue(), (Float)this.yTranslate.getValue(), (Float)this.zTranslate.getValue());
      }

   }

   @EventListener
   public void onRenderFirstPerson_Size(RenderHeldItemEvent.Size event) {
      if ((Boolean)this.sizeGroup.getValue()) {
         MatrixStack matrices = event.getMatrixStack();
         matrices.scale((Float)this.xSize.getValue(), (Float)this.ySize.getValue(), (Float)this.zSize.getValue());
      }

   }

   @EventListener
   public void onEating(RenderHeldItemEvent.Eating event) {
      event.cancel();
      event.setFactorY((Float)this.eatingY.getValue());
      event.setDuration((Integer)this.eatingDuration.getValue());
   }

   public float getHandX(Hand hand) {
      if (hand == Hand.MAIN_HAND) {
         return !(Boolean)this.mainhandGroup.getValue() ? -1000.0F : (Float)this.mainX.getValue();
      } else {
         return !(Boolean)this.offhandGroup.getValue() ? -1000.0F : (Float)this.offhandX.getValue();
      }
   }

   public float getHandY(Hand hand) {
      if (hand == Hand.MAIN_HAND) {
         return !(Boolean)this.mainhandGroup.getValue() ? -1000.0F : (Float)this.mainY.getValue();
      } else {
         return !(Boolean)this.offhandGroup.getValue() ? -1000.0F : (Float)this.offhandY.getValue();
      }
   }
}
