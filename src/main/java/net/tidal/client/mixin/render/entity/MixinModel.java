package net.tidal.client.mixin.render.entity;

import net.minecraft.client.model.Model;
import net.tidal.client.impl.imixin.IModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin({Model.class})
public class MixinModel implements IModel {
   @Unique
   protected boolean cancelModel = false;

   public void cancelModel(boolean cancel) {
      this.cancelModel = cancel;
   }
}
