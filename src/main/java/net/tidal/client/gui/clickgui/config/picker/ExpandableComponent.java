package net.tidal.client.gui.clickgui.config.picker;

import lombok.Generated;
import net.tidal.client.api.config.Config;
import net.tidal.client.gui.clickgui.Frame;
import net.tidal.client.gui.clickgui.ModuleComponent;
import net.tidal.client.gui.clickgui.config.ConfigComponent;
import net.tidal.client.impl.render.Easing;
import net.tidal.client.impl.render.animation.Animation;

public abstract class ExpandableComponent<T> extends ConfigComponent<T> {
   protected boolean pickerOpen;
   protected final Animation collapseAnim;

   public ExpandableComponent(Config<T> config, ModuleComponent moduleComponent, Frame frame, float x, float y, float frameWidth, float frameHeight) {
      super(config, moduleComponent, frame, x, y, frameWidth, frameHeight);
      this.collapseAnim = new Animation(false, 200.0F, Easing.CUBIC_OUT);
   }

   public abstract float getComponentHeight();

   @Generated
   public void setPickerOpen(boolean pickerOpen) {
      this.pickerOpen = pickerOpen;
   }
}
