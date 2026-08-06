package net.tidal.client.gui.clickgui.config;

import lombok.Generated;
import net.tidal.client.api.config.Config;
import net.tidal.client.gui.clickgui.Frame;
import net.tidal.client.gui.clickgui.ModuleComponent;
import net.tidal.client.gui.clickgui.components.FrameComponent;

public abstract class ConfigComponent<T> extends FrameComponent {
   private final Config<T> config;
   private final ModuleComponent moduleComponent;
   private float moduleOffset;

   public ConfigComponent(Config<T> config, ModuleComponent moduleComponent, Frame frame, float x, float y, float frameWidth, float frameHeight) {
      super(frame, x, y, frameWidth, frameHeight);
      this.config = config;
      this.moduleComponent = moduleComponent;
      this.getDrawAnim().setStateHard(config.isVisible());
      config.addObserver(this::onConfigUpdate);
   }

   protected void onConfigUpdate(T value) {
   }

   public float getTx() {
      return this.getModuleComponent().getTx();
   }

   public float getTy() {
      ModuleComponent parent = this.getModuleComponent();
      return parent.getTy() + parent.getHeight() + this.y + this.yOffset;
   }

   public void reset() {
   }

   @Generated
   public Config<T> getConfig() {
      return this.config;
   }

   @Generated
   public ModuleComponent getModuleComponent() {
      return this.moduleComponent;
   }

   @Generated
   public float getModuleOffset() {
      return this.moduleOffset;
   }

   @Generated
   public void setModuleOffset(float moduleOffset) {
      this.moduleOffset = moduleOffset;
   }
}
