package net.tidal.client.impl.module.render;

import java.awt.Color;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.api.config.ColorConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.render.RenderWorldEvent;
import net.tidal.client.impl.module.impl.RenderModule;
import net.tidal.client.util.math.TrajectoryUtil;
import net.tidal.eventbus.annotation.EventListener;

public class TrajectoriesModule extends RenderModule {
   Config<Color> color;

   public TrajectoriesModule() {
      super("Trajectories", "Shows trajectories of held items", GuiCategory.RENDER);
      this.color = (new ColorConfig.Builder("Color")).setTransparency(true).setDescription("The color for the gradient").setDefaultValue(Color.GREEN).build();
   }

   @EventListener
   public void onRender(RenderWorldEvent.Post event) {
      if (!this.checkNull()) {
         for(Entity entity : mc.world.getEntities()) {
            if (entity instanceof EnderPearlEntity) {
               EnderPearlEntity enderPearlEntity = (EnderPearlEntity)entity;
               if (mc.world.method_8621().contains(enderPearlEntity.method_19538())) {
                  List<Vec3d> trajectory = TrajectoryUtil.getPearlTrajectory(entity, 300);
                  if (!trajectory.isEmpty()) {
                     Vec3d lastPos = (Vec3d)trajectory.getFirst();

                     for(Vec3d pos : trajectory) {
                        Managers.RENDER.renderLine(event.getMatrixStack(), lastPos, pos, ((Color)this.color.getValue()).getRGB());
                        lastPos = pos;
                     }
                  }
               }
            }
         }

      }
   }
}
