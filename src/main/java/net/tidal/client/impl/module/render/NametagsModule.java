package net.tidal.client.impl.module.render;

import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.awt.Color;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import lombok.Generated;
import net.minecraft.block.BlockState;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.ModelTransformationMode;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.ColorConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.ConfigBuilder;
import net.tidal.client.api.config.ConfigGroup;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.event.render.RenderWorldEvent;
import net.tidal.client.impl.event.render.entity.RenderEntityLabelEvent;
import net.tidal.client.impl.imixin.IItemRenderState;
import net.tidal.client.impl.imixin.IItemRenderer;
import net.tidal.client.impl.imixin.ILayerRenderState;
import net.tidal.client.impl.module.client.SocialsModule;
import net.tidal.client.impl.module.client.ThemeModule;
import net.tidal.client.impl.module.impl.RenderModule;
import net.tidal.client.impl.render.ColorUtil;
import net.tidal.client.impl.render.Interpolation;
import net.tidal.client.util.entity.FakePlayerEntity;
import net.tidal.eventbus.annotation.EventListener;
import org.joml.Matrix4f;

public class NametagsModule extends RenderModule {
   public static NametagsModule INSTANCE;
   Config<Boolean> entityIdConfig = (new BooleanConfig.Builder("EntityId")).setDescription("Displays the players entity id").setDefaultValue(false).build();
   Config<Boolean> gamemodeConfig = (new BooleanConfig.Builder("Gamemode")).setDescription("Displays the players gamemode").setDefaultValue(false).build();
   Config<Boolean> pingConfig = (new BooleanConfig.Builder("Ping")).setDescription("Displays the players ping").setDefaultValue(true).build();
   Config<Boolean> healthConfig = (new BooleanConfig.Builder("Health")).setDescription("Displays the players current health").setDefaultValue(true).build();
   Config<Boolean> totemsConfig = (new BooleanConfig.Builder("Totems")).setDescription("Displays the totem count").setDefaultValue(true).build();
   Config<Boolean> itemConfig = (new BooleanConfig.Builder("Item")).setDescription("Displays the name of the players equipped stack").setDefaultValue(true).build();
   Config<Boolean> armorConfig = (new BooleanConfig.Builder("Armor")).setDescription("Displays the players equipped armor").setDefaultValue(true).build();
   Config<Boolean> enchantmentsConfig;
   Config<Float> scalingConfig;
   Config<Float> rangeConfig;
   Config<Boolean> godAppleConfig;
   Config<Color> fillColor;
   Config<Color> outlineColor;
   Config<Boolean> smartConfig;
   Config<Color> phaseColor;
   Config<Void> backgroundConfig;
   Config<Color> sneakColor;
   Config<Color> invisibleColor;
   Config<Color> fakePlayerColor;
   Config<Void> textColorConfig;
   private final List<PlayerEntry> players;
   private final ItemRenderState itemRenderState;

