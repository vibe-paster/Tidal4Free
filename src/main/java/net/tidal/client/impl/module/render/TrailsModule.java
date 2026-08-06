package net.tidal.client.impl.module.render;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.entity.projectile.thrown.ExperienceBottleEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.ListeningToggleable;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.event.render.RenderWorldEvent;
import net.tidal.client.impl.module.client.ThemeModule;
import net.tidal.client.impl.render.ColorUtil;
import net.tidal.client.impl.render.Interpolation;
import net.tidal.eventbus.annotation.EventListener;

public class TrailsModule extends ListeningToggleable {
   Config<Float> trailTime = (new NumberConfig.Builder("MaxTrail")).setMin(0.1F).setMax(5.0F).setDefaultValue(1.0F).setFormat("s").setDescription("The time before removing a trail").build();
   Config<Boolean> playersConfig = (new BooleanConfig.Builder("Players")).setDescription("Shows trails for players").setDefaultValue(true).build();
   Config<Boolean> selfConfig = (new BooleanConfig.Builder("Self")).setDescription("Shows trails for self").setDefaultValue(true).build();
   Config<Boolean> pearlsConfig = (new BooleanConfig.Builder("Pearls")).setDescription("Shows trails for pearls").setDefaultValue(false).build();
   Config<Boolean> xpConfig = (new BooleanConfig.Builder("XP")).setDescription("Shows trails for xp bottles").setDefaultValue(false).build();
   Config<Boolean> arrowsConfig = (new BooleanConfig.Builder("Arrows")).setDescription("Shows trails for arrows").setDefaultValue(false).build();
   private final ConcurrentMap<Integer, List<TimedPosition>> positions = new ConcurrentHashMap();

   public TrailsModule() {
      super("Trails", new String[]{"Breadcrumbs"}, "Shows entity trails", GuiCategory.RENDER);
   }

   @EventListener
   public void onTick(TickEvent.Pre event) {
      if (!this.checkNull()) {
         for(Entity entity : mc.world.getEntities()) {
            if (this.shouldRenderTrail(entity)) {
               Vec3d pos = Interpolation.getRenderPosition(entity, mc.getRenderTickCounter().getTickDelta(true));
               if (this.positions.containsKey(entity.method_5628())) {
                  ((List)this.positions.get(entity.method_5628())).add(new TimedPosition(pos, System.currentTimeMillis()));
               } else {
                  List<TimedPosition> timedPositions = new CopyOnWriteArrayList();
                  timedPositions.add(new TimedPosition(pos, System.currentTimeMillis()));
                  this.positions.put(entity.method_5628(), timedPositions);
               }
            }
         }

      }
   }

   @EventListener
   public void onRenderWorld(RenderWorldEvent.Post event) {
      for(Map.Entry<Integer, List<TimedPosition>> entry : this.positions.entrySet()) {
         List<TimedPosition> timedPositions = (List)entry.getValue();

         for(int i = 0; i < timedPositions.size(); ++i) {
            TimedPosition timedPosition = (TimedPosition)timedPositions.get(i);
            long timeSince = System.currentTimeMillis() - timedPosition.time();
            float factor = 1.0F - MathHelper.clamp((float)timeSince / ((Float)this.trailTime.getValue() * 1000.0F), 0.0F, 1.0F);
            int color = ColorUtil.withTransparency(ThemeModule.INSTANCE.getPrimaryColor(), factor);
            if (i > 1) {
               Vec3d vec3d = ((TimedPosition)timedPositions.get(i - 1)).pos();
               Vec3d vec3d2 = timedPosition.pos();
               Managers.RENDER.renderLine(event.getMatrixStack(), vec3d, vec3d2, color);
            }
         }
      }

   }

   private boolean shouldRenderTrail(Entity entity) {
      if (entity instanceof PlayerEntity) {
         return entity != mc.player && (Boolean)this.playersConfig.getValue() || (Boolean)this.selfConfig.getValue();
      } else {
         return entity instanceof EnderPearlEntity && (Boolean)this.pearlsConfig.getValue() || entity instanceof ArrowEntity && (Boolean)this.arrowsConfig.getValue() || entity instanceof ExperienceBottleEntity && (Boolean)this.xpConfig.getValue();
      }
   }

   private static record TimedPosition(Vec3d pos, long time) {
   }
}
