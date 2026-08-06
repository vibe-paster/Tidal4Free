package net.tidal.client.api.module;

import lombok.Generated;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.MacroConfig;
import net.tidal.client.api.macro.Macro;
import net.tidal.client.api.macro.ModuleKeybind;
import net.tidal.client.impl.Managers;
import net.tidal.client.util.text.Formatted;
import net.tidal.eventbus.EventBus;

public class Toggleable extends Module implements Formatted {
   protected final Config<Boolean> enabled = (new BooleanConfig.Builder("Enabled")).setDescription("Module enabled state").setNameAliases("Toggled").setVisible(() -> false).setDefaultValue(false).build();
   protected final Config<Macro> keybind = (new MacroConfig.Builder("Keybind")).setDescription("The module keybind").setNameAliases("Bind").setDefaultValue(new ModuleKeybind(-1, this)).build();
   protected final Config<Boolean> hidden = (new BooleanConfig.Builder("Hidden")).setDescription("Module hidden state").setNameAliases("Drawn").setVisible(() -> false).setDefaultValue(false).build();
   protected final Config<Boolean> notify = (new BooleanConfig.Builder("Notify")).setDescription("Notifies in chat on toggle").setVisible(() -> false).setDefaultValue(false).build();

   public Toggleable(String name, String description, GuiCategory category) {
      super(name, description, category);
      this.registerConfigs(new Config[]{this.keybind, this.hidden, this.notify});
   }

   public Toggleable(String name, String[] nameAliases, String description, GuiCategory category) {
      super(name, nameAliases, description, category);
      this.registerConfigs(new Config[]{this.keybind, this.hidden, this.notify});
   }

   public void enable() {
      EventBus.INSTANCE.subscribe(this);
      EventBus.INSTANCE.dispatch(new ModuleToggleEvent(this, true));
      this.enabled.setValue(true);
      this.onEnable();
      this.onToggle();
   }

   public void disable() {
      this.onDisable();
      this.onToggle();
      this.enabled.setValue(false);
      EventBus.INSTANCE.dispatch(new ModuleToggleEvent(this, false));
      EventBus.INSTANCE.unsubscribe(this);
   }

   public boolean toggle() {
      if (this.isEnabled()) {
         this.disable();
      } else {
         this.enable();
      }

      return this.isEnabled();
   }

   protected void onEnable() {
   }

   protected void onDisable() {
   }

   protected void onToggle() {
   }

   public String getModuleData() {
      return null;
   }

   public boolean isEnabled() {
      return (Boolean)this.enabled.getValue();
   }

   public void resetKeybind() {
      Managers.MACROS.unregister(this.getKeybindMacro());
   }

   public void setKeybind(ModuleKeybind bind) {
      this.resetKeybind();
      this.keybind.setValue(bind);
      Managers.MACROS.register(bind);
   }

   public Macro getKeybindMacro() {
      return this.keybind.getValue();
   }

   public void setHidden(boolean hidden) {
      this.hidden.setValue(hidden);
   }

   public boolean isHidden() {
      return (Boolean)this.hidden.getValue();
   }

   public void setNotify(boolean notify) {
      this.notify.setValue(notify);
   }

   public boolean shouldNotify() {
      return (Boolean)this.notify.getValue();
   }

   @Generated
   public Config<Boolean> getEnabled() {
      return this.enabled;
   }

   @Generated
   public Config<Macro> getKeybind() {
      return this.keybind;
   }

   @Generated
   public Config<Boolean> getHidden() {
      return this.hidden;
   }

   @Generated
   public Config<Boolean> getNotify() {
      return this.notify;
   }
}