   public NametagsModule() {
      super("Nametags", "Adds info to player nametags", GuiCategory.RENDER);
      ConfigBuilder var10001 = (new BooleanConfig.Builder("Enchantments")).setDescription("Displays the enchantments of equipped armor");
      Config var10002 = this.armorConfig;
      Objects.requireNonNull(var10002);
      this.enchantmentsConfig = var10001.setVisible(var10002::getValue).setDefaultValue(true).build();
      this.scalingConfig = (new NumberConfig.Builder("Scaling")).setMin(0.001F).setMax(0.01F).setDefaultValue(0.003F).build();
      this.rangeConfig = (new NumberConfig.Builder("Range")).setMin(0.0F).setMax(250.0F).setDefaultValue(64.0F).setDescription("Only renders nametags for players within this range").build();
      this.godAppleConfig = (new BooleanConfig.Builder("GodApple")).setDescription("Labels an equipped enchanted golden apple as \"God\" instead of listing its enchantments").setDefaultValue(true).build();
      this.fillColor = (new ColorConfig.Builder("FillColor")).setRgb(Integer.MIN_VALUE).setTransparency(true).setDescription("Background panel color behind the nametag text").build();
      this.outlineColor = (new ColorConfig.Builder("OutlineColor")).setRgb(-1291845632).setTransparency(true).setDescription("Border color around the nametag's background panel").build();
      this.smartConfig = (new BooleanConfig.Builder("Smart")).setDescription("Swaps the panel's outline to PhaseColor when the player is boxed into solid blocks").setDefaultValue(true).build();
      this.phaseColor = (new ColorConfig.Builder("PhaseColor")).setRgb(-50373).setTransparency(true).setVisible(() -> this.smartConfig.getValue()).setDescription("Outline color used when Smart detects the player is phased").build();
      this.backgroundConfig = (new ConfigGroup.Builder("Background")).addAll(this.fillColor, this.outlineColor, this.smartConfig, this.phaseColor).build();
      this.sneakColor = (new ColorConfig.Builder("SneakColor")).setRgb(-26368).setTransparency(true).setDescription("Text color for a sneaking player").build();
      this.invisibleColor = (new ColorConfig.Builder("InvisibleColor")).setRgb(-56064).setTransparency(true).setDescription("Text color for an invisible player").build();
      this.fakePlayerColor = (new ColorConfig.Builder("FakePlayerColor")).setRgb(-1113785).setTransparency(true).setDescription("Text color for a fake/ghost player entity").build();
      this.textColorConfig = (new ConfigGroup.Builder("TextColor")).addAll(this.sneakColor, this.invisibleColor, this.fakePlayerColor).build();
      this.players = new ArrayList();
      this.itemRenderState = new ItemRenderState();
      INSTANCE = this;
   }

   @EventListener
   public void onRenderWorld(RenderWorldEvent.Post event) {
      if (mc.gameRenderer != null && mc.getCameraEntity() != null) {
         MatrixStack matrices = event.getMatrixStack();
         Camera camera = mc.getEntityRenderDispatcher().camera;
         RenderSystem.disableDepthTest();
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.enablePolygonOffset();
         RenderSystem.polygonOffset(1.0F, -3.25E7F);

         for(PlayerEntry playerEntry : this.players) {
            PlayerEntity player = playerEntry.getPlayer();
            if (Managers.RENDER.isVisible(player.method_5829())) {
               float yOff = 2.2F;
               if (player.method_5715()) {
                  yOff = 2.0F;
               } else if (player.method_20448()) {
                  yOff = 1.2F;
               }

               String info = playerEntry.getInfo();
               Vec3d interp = Interpolation.getRenderPosition(player, event.getTickDelta());
               double x = interp.x - camera.getPos().x;
               double y = interp.y + (double)yOff - camera.getPos().y;
               double z = interp.z - camera.getPos().z;
               float distance = (float)Math.sqrt(camera.getPos().squaredDistanceTo(interp.x, interp.y, interp.z));
               float scaling = 0.0018F + (Float)this.scalingConfig.getValue() * distance;
               if ((double)distance <= (double)8.0F) {
                  scaling = 0.0245F;
               }

               matrices.push();
               matrices.translate(x, y, z);
               matrices.multiply(mc.getEntityRenderDispatcher().getRotation());
               matrices.scale(scaling, -scaling, scaling);
               float hwidth = (float)this.getTextWidth(info) / 2.0F;
               int color = this.getNametagColor(player);
               this.drawBackground(matrices, -hwidth, 0.0F, hwidth, this.isPhased(player));
               this.drawText(matrices, info, (float)((int)(-hwidth)), 0.0F, color);
               this.renderItems(matrices, player, (Boolean)this.armorConfig.getValue());
               matrices.pop();
            }
         }

         RenderSystem.disablePolygonOffset();
         RenderSystem.polygonOffset(1.0F, 3.25E7F);
         RenderSystem.enableDepthTest();
         RenderSystem.disableBlend();
      }
   }

   @EventListener
   public void onTickPost(TickEvent.Post event) {
      this.players.clear();
      if (!this.checkNull()) {
         for(Entity entity : mc.world.getEntities()) {
            if (entity instanceof PlayerEntity) {
               PlayerEntity playerEntity = (PlayerEntity)entity;
               if ((entity != mc.player || FreecamModule.INSTANCE.isEnabled()) && (entity == mc.player || !((double)MathHelper.square((Float)this.rangeConfig.getValue()) < entity.squaredDistanceTo(this.getCameraPos())))) {
                  this.players.add(new PlayerEntry(playerEntity));
               }
            }
         }

      }
   }

