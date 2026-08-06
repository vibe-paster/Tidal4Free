package net.tidal.client.impl.module.hud;

import java.text.DecimalFormat;
import java.util.Comparator;
import java.util.List;
import lombok.Generated;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.WorldEvent;
import net.tidal.client.impl.module.impl.hud.DynamicEntry;
import net.tidal.client.impl.module.impl.hud.DynamicHudModule;
import net.tidal.eventbus.annotation.EventListener;

public class TextRadarHudModule extends DynamicHudModule {
   Config<Boolean> pingConfig = (new BooleanConfig.Builder("Ping")).setDescription("Shows the player's ping").setDefaultValue(false).build();
   Config<Boolean> distanceConfig = (new BooleanConfig.Builder("Distance")).setDescription("Shows the distance to the player").setDefaultValue(false).build();
   Config<Boolean> totemsConfig = (new BooleanConfig.Builder("Totems")).setDescription("Shows the number of totems the player used").setDefaultValue(false).build();
   Config<Boolean> icons = (new BooleanConfig.Builder("Icons")).setDescription("Shows the players face next to the info").setDefaultValue(false).build();
   Config<RadarSorting> sortingConfig;
   Config<Integer> limit;

   public TextRadarHudModule() {
      super("TextRadar", "Displays all nearby players", 2, 20);
      this.sortingConfig = (new EnumConfig.Builder<RadarSorting>("Sorting")).setValues(TextRadarHudModule.RadarSorting.values()).setDefaultValue(TextRadarHudModule.RadarSorting.LENGTH).build();
      this.limit = (new NumberConfig.Builder("Limit")).setMin(1).setMax(100).setDefaultValue(10).setDescription("Limit for the length of the text radar.").build();
   }

   public void loadEntries() {
   }

   public void drawEntries(DrawContext context, float tickDelta) {
      for(DynamicEntry entry : this.getHudEntries()) {
         if (entry instanceof PlayerRadarEntry playerEntry) {
            if (entry.isDrawing()) {
               boolean draw = playerEntry.getPlayer().method_29504() || !mc.world.method_18456().contains(playerEntry.getPlayer());
               if (draw) {
                  entry.setDrawing(() -> false);
               }
            } else if (entry.isDone()) {
               this.getHudEntries().remove(entry);
            }
         }
      }

      (this.sortingConfig.getValue()).sortEntries(this.getHudEntries(), this.isTop());
      int i = 0;
      this.offset = 0.0F;

      for(DynamicEntry entry : this.getHudEntries()) {
         if (i >= (Integer)this.limit.getValue()) {
            entry.setDrawing(() -> false);
         }

         if (entry.isDrawing() || !entry.isDone()) {
            entry.draw(context, this.getX() + (this.isLeft() ? 0.0F : this.getWidth()), this.getY(), this.offset, tickDelta);
         }

         if (entry.isDrawing()) {
            ++i;
         }
      }

      for(PlayerEntity player : mc.world.method_18456()) {
         if (player != mc.player) {
            PlayerListEntry playerEntry = mc.getNetworkHandler().getPlayerListEntry(player.getGameProfile().getId());
            if (playerEntry != null && !this.getHudEntries().stream().anyMatch((e) -> {
               boolean var10000;
               if (e instanceof PlayerRadarEntry p) {
                  if (p.getPlayer() == player) {
                     var10000 = true;
                     return var10000;
                  }
               }

               var10000 = false;
               return var10000;
            })) {
               this.getHudEntries().add(new PlayerRadarEntry(this, player, playerEntry.getSkinTextures().texture()));
            }
         }
      }

   }

   @EventListener
   public void onDisconnect(WorldEvent.Disconnect event) {
      this.getHudEntries().clear();
   }

   public void sortEntries() {
      (this.sortingConfig.getValue()).sortEntries(this.getHudEntries(), this.isTop());
   }

   // $FF: synthetic method
   static MinecraftClient access$400() {
      return mc;
   }

   private class PlayerRadarEntry extends DynamicEntry {
      private final PlayerEntity player;
      private final Identifier texture;

