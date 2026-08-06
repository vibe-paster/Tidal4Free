package net.tidal.client.api.macro;

import java.util.concurrent.CopyOnWriteArrayList;
import lombok.Generated;
import net.tidal.client.api.GenericFeature;
import net.tidal.client.impl.event.InputEvent;
import net.tidal.eventbus.EventBus;
import net.tidal.eventbus.annotation.EventListener;

public class MacroManager extends GenericFeature {
   private final CopyOnWriteArrayList<Macro> macros = new CopyOnWriteArrayList();

   public MacroManager() {
      super("Macros");
      EventBus.INSTANCE.subscribe(this);
   }

   @EventListener
   public void onKeyboardInput(InputEvent.Keyboard event) {
      if (!this.checkNull() && mc.currentScreen == null) {
         for(Macro macro : this.macros) {
            this.onInput(event.getKey(), event.getAction(), macro, false);
         }

      }
   }

   @EventListener
   public void onMouseInput(InputEvent.Mouse event) {
      if (!this.checkNull() && mc.currentScreen == null) {
         for(Macro macro : this.macros) {
            this.onInput(event.getButton(), event.getAction(), macro, true);
         }

      }
   }

   public void onInput(int eventKey, int action, Macro macro, boolean mouse) {
      int key = macro.getKeycode();
      if (mouse) {
         key -= 348;
      }

      if (key != -1) {
         if (macro instanceof HoldKeybind) {
            HoldKeybind hold = (HoldKeybind)macro;
            if (eventKey != key || action != 1 && action != 2) {
               if (eventKey == key && action == 0) {
                  hold.onKeyRelease();
               }
            } else {
               hold.onKeyPress();
            }
         } else {
            if (action != 1) {
               return;
            }

            if (eventKey == key) {
               macro.onKeyPress();
            }
         }

      }
   }

   public Macro getMacro(String string) {
      for(Macro macro : this.macros) {
         if (!(macro instanceof ModuleKeybind) && macro.getName().equalsIgnoreCase(string)) {
            return macro;
         }
      }

      return null;
   }

   public void register(Macro macro) {
      this.macros.addIfAbsent(macro);
   }

   public void unregister(Macro macro) {
      this.macros.remove(macro);
   }

   @Generated
   public CopyOnWriteArrayList<Macro> getMacros() {
      return this.macros;
   }
}
