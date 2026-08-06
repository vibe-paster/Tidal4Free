package net.tidal.client.impl.event;

import lombok.Generated;
import net.tidal.eventbus.Event;

public class InputEvent extends Event {
   public static class Mouse extends InputEvent {
      private final int button;
      private final int action;
      private final int mods;

      @Generated
      public Mouse(int button, int action, int mods) {
         this.button = button;
         this.action = action;
         this.mods = mods;
      }

      @Generated
      public int getButton() {
         return this.button;
      }

      @Generated
      public int getAction() {
         return this.action;
      }

      @Generated
      public int getMods() {
         return this.mods;
      }
   }

   public static class Keyboard extends InputEvent {
      private final int key;
      private final int scancode;
      private final int action;
      private final int modifiers;

      @Generated
      public Keyboard(int key, int scancode, int action, int modifiers) {
         this.key = key;
         this.scancode = scancode;
         this.action = action;
         this.modifiers = modifiers;
      }

      @Generated
      public int getKey() {
         return this.key;
      }

      @Generated
      public int getScancode() {
         return this.scancode;
      }

      @Generated
      public int getAction() {
         return this.action;
      }

      @Generated
      public int getModifiers() {
         return this.modifiers;
      }
   }
}
