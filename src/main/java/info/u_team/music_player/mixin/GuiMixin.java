package info.u_team.music_player.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import info.u_team.music_player.init.MusicPlayerEvents;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
//? if <=1.21.11 {
/*import net.minecraft.client.gui.GuiGraphics;
*///?} else {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?}

//? if <=26.1.2 {
@Mixin(Gui.class)
public class GuiMixin {
	
	//? if <=1.21.11 {
/*	@Inject(method = "render", at = @At("RETURN"))
	public void onRender(GuiGraphics guiGraphics, DeltaTracker partialTick, CallbackInfo ci) {
*///?} else {
	@Inject(method = "extractRenderState", at = @At("RETURN"))
	public void onExtractRenderState(GuiGraphicsExtractor guiGraphics, DeltaTracker partialTick, CallbackInfo ci) {
//?}
		MusicPlayerEvents.onRenderGameOverlay(guiGraphics, partialTick);
	}
	
}
//?}
