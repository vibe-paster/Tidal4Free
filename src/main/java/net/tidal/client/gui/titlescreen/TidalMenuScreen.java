package net.tidal.client.gui.titlescreen;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import lombok.Generated;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.util.Window;
import net.minecraft.text.Text;
import net.tidal.client.api.macro.Macro;
import net.tidal.client.gui.clickgui.ClickGuiScreen;
import net.tidal.client.gui.titlescreen.particle.ParticleManager;
import net.tidal.client.gui.titlescreen.particle.snow.SnowManager;
import net.tidal.client.gui.titlescreen.particle.snow.SnowParticle;
import net.tidal.client.impl.module.client.ClickGuiModule;
import net.tidal.client.impl.module.client.TitleScreenModule;

public class TidalMenuScreen extends Screen {
   private final List<MenuButton> buttons;
   private static ParticleManager<SnowParticle> snowManager;
   private final ClickGuiScreen clickGuiScreen;
   private boolean renderingGui;

   public TidalMenuScreen() {
      super(Text.of("Tidal-MainMenu"));
      this.clickGuiScreen = ClickGuiScreen.INSTANCE;
      this.buttons = new ArrayList();
   }

   public void method_25410(MinecraftClient client, int width, int height) {
      super.resize(client, width, height);
      snowManager.reset();
   }

   protected void method_25426() {
      super.init();
      if (snowManager == null) {
         snowManager = TitleScreenModule.INSTANCE.getManager();
      } else {
         snowManager.reset();
      }

      this.resetButtons();
   }

   public void method_25394(DrawContext context, int mouseX, int mouseY, float delta) {
      context.fill(0, 0, this.field_22787.getWindow().getScaledWidth(), this.field_22787.getWindow().getScaledHeight(), -16777216);
      snowManager.update();
      snowManager.render(context);
      double mX = this.renderingGui ? (double)-1.0F : (double)mouseX;
      double mY = this.renderingGui ? (double)-1.0F : (double)mouseY;

      for(MenuButton button : this.buttons) {
         button.render(context, mX, mY, delta);
      }

      if (this.renderingGui) {
         this.clickGuiScreen.method_25394(context, mouseX, mouseY, delta);
      }

   }

   public boolean method_25402(double mouseX, double mouseY, int button) {
      if (this.renderingGui) {
         this.clickGuiScreen.method_25402(mouseX, mouseY, button);
      } else {
         this.buttons.forEach((menuButton) -> menuButton.mouseClicked(mouseX, mouseY, button));
      }

      return super.method_25402(mouseX, mouseY, button);
   }

   public boolean method_25406(double mouseX, double mouseY, int button) {
      if (this.renderingGui) {
         this.clickGuiScreen.method_25406(mouseX, mouseY, button);
      }

      return super.method_25406(mouseX, mouseY, button);
   }

   public boolean method_25401(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
      if (this.renderingGui) {
         this.clickGuiScreen.method_25401(mouseX, mouseY, horizontalAmount, verticalAmount);
      }

      return super.method_25401(mouseX, mouseY, horizontalAmount, verticalAmount);
   }

   public boolean method_25404(int keyCode, int scanCode, int modifiers) {
      if (keyCode == ((Macro)ClickGuiModule.INSTANCE.getKeybind().getValue()).getKeycode()) {
         this.renderingGui = true;
         Window window = this.field_22787.getWindow();
         ClickGuiModule.INSTANCE.setFadeState(true);
         this.clickGuiScreen.method_25423(this.field_22787, window.getScaledWidth(), window.getScaledHeight());
      } else if (keyCode == 256) {
         this.renderingGui = false;
         this.clickGuiScreen.reset();
      } else if (this.renderingGui) {
         this.clickGuiScreen.method_25404(keyCode, scanCode, modifiers);
      }

      return super.method_25404(keyCode, scanCode, modifiers);
   }

   public boolean method_25400(char chr, int modifiers) {
      if (this.renderingGui) {
         this.clickGuiScreen.method_25400(chr, modifiers);
      }

      return super.method_25400(chr, modifiers);
   }

   public boolean method_25422() {
      return false;
   }

   public void resetButtons() {
      this.buttons.clear();
      Window window = this.field_22787.getWindow();
      float scaledWidth = (float)window.getScaledWidth();
      float scaledHeight = (float)window.getScaledHeight();
      float spacing = 10.0F;
      List<MenuButton> allButtons = new ArrayList();
      allButtons.add(new MenuButton(I18n.translate("menu.singleplayer", new Object[0]).toUpperCase(Locale.ROOT), () -> this.field_22787.setScreen(new SelectWorldScreen(this)), 0.0F, 0.0F));
      allButtons.add(new MenuButton(I18n.translate("menu.multiplayer", new Object[0]).toUpperCase(Locale.ROOT), () -> this.field_22787.setScreen(new MultiplayerScreen(this)), 0.0F, 0.0F));
      allButtons.add(new MenuButton(I18n.translate("menu.options", new Object[0]).toUpperCase(Locale.ROOT).replace(".", ""), () -> this.field_22787.setScreen(new OptionsScreen(this, this.field_22787.options)), 0.0F, 0.0F));
      if (this.hasIAS()) {
         allButtons.add(new MenuButton("Accounts".toUpperCase(), () -> this.field_22787.setScreen(this.getAccountScreen(this)), 0.0F, 0.0F));
      }

      String var10003 = I18n.translate("menu.quit", new Object[0]).toUpperCase(Locale.ROOT);
      MinecraftClient var10004 = this.field_22787;
      Objects.requireNonNull(var10004);
      allButtons.add(new MenuButton(var10003, var10004::scheduleStop, 0.0F, 0.0F));
      float totalWidth = 0.0F;

      for(MenuButton button : allButtons) {
         totalWidth += button.getWidth();
      }

      totalWidth += spacing * (float)(allButtons.size() - 1);
      float startX = (scaledWidth - totalWidth) / 2.0F;
      float centerY = scaledHeight / 2.0F + 60.0F;
      float currentX = startX;

      for(MenuButton button : allButtons) {
         this.buttons.add(new MenuButton(button.getName(), button.getRunnable(), currentX, centerY));
         currentX += button.getWidth() + spacing;
      }

   }

   public static void setSnowManager(SnowManager manager) {
      snowManager = manager;
      snowManager.reset();
   }

   public boolean hasIAS() {
      try {
         Class.forName("ru.vidtu.ias.IASMinecraft");
         return true;
      } catch (ClassNotFoundException var2) {
         return false;
      }
   }

   public Screen getAccountScreen(Screen parent) {
      try {
         String screenName = "ru.vidtu.ias.screen.AccountScreen";
         Class<?> screen = Class.forName(screenName);
         Constructor<?> ctr = screen.getDeclaredConstructor(Screen.class);
         ctr.setAccessible(true);
         return (Screen)ctr.newInstance(parent);
      } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException | ClassNotFoundException e) {
         ((ReflectiveOperationException)e).printStackTrace();
         return null;
      }
   }

   @Generated
   public List<MenuButton> getButtons() {
      return this.buttons;
   }

   @Generated
   public ClickGuiScreen getClickGuiScreen() {
      return this.clickGuiScreen;
   }

   @Generated
   public boolean isRenderingGui() {
      return this.renderingGui;
   }
}
