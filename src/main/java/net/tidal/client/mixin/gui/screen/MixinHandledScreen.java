package net.tidal.client.mixin.gui.screen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.tidal.client.impl.event.gui.screen.MouseDraggedEvent;
import net.tidal.client.impl.event.gui.screen.RenderTooltipEvent;
import net.tidal.eventbus.EventBus;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({HandledScreen.class})
public abstract class MixinHandledScreen<T extends ScreenHandler> extends MixinScreen {
   @Shadow
   protected @Nullable Slot field_2787;
   @Shadow
   private boolean field_2783;

   @Shadow
   protected abstract @Nullable Slot method_64240(double var1, double var3);

   @Shadow
   protected abstract void method_2383(Slot var1, int var2, int var3, SlotActionType var4);

   @Inject(
      method = {"drawMouseoverTooltip"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void hookDrawMouseoverTooltip(DrawContext context, int x, int y, CallbackInfo ci) {
      if (this.field_2787 != null) {
         RenderTooltipEvent renderTooltipEvent = new RenderTooltipEvent(context, this.field_2787.getStack(), x, y);
         EventBus.INSTANCE.dispatch(renderTooltipEvent);
         if (renderTooltipEvent.isCanceled()) {
            ci.cancel();
         }

      }
   }

   @Inject(
      method = {"mouseDragged"},
      at = {@At("TAIL")}
   )
   private void hookMouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY, CallbackInfoReturnable<Boolean> cir) {
      MouseDraggedEvent mouseDraggedEvent = new MouseDraggedEvent();
      EventBus.INSTANCE.dispatch(mouseDraggedEvent);
      if (button == 0 && !this.field_2783 && mouseDraggedEvent.isCanceled()) {
         Slot slot = this.method_64240(mouseX, mouseY);
         if (slot != null && slot.hasStack() && Screen.hasShiftDown()) {
            this.method_2383(slot, slot.id, button, SlotActionType.QUICK_MOVE);
         }

      }
   }
}
