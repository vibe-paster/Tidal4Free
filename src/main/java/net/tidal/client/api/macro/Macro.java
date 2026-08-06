package net.tidal.client.api.macro;

import com.google.gson.JsonObject;
import lombok.Generated;
import net.tidal.client.api.LoggingFeature;
import net.tidal.client.api.Serializable;
import net.tidal.client.impl.Managers;

public class Macro extends LoggingFeature implements Serializable {
   private int keycode;
   private final String command;
   private boolean hold;

   public Macro(String name, int keycode, String command) {
      super(name);
      this.keycode = keycode;
      this.command = command;
   }

   public void onKeyPress() {
      this.execute(this.getCommand());
   }

   public void execute(String command) {
      try {
         Managers.COMMANDS.execute(command);
      } catch (Exception e) {
         this.sendErrorChatMessage("Failed to execute Macro: " + this.getName());
         e.printStackTrace();
      }

   }

   public JsonObject toJson() {
      JsonObject jsonObject = new JsonObject();
      jsonObject.addProperty("keycode", this.getKeycode());
      jsonObject.addProperty("command", this.getCommand());
      return jsonObject;
   }

   @Generated
   public int getKeycode() {
      return this.keycode;
   }

   @Generated
   public String getCommand() {
      return this.command;
   }

   @Generated
   public boolean isHold() {
      return this.hold;
   }

   @Generated
   public void setKeycode(int keycode) {
      this.keycode = keycode;
   }

   @Generated
   public void setHold(boolean hold) {
      this.hold = hold;
   }
}
