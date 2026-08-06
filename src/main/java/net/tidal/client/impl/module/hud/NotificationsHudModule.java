package net.tidal.client.impl.module.hud;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.impl.combat.TotemPopEvent;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.module.client.ThemeModule;
import net.tidal.client.impl.module.impl.hud.DynamicEntry;
import net.tidal.client.impl.module.impl.hud.DynamicHudModule;
import net.tidal.client.impl.render.ColorUtil;
import net.tidal.eventbus.annotation.EventListener;

public class NotificationsHudModule extends DynamicHudModule {
   public static NotificationsHudModule INSTANCE;
   Config<Integer> maxNotifications = (new NumberConfig.Builder("Max")).setMin(1).setDefaultValue(5).setMax(50).setDescription("The max amount of notifications that can be visible at once").build();
   private final Map<NotificationsEntry, Long> notificationsMap = new HashMap();

   public NotificationsHudModule() {
      super("Toasts", "Displays notifications on the HUD", 200, 200);
      INSTANCE = this;
   }

   public void loadEntries() {
   }

   public void cacheWidth() {
      int result = 0;

      for(DynamicEntry entry : this.getHudEntries()) {
         if (entry.isDrawing() || !entry.isDone()) {
            result = Math.max(result, this.getTextWidth((String)entry.getText().get()));
         }
      }

      this.setWidth((float)(result + 10));
   }

   public void drawEntries(DrawContext context, float tickDelta) {
      this.setOffset(0.0F);
      this.sortEntries();

      for(DynamicEntry entry : this.getHudEntries()) {
         if (!entry.isDrawing() && entry.isDone()) {
            this.getHudEntries().remove(entry);
         } else {
            entry.draw(context, this.getX() + (this.isLeft() ? 0.0F : this.getWidth()), this.getY(), this.offset, tickDelta);
         }
      }

   }

   @EventListener
   public void onTick(TickEvent.Post event) {
      Iterator<Map.Entry<NotificationsEntry, Long>> iterator = this.notificationsMap.entrySet().iterator();

      while(iterator.hasNext()) {
         Map.Entry<NotificationsEntry, Long> entry = (Map.Entry)iterator.next();
         if (System.currentTimeMillis() - (Long)entry.getValue() > 5000L) {
            NotificationsEntry notificationsEntry = (NotificationsEntry)entry.getKey();
            notificationsEntry.setDrawing(() -> false);
            iterator.remove();
         }
      }

   }

   @EventListener
   public void onPop(TotemPopEvent event) {
      Entity entity = event.getEntity();
      if (entity != null) {
         String name = entity.method_5477().getString();
         int pops = event.getPops();
         this.addNotification(name + " popped " + pops + " totem" + (pops > 1 ? "s" : ""));
      }

   }

   public void addNotification(String notification) {
      if (this.notificationsMap.size() > (Integer)this.maxNotifications.getValue()) {
         NotificationsEntry oldestEntry = null;
         long oldestTime = Long.MAX_VALUE;

         for(Map.Entry<NotificationsEntry, Long> entry : this.notificationsMap.entrySet()) {
            if ((Long)entry.getValue() < oldestTime) {
               oldestTime = (Long)entry.getValue();
               oldestEntry = (NotificationsEntry)entry.getKey();
            }
         }

         if (oldestEntry != null) {
            this.notificationsMap.remove(oldestEntry);
            oldestEntry.setDrawing(() -> false);
         }
      }

      NotificationsEntry entry = new NotificationsEntry(this, () -> notification);
      this.getHudEntries().add(entry);
      this.notificationsMap.put(entry, System.currentTimeMillis());
   }

   private class NotificationsEntry extends DynamicEntry {
      public NotificationsEntry(DynamicHudModule mod, Supplier<String> text) {
         super(mod, text, () -> true);
         this.setHeight(20.0F);
      }

      public void drawText(DrawContext context, String string, float x, float y) {
         boolean left = this.getModule().isLeft();
         float width = (float)(this.getModule().getTextWidth(string) + 10);
         float padding = left ? 5.0F : -5.0F;
         context.fill((int)(x + padding), (int)y + 2, (int)(x + padding + 2.0F), (int)(y + this.getHeight() - 2.0F), ColorUtil.withTransparency(ThemeModule.INSTANCE.getPrimaryColor(), (float)this.getYAnimation().getFactor()));
         context.fill((int)(x + padding + 2.0F), (int)y + 2, (int)(x + padding + width), (int)(y + this.getHeight() - 2.0F), ColorUtil.withTransparency(-1442840576, (float)this.getYAnimation().getFactor()));
         this.getModule().drawTextTransparency(context.getMatrices(), string, x + (left ? padding * 2.0F : 0.0F), y + this.getHeight() / 2.0F - 2.0F, (float)this.getYAnimation().getFactor());
      }
   }
}
