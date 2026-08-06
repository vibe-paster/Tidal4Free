package net.tidal.client.gui.clickgui;

import java.awt.Color;
import java.util.Collection;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.ConfigGroup;
import net.tidal.client.api.config.SoundListConfig;
import net.tidal.client.api.config.ToggleableConfigGroup;
import net.tidal.client.api.macro.Macro;
import net.tidal.client.api.module.Module;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.gui.clickgui.config.CheckboxComponent;
import net.tidal.client.gui.clickgui.config.ConfigComponent;
import net.tidal.client.gui.clickgui.config.KeyListenerComponent;
import net.tidal.client.gui.clickgui.config.SelectorComponent;
import net.tidal.client.gui.clickgui.config.SliderComponent;
import net.tidal.client.gui.clickgui.config.TextboxComponent;
import net.tidal.client.gui.clickgui.config.picker.ColorPickerComponent;
import net.tidal.client.gui.clickgui.config.picker.GroupComponent;
import net.tidal.client.gui.clickgui.config.picker.RegistryPickerComponent;
import net.tidal.client.gui.clickgui.config.picker.SoundListPickerComponent;
import net.tidal.client.gui.clickgui.config.picker.ToggleableGroupComponent;

public class ComponentFactory {
   public ModuleComponent createModuleComponent(Module module, Frame frame, float x, float y, float width, float height) {
      if (module instanceof Toggleable toggleable) {
         return new ToggleModuleComponent(toggleable, frame, x, y, width, height);
      } else {
         return new ModuleComponent(module, frame, x, y, width, height);
      }
   }

   public ConfigComponent<?> createConfigComponent(Config<?> config, ModuleComponent moduleComponent, Frame frame, float x, float y, float width, float height) {
      if (config.getChildren().isEmpty()) {
         if (config.getValue() instanceof Macro) {
            return new KeyListenerComponent(config, moduleComponent, frame, x, y, width, height);
         } else if (config.getValue() instanceof Boolean) {
            return new CheckboxComponent(config, moduleComponent, frame, x, y, width, height);
         } else if (config.getValue() instanceof Double) {
            return new SliderComponent(config, moduleComponent, frame, x, y, width, height);
         } else if (config.getValue() instanceof Float) {
            return new SliderComponent(config, moduleComponent, frame, x, y, width, height);
         } else if (config.getValue() instanceof Integer) {
            return new SliderComponent(config, moduleComponent, frame, x, y, width, height);
         } else if (config.getValue() instanceof Enum) {
            return new SelectorComponent(config, moduleComponent, frame, x, y, width, height);
         } else if (config.getValue() instanceof Color) {
            return new ColorPickerComponent(config, moduleComponent, frame, x, y, width, height);
         } else if (config.getValue() instanceof String) {
            return new TextboxComponent(config, moduleComponent, frame, x, y, width, height);
         } else if (config instanceof SoundListConfig) {
            return new SoundListPickerComponent(config, moduleComponent, frame, x, y, width, height);
         } else if (config.getValue() instanceof Collection) {
            return new RegistryPickerComponent(config, moduleComponent, frame, x, y, width, height);
         } else {
            throw new IllegalArgumentException("No component exists for the config type: " + config.getClass().getCanonicalName());
         }
      } else if (config.getValue() instanceof Boolean) {
         ToggleableGroupComponent group = new ToggleableGroupComponent(config, moduleComponent, frame, x, y, width, height);

         for(Config<?> cfg : (ToggleableConfigGroup)config) {
            ConfigComponent<?> component = this.createConfigComponent(cfg, moduleComponent, frame, x + 2.0F, y, width - 2.0F, height);
            group.getComponents().add(component);
            frame.getAllComponents().add(component);
         }

         return group;
      } else {
         GroupComponent groupComponent = new GroupComponent(config, moduleComponent, frame, x, y, width, height);

         for(Config<?> cfg : (ConfigGroup)config) {
            ConfigComponent<?> component = this.createConfigComponent(cfg, moduleComponent, frame, x + 2.0F, y, width - 2.0F, height);
            groupComponent.getComponents().add(component);
            frame.getAllComponents().add(component);
         }

         return groupComponent;
      }
   }
}
