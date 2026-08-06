package net.tidal.client.impl.module.misc;

import java.awt.Color;
import java.util.Collection;
import lombok.Generated;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.util.math.MatrixStack;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.gui.hud.RenderPlayerListEvent;
import net.tidal.client.impl.event.gui.hud.RenderTabEvent;
import net.tidal.client.impl.module.client.SocialsModule;
import net.tidal.client.impl.module.client.ThemeModule;
import net.tidal.client.impl.render.Easing;
import net.tidal.client.impl.render.animation.Animation;
import net.tidal.eventbus.annotation.EventListener;

public class BetterTabModule extends Toggleable {
   public static BetterTabModule INSTANCE;
   Config<Boolean> animateConfig = (new BooleanConfig.Builder("Animate")).setDescription("Animates the tab list").setDefaultValue(false).build();
   Config<Integer> playerLimit = (new NumberConfig.Builder("Limit")).setMin(80).setMax(1000).setDefaultValue(80).setDescription("The max number of players shown in tab list").build();
   Config<Integer> playerColumns = (new NumberConfig.Builder("Columns")).setMin(20).setMax(100).setDefaultValue(20).setDescription("The number of columns to show in tab list").build();
   Config<Float> scale = (new NumberConfig.Builder("Scale")).setMin(0.1F).setMax(2.0F).setDefaultValue(1.0F).setDescription("The scale of the tab").build();
   Config<Boolean> onlySocials = (new BooleanConfig.Builder("OnlySocials")).setDescription("Only shows people you have added as a friend/enemy in tab").setDefaultValue(false).build();
   private final Animation tabListAnim = new Animation(200.0F);

   public BetterTabModule() {
      super("BetterTab", "Improves server tab list", GuiCategory.MISCELLANEOUS);
      INSTANCE = this;
   }

   @EventListener
   public void onRenderPlayerList_Collect(RenderPlayerListEvent.Collect event) {
      event.cancel();
      Collection<PlayerListEntry> playerList = mc.player.networkHandler.getListedPlayerListEntries();
      if ((Boolean)this.onlySocials.getValue()) {
         event.setPlayers(playerList.stream().filter((entry) -> Managers.SOCIAL.getType(entry.getProfile().getName()) != null || entry.getProfile().getName().equalsIgnoreCase(mc.player.method_7334().getName())).limit((long)(Integer)this.playerLimit.getValue()).toList());
      } else {
         event.setPlayers(playerList.stream().limit((long)(Integer)this.playerLimit.getValue()).toList());
      }
   }

   @EventListener
   public void onRenderPlayerListPre(RenderPlayerListEvent.Pre event) {
      if ((Boolean)this.animateConfig.getValue()) {
         float animFactor = (float)Easing.CIRC_OUT.ease(this.tabListAnim.getFactor());
         float width = (float)(event.getX1() + event.getX2()) / 2.0F;
         MatrixStack matrices = event.getContext().getMatrices();
         matrices.translate(width, (float)(-event.getY2()) + (float)event.getY2() * animFactor, 0.0F);
         matrices.scale((Float)this.scale.getValue(), (Float)this.scale.getValue(), 1.0F);
         matrices.translate(-width, 0.0F, 0.0F);
      }

   }

   @EventListener
   public void onRenderPlayerListText(RenderPlayerListEvent.DrawText event) {
      String[] tabEntry = event.getText().getString().split(" ");

      for(String s : tabEntry) {
         if (s.equals(mc.getGameProfile().getName())) {
            event.cancel();
            event.setColor(ThemeModule.INSTANCE.getPrimaryColor().getRGB());
            return;
         }

         if (Managers.SOCIAL.getType(s) != null) {
            event.cancel();
            event.setColor(SocialsModule.INSTANCE.getEntityColor(s, Color.WHITE).getRGB());
            return;
         }
      }

   }

   @EventListener
   public void renderTabEvent(RenderTabEvent event) {
      this.tabListAnim.setState(event.isPressed());
      if ((Boolean)this.animateConfig.getValue() && this.tabListAnim.getFactor() > (double)0.01F) {
         event.setCanceled(true);
         if (!event.isPressed()) {
            event.setPressed(true);
         }
      }

   }

   @Generated
   public Config<Boolean> getAnimateConfig() {
      return this.animateConfig;
   }

   @Generated
   public Config<Integer> getPlayerLimit() {
      return this.playerLimit;
   }

   @Generated
   public Config<Integer> getPlayerColumns() {
      return this.playerColumns;
   }

   @Generated
   public Config<Float> getScale() {
      return this.scale;
   }

   @Generated
   public Config<Boolean> getOnlySocials() {
      return this.onlySocials;
   }

   @Generated
   public Animation getTabListAnim() {
      return this.tabListAnim;
   }
}