   @EventListener
   public void onRenderEntityLabel(RenderEntityLabelEvent event) {
      event.cancel();
   }

   private void renderItems(MatrixStack matrices, PlayerEntity player, boolean icons) {
      List<ItemStack> displayItems = new CopyOnWriteArrayList();
      if (!player.method_6079().isEmpty()) {
         displayItems.add(player.method_6079());
      }

      player.getInventory().armor.forEach((armorStack) -> {
         if (!armorStack.isEmpty()) {
            displayItems.add(armorStack);
         }

      });
      if (!player.method_6047().isEmpty()) {
         displayItems.add(player.method_6047());
      }

      Collections.reverse(displayItems);
      float xOffset = 0.0F;
      int yOffset = 0;

      for(ItemStack stack : displayItems) {
         xOffset -= 8.0F;
         if (stack.getEnchantments().getEnchantments().size() > yOffset) {
            yOffset = stack.getEnchantments().getEnchantments().size();
         }
      }

      float enchY = icons ? this.enchantOffset(yOffset) : -5.0F;

      for(ItemStack stack : displayItems) {
         if (icons) {
            matrices.push();
            matrices.translate(xOffset + 8.0F, enchY + 8.0F, 0.0F);
            matrices.scale(16.0F, 16.0F, 0.0F);
            matrices.multiplyPositionMatrix((new Matrix4f()).scaling(1.0F, -1.0F, 1.0F));
            this.renderItem(stack, matrices);
            matrices.pop();
         }

         matrices.push();
         if (icons) {
            this.renderItemOverlay(matrices, stack, (int)xOffset, (int)enchY);
         }

         matrices.scale(0.5F, 0.5F, 0.5F);
         this.renderDurability(matrices, stack, xOffset + 2.0F, enchY - 4.5F);
         if ((Boolean)this.enchantmentsConfig.getValue() && icons) {
            this.renderEnchants(matrices, stack, xOffset + 2.0F, enchY);
         }

         matrices.scale(2.0F, 2.0F, 2.0F);
         matrices.pop();
         xOffset += 16.0F;
      }

      ItemStack heldItem = player.method_6047();
      if (!heldItem.isEmpty()) {
         matrices.scale(0.5F, 0.5F, 0.5F);
         if ((Boolean)this.itemConfig.getValue()) {
            this.renderItemName(matrices, heldItem, 0.0F, enchY - 10.0F);
         }

         matrices.scale(2.0F, 2.0F, 2.0F);
      }
   }

   private void renderEnchants(MatrixStack matrixStack, ItemStack itemStack, float x, float y) {
      if ((Boolean)this.godAppleConfig.getValue() && itemStack.isOf(Items.ENCHANTED_GOLDEN_APPLE)) {
         this.drawText(matrixStack, "God", (float)((int)(x * 2.0F)), (float)((int)(y * 2.0F)), -6732486);
      } else if (itemStack.hasEnchantments()) {
         Set<Object2IntMap.Entry<RegistryEntry<Enchantment>>> enchants = EnchantmentHelper.getEnchantments(itemStack).getEnchantmentEntries();
         float n2 = 0.0F;

         for(Object2IntMap.Entry<RegistryEntry<Enchantment>> e : enchants) {
            int lvl = e.getIntValue();
            StringBuilder enchantString = new StringBuilder();
            String translatedName = Enchantment.getName((RegistryEntry)e.getKey(), lvl).getString();
            if (translatedName.contains("Vanish")) {
               enchantString.append("Van");
            } else if (translatedName.contains("Bind")) {
               enchantString.append("Bind");
            } else {
               int maxLen = lvl > 1 ? 2 : 3;
               if (translatedName.length() > maxLen) {
                  translatedName = translatedName.substring(0, maxLen);
               }

               enchantString.append(translatedName);
               enchantString.append(lvl);
            }

            this.drawText(matrixStack, enchantString.toString(), (float)((int)(x * 2.0F)), (float)((int)((y + n2) * 2.0F)), -1);
            n2 += 4.5F;
         }

      }
   }

