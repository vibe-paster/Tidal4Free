package net.tidal.client.util.input;

import java.util.Arrays;
import lombok.Generated;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;

public final class InputUtil {
   private static final GameOptions options;

   public static PlayerInput inputJumping(PlayerInput playerInput, boolean jumping) {
      return input(playerInput, jumping, playerInput.sneak(), playerInput.sprint());
   }

   public static PlayerInput inputSneaking(PlayerInput playerInput, boolean sneaking) {
      return input(playerInput, playerInput.jump(), sneaking, playerInput.sprint());
   }

   public static PlayerInput inputSprinting(PlayerInput playerInput, boolean sprinting) {
      return input(playerInput, playerInput.jump(), playerInput.sneak(), sprinting);
   }

   public static PlayerInput input(PlayerInput playerInput, boolean jumping, boolean sneaking, boolean sprinting) {
      return new PlayerInput(playerInput.forward(), playerInput.backward(), playerInput.left(), playerInput.right(), jumping, sneaking, sprinting);
   }

   public static boolean isInputtingHotbar() {
      for(KeyBinding binding : options.hotbarKeys) {
         if (binding.isPressed()) {
            return true;
         }
      }

      return false;
   }

   public static KeyBinding[] getMovementKeys() {
      return new KeyBinding[]{options.forwardKey, options.backKey, options.leftKey, options.rightKey};
   }

   public static boolean isInputtingMovement() {
      return Arrays.stream(getMovementKeys()).anyMatch(KeyBinding::isPressed);
   }

   public static Direction getDirectionFromInput(Direction facing) {
      boolean forward = options.forwardKey.isPressed();
      boolean backward = options.backKey.isPressed();
      boolean left = options.leftKey.isPressed();
      boolean right = options.rightKey.isPressed();
      if (forward && !backward) {
         return facing;
      } else if (backward && !forward) {
         return facing.getOpposite();
      } else if (left && !right) {
         return facing.rotateYClockwise();
      } else {
         return right && !left ? facing.rotateYCounterclockwise() : null;
      }
   }

   public static float getYawFromInput(float yaw) {
      boolean forward = options.forwardKey.isPressed();
      boolean backward = options.backKey.isPressed();
      boolean left = options.leftKey.isPressed();
      boolean right = options.rightKey.isPressed();
      if (forward && !backward) {
         if (left && !right) {
            yaw -= 45.0F;
         } else if (right && !left) {
            yaw += 45.0F;
         }
      } else if (backward && !forward) {
         yaw += 180.0F;
         if (left && !right) {
            yaw += 45.0F;
         } else if (right && !left) {
            yaw -= 45.0F;
         }
      } else if (left && !right) {
         yaw -= 90.0F;
      } else if (right && !left) {
         yaw += 90.0F;
      }

      return MathHelper.wrapDegrees(yaw);
   }

   @Generated
   private InputUtil() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }

   static {
      options = MinecraftClient.getInstance().options;
   }
}