      public PlayerRadarEntry(DynamicHudModule hudModule, PlayerEntity player, Identifier texture) {
         super(hudModule, () -> {
            StringBuilder builder = new StringBuilder(player.method_5477().getString());
            if ((Boolean)TextRadarHudModule.this.pingConfig.getValue() && TextRadarHudModule.mc.getNetworkHandler() != null) {
               PlayerListEntry playerEntry = TextRadarHudModule.mc.getNetworkHandler().getPlayerListEntry(player.getGameProfile().getId());
               if (playerEntry != null) {
                  builder.append(" ");
                  builder.append(Formatting.WHITE);
                  builder.append(playerEntry.getLatency());
                  builder.append("ms");
               }
            }

            if ((Boolean)TextRadarHudModule.this.distanceConfig.getValue()) {
               builder.append(Formatting.WHITE).append(" ");
               builder.append((new DecimalFormat("0.0")).format((double)TextRadarHudModule.mc.player.method_5739(player)));
            }

            if ((Boolean)TextRadarHudModule.this.totemsConfig.getValue()) {
               int totems = Managers.TOTEM.getTotems(player);
               if (totems > 0) {
                  builder.append(" ");
                  builder.append(Formatting.WHITE);
                  builder.append(-totems);
               }
            }

            return builder.toString();
         }, () -> player.method_5805() && TextRadarHudModule.mc.world.method_18456().contains(player));
         this.player = player;
         this.texture = texture;
      }

      public void drawText(DrawContext context, String string, float x, float y) {
         if ((Boolean)TextRadarHudModule.this.icons.getValue() && this.texture != null) {
            PlayerSkinDrawer.draw(context, this.texture, (int)x - 1, (int)y - 1, 8, true, false, -1);
            super.drawText(context, string, x + 10.0F, y);
         } else {
            super.drawText(context, string, x, y);
         }
      }

      @Generated
      public PlayerEntity getPlayer() {
         return this.player;
      }

      @Generated
      public Identifier getTexture() {
         return this.texture;
      }
   }

   private static enum RadarSorting permits null, null, null {
      DISTANCE {
         public void sortEntries(List<DynamicEntry> entries, boolean top) {
            entries.sort(Comparator.comparingDouble((entry) -> {
               if (entry instanceof TextRadarHudModule.PlayerRadarEntry playerEntry) {
                  double distance = (double)TextRadarHudModule.access$400().player.method_5739(playerEntry.getPlayer());
                  return distance * (double)(top ? 1 : -1);
               } else {
                  return top ? Double.MAX_VALUE : -Double.MAX_VALUE;
               }
            }));
         }

         // $FF: synthetic method
         private static double lambda$sortEntries$0(boolean top, DynamicEntry entry) {
            if (entry instanceof TextRadarHudModule.PlayerRadarEntry playerEntry) {
               double distance = (double)TextRadarHudModule.access$400().player.method_5739(playerEntry.getPlayer());
               return distance * (double)(top ? 1 : -1);
            } else {
               return top ? Double.MAX_VALUE : -Double.MAX_VALUE;
            }
         }
      },
      ALPHABETICAL {
         public void sortEntries(List<DynamicEntry> entries, boolean top) {
            entries.sort(Comparator.comparing((entry) -> (String)entry.getText().get()));
         }

         // $FF: synthetic method
         private static String lambda$sortEntries$0(DynamicEntry entry) {
            return (String)entry.getText().get();
         }
      },
      LENGTH {
         public void sortEntries(List<DynamicEntry> entries, boolean top) {
            entries.sort(Comparator.comparingDouble((entry) -> (double)(Managers.RENDER.getTextWidth((String)entry.getText().get()) * (float)(top ? -1 : 1))));
         }

         // $FF: synthetic method
         private static double lambda$sortEntries$0(boolean top, DynamicEntry entry) {
            return (double)(Managers.RENDER.getTextWidth((String)entry.getText().get()) * (float)(top ? -1 : 1));
         }
      };

      public abstract void sortEntries(List<DynamicEntry> var1, boolean var2);

      // $FF: synthetic method
      private static RadarSorting[] $values() {
         return new RadarSorting[]{DISTANCE, ALPHABETICAL, LENGTH};
      }
   }
}