   private void renderItemOverlay(MatrixStack matrixStack, ItemStack stack, int x, int y) {
      if (stack.getCount() != 1) {
         String count = String.valueOf(stack.getCount());
         this.drawText(matrixStack, count, (float)(x + 17 - this.getTextWidth(count)), (float)y + 9.0F, -1);
      }

      if (stack.isItemBarVisible()) {
         int i = (int)Math.clamp((double)stack.getItemBarStep() * 0.923076923, (double)0.0F, (double)12.0F);
         int j = stack.getItemBarColor();
         Managers.RENDER.drawRect(matrixStack, (float)(x + 3), (float)(y + 13), 12.0F, 1.0F, -16777216);
         Managers.RENDER.drawRect(matrixStack, (float)(x + 3), (float)(y + 13), (float)i, 1.0F, j | -16777216);
      }

   }

   private void renderDurability(MatrixStack matrixStack, ItemStack itemStack, float x, float y) {
      if (itemStack.isDamageable()) {
         int n = itemStack.getMaxDamage();
         int n2 = itemStack.getDamage();
         int durability = (int)((float)(n - n2) / (float)n * 100.0F);
         int color = ColorUtil.hslToColor((float)(n - n2) / (float)n * 120.0F, 100.0F, 50.0F, 1.0F).getRGB();
         this.drawText(matrixStack, durability + "%", (float)((int)(x * 2.0F)), (float)((int)(y * 2.0F)), color);
      }
   }

   private void renderItem(ItemStack stack, MatrixStack matrices) {
      VertexConsumerProvider.Immediate vertexConsumers = mc.getBufferBuilders().getEntityVertexConsumers();
      ((IItemRenderer)mc.getItemRenderer()).getItemModelManager().update(this.itemRenderState, stack, ModelTransformationMode.GUI, false, mc.world, mc.player, 0);
      RenderLayer renderLayer = RenderLayer.getGuiTextured(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE);

      for(int i = 0; i < ((IItemRenderState)this.itemRenderState).getLayerCount(); ++i) {
         ItemRenderState.LayerRenderState layer = ((IItemRenderState)this.itemRenderState).getLayers()[i];
         ((ILayerRenderState)layer).setRenderLayer(renderLayer);
      }

      this.itemRenderState.render(matrices, vertexConsumers, 15728880, OverlayTexture.DEFAULT_UV);
      vertexConsumers.draw();
   }

   private void renderItemName(MatrixStack matrixStack, ItemStack itemStack, float x, float y) {
      String itemName = itemStack.getName().getString();
      float width = (float)this.getTextWidth(itemName) / 4.0F;
      this.drawText(matrixStack, itemName, (float)((int)((x - width) * 2.0F)), (float)((int)(y * 2.0F)), -1);
   }

   private float enchantOffset(int n) {
      if ((Boolean)this.enchantmentsConfig.getValue() && n > 3) {
         float n2 = -14.0F;
         n2 -= (float)(n - 3) * 4.5F;
         return n2;
      } else {
         return -18.0F;
      }
   }

   private void drawBackground(MatrixStack matrices, float left, float top, float right, boolean phased) {
      float pad = 1.0F;
      float bottom = top + this.getTextHeight();
      float thickness = 0.5F;
      Managers.RENDER.drawRect(matrices, left - pad, top - pad, right - left + pad * 2.0F, bottom - top + pad * 2.0F, ((Color)this.fillColor.getValue()).getRGB());
      int outline = (Boolean)this.smartConfig.getValue() && phased ? ((Color)this.phaseColor.getValue()).getRGB() : ((Color)this.outlineColor.getValue()).getRGB();
      Managers.RENDER.drawRect(matrices, left - pad, top - pad, right - left + pad * 2.0F, thickness, outline);
      Managers.RENDER.drawRect(matrices, left - pad, bottom + pad - thickness, right - left + pad * 2.0F, thickness, outline);
      Managers.RENDER.drawRect(matrices, left - pad, top - pad, thickness, bottom - top + pad * 2.0F, outline);
      Managers.RENDER.drawRect(matrices, right + pad - thickness, top - pad, thickness, bottom - top + pad * 2.0F, outline);
   }

   private float getTextHeight() {
      return 9.0F;
   }

   private boolean isPhased(Entity entity) {
      float width = entity.getDimensions(entity.getPose()).width() * 0.8F;
      Vec3d center = entity.method_5829().getCenter();
      Box box = Box.of(center, (double)width, (double)(entity.getHeight() * 0.5F), (double)width);
      return BlockPos.stream(box).anyMatch((pos) -> {
         BlockState state = mc.world.method_8320(pos);
         return !state.method_26215() && state.method_26228(mc.world, pos);
      });
   }

   private int getNametagColor(PlayerEntity player) {
      if (player == mc.player) {
         return ThemeModule.INSTANCE.getPrimaryColor().getRGB();
      } else if (Managers.SOCIAL.isFriend((Entity)player)) {
         return SocialsModule.INSTANCE.getFriendsColor().getRGB();
      } else if (Managers.SOCIAL.isEnemy((Entity)player)) {
         return SocialsModule.INSTANCE.getEnemiesColor().getRGB();
      } else if (player.method_5767()) {
         return ((Color)this.invisibleColor.getValue()).getRGB();
      } else if (player instanceof FakePlayerEntity) {
         return ((Color)this.fakePlayerColor.getValue()).getRGB();
      } else {
         return player.method_5715() ? ((Color)this.sneakColor.getValue()).getRGB() : -1;
      }
   }

   public class PlayerEntry {
      private final PlayerEntity player;
      private final String info;

      public PlayerEntry(PlayerEntity player) {
         this.player = player;
         StringBuilder builder = new StringBuilder(player.method_5477().getString());
         builder.append(" ");
         if ((Boolean)NametagsModule.this.entityIdConfig.getValue()) {
            builder.append("ID: ").append(player.method_5628()).append(" ");
         }

         if ((Boolean)NametagsModule.this.gamemodeConfig.getValue()) {
            if (player.isCreative()) {
               builder.append("[C] ");
            } else if (player.method_7325()) {
               builder.append("[I] ");
            } else {
               builder.append("[S] ");
            }
         }

         if ((Boolean)NametagsModule.this.pingConfig.getValue() && NametagsModule.mc.getNetworkHandler() != null) {
            PlayerListEntry playerEntry = NametagsModule.mc.getNetworkHandler().getPlayerListEntry(player.getGameProfile().getId());
            if (playerEntry != null) {
               builder.append(playerEntry.getLatency());
               builder.append("ms ");
            }
         }

         if ((Boolean)NametagsModule.this.healthConfig.getValue()) {
            double health = (double)(player.method_6032() + player.method_6067());
            Formatting hcolor;
            if (health > (double)18.0F) {
               hcolor = Formatting.GREEN;
            } else if (health > (double)16.0F) {
               hcolor = Formatting.DARK_GREEN;
            } else if (health > (double)12.0F) {
               hcolor = Formatting.YELLOW;
            } else if (health > (double)8.0F) {
               hcolor = Formatting.GOLD;
            } else if (health > (double)4.0F) {
               hcolor = Formatting.RED;
            } else {
               hcolor = Formatting.DARK_RED;
            }

            BigDecimal bigDecimal = new BigDecimal(health);
            bigDecimal = bigDecimal.setScale(1, RoundingMode.HALF_UP);
            builder.append(hcolor);
            builder.append(bigDecimal.doubleValue());
            builder.append(" ");
         }

         if ((Boolean)NametagsModule.this.totemsConfig.getValue() && player != NametagsModule.mc.player) {
            int totems = Managers.TOTEM.getTotems(player);
            if (totems > 0) {
               builder.append(Formatting.WHITE);
               builder.append(-totems);
               builder.append(" ");
            }
         }

         this.info = builder.toString().trim();
      }

      @Generated
      public PlayerEntity getPlayer() {
         return this.player;
      }

      @Generated
      public String getInfo() {
         return this.info;
      }
   }
}
