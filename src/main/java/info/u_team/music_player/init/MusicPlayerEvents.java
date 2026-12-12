package info.u_team.music_player.init;

import java.util.List;

import com.mojang.blaze3d.platform.Window;

import info.u_team.music_player.gui.MusicPlayerScreen;
import info.u_team.music_player.gui.controls.PlaybackControls;
import info.u_team.music_player.gui.util.ScreenUtil;
import info.u_team.music_player.lavaplayer.api.queue.ITrackManager;
import info.u_team.music_player.musicplayer.MusicPlayerManager;
import info.u_team.music_player.musicplayer.MusicPlayerUtils;
import info.u_team.music_player.musicplayer.SettingsManager;
import info.u_team.music_player.musicplayer.settings.IngameOverlayPosition;
import info.u_team.music_player.render.RenderOverlayMusicDisplay;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
//? if <=1.21.11 {
/*import net.minecraft.client.gui.GuiGraphics;
*///?} else {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?}
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;

public class MusicPlayerEvents {
	
	private static final SettingsManager settingsManager = MusicPlayerManager.getSettingsManager();
	
	private static RenderOverlayMusicDisplay overlayRender;
	
	public static void onKeyInput() {
		final ITrackManager manager = MusicPlayerManager.getPlayer().getTrackManager();
		
		if (MusicPlayerKeys.OPEN.consumeClick()) {
			openMainScreen();
		} else if (MusicPlayerKeys.PAUSE.consumeClick()) {
			togglePause(manager);
		} else if (MusicPlayerKeys.SKIP_FORWARD.consumeClick()) {
			if (manager.getCurrentTrack() != null) {
				MusicPlayerUtils.skipForward();
			}
		} else if (MusicPlayerKeys.SKIP_BACK.consumeClick()) {
			if (manager.getCurrentTrack() != null) {
				MusicPlayerUtils.skipBack();
			}
		}
	}
	
	private static boolean handleScreenKey(Screen screen, KeyEvent keyEvent) {
		if (!settingsManager.getSettings().isKeyWorkInGui()) {
			return false;
		}
		if (screen.getFocused() instanceof EditBox editBox && editBox.canConsumeInput()) {
			return false;
		}
		final ITrackManager manager = MusicPlayerManager.getPlayer().getTrackManager();
		if (MusicPlayerKeys.OPEN.matches(keyEvent)) {
			if (!(screen instanceof MusicPlayerScreen)) {
				openMainScreen();
				return true;
			}
			return false;
		} else if (MusicPlayerKeys.PAUSE.matches(keyEvent)) {
			return togglePause(manager);
		} else if (MusicPlayerKeys.SKIP_FORWARD.matches(keyEvent)) {
			if (manager.getCurrentTrack() != null) {
				MusicPlayerUtils.skipForward();
				return true;
			}
			return false;
		} else if (MusicPlayerKeys.SKIP_BACK.matches(keyEvent)) {
			if (manager.getCurrentTrack() != null) {
				MusicPlayerUtils.skipBack();
				return true;
			}
			return false;
		}
		return false;
	}
	
	private static void openMainScreen() {
		final Minecraft mc = Minecraft.getInstance();
		final Screen current = ScreenUtil.getCurrentScreen(mc);
		if (!(current instanceof MusicPlayerScreen)) {
			mc.setScreenAndShow(new MusicPlayerScreen(current));
		}
	}
	
	private static boolean togglePause(ITrackManager manager) {
		if (manager.getCurrentTrack() != null) {
			manager.setPaused(!manager.isPaused());
			return true;
		}
		return false;
	}
	
	//? if <=1.21.11 {
	/*public static void onRenderGameOverlay(GuiGraphics guiGraphics, DeltaTracker partialTick) {
		final Minecraft mc = Minecraft.getInstance();
		if (ScreenUtil.getCurrentScreen(mc) == null) {
			if (settingsManager.getSettings().isShowIngameOverlay()) {
				final IngameOverlayPosition position = settingsManager.getSettings().getIngameOverlayPosition();
				
				if (overlayRender == null) {
					overlayRender = new RenderOverlayMusicDisplay();
				}
				
				final Window window = mc.getWindow();
				final int screenWidth = window.getGuiScaledWidth();
				final int screenHeight = window.getGuiScaledHeight();
				
				final int height = overlayRender.getHeight();
				final int width = overlayRender.getWidth();
				
				final int x = position.isLeft() ? 3 : screenWidth - 3 - width;
				final int y = position.isUp() ? 3 : screenHeight - 3 - height;
				
				final org.joml.Matrix3x2fStack poseStack = guiGraphics.pose();
				poseStack.pushMatrix();
				poseStack.translate(x, y);
				overlayRender.render(guiGraphics, 0, 0, partialTick.getGameTimeDeltaPartialTick(false));
				poseStack.popMatrix();
			}
		}
	}
	*///?} elif <=26.3 {
	public static void onRenderGameOverlay(GuiGraphicsExtractor guiGraphics, DeltaTracker partialTick) {
		final Minecraft mc = Minecraft.getInstance();
		if (ScreenUtil.getCurrentScreen(mc) == null) {
			if (settingsManager.getSettings().isShowIngameOverlay()) {
				final IngameOverlayPosition position = settingsManager.getSettings().getIngameOverlayPosition();
				
				if (overlayRender == null) {
					overlayRender = new RenderOverlayMusicDisplay();
				}
				
				final Window window = mc.getWindow();
				final int screenWidth = window.getGuiScaledWidth();
				final int screenHeight = window.getGuiScaledHeight();
				
				final int height = overlayRender.getHeight();
				final int width = overlayRender.getWidth();
				
				final int x = position.isLeft() ? 3 : screenWidth - 3 - width;
				final int y = position.isUp() ? 3 : screenHeight - 3 - height;
				
				final org.joml.Matrix3x2fStack poseStack = guiGraphics.pose();
				poseStack.pushMatrix();
				poseStack.translate(x, y);
				overlayRender.extractRenderState(guiGraphics, 0, 0, partialTick.getGameTimeDeltaPartialTick(false));
				poseStack.popMatrix();
			}
		}
	}
	//?}
	
	//? if >=26.4 {
	/*public static void onRenderGameOverlay(GuiGraphicsExtractor guiGraphics) {
		final Minecraft mc = Minecraft.getInstance();
		if (ScreenUtil.getCurrentScreen(mc) == null) {
			if (settingsManager.getSettings().isShowIngameOverlay()) {
				final IngameOverlayPosition position = settingsManager.getSettings().getIngameOverlayPosition();
				
				if (overlayRender == null) {
					overlayRender = new RenderOverlayMusicDisplay();
				}
				
				final Window window = mc.getWindow();
				final int screenWidth = window.getGuiScaledWidth();
				final int screenHeight = window.getGuiScaledHeight();
				
				final int height = overlayRender.getHeight();
				final int width = overlayRender.getWidth();
				
				final int x = position.isLeft() ? 3 : screenWidth - 3 - width;
				final int y = position.isUp() ? 3 : screenHeight - 3 - height;
				
				final org.joml.Matrix3x2fStack poseStack = guiGraphics.pose();
				poseStack.pushMatrix();
				poseStack.translate(x, y);
				overlayRender.extractRenderState(guiGraphics);
				poseStack.popMatrix();
			}
		}
	}
	*///?}
	
	//? if <=1.21.11 {
	/*private static void addScreenControlsOverlay(Screen screen, PlaybackControls controls) {
		ScreenEvents.afterRender(screen).register((s, guiGraphics, mouseX, mouseY, tickDelta) -> {
			controls.render(guiGraphics, mouseX, mouseY, tickDelta);
		});
	}
	*///?} elif <=26.3 {
	private static void addScreenControlsOverlay(Screen screen, PlaybackControls controls) {
		ScreenEvents.afterExtract(screen).register((s, guiGraphics, mouseX, mouseY, tickDelta) -> {
			controls.extractRenderState(guiGraphics, mouseX, mouseY, tickDelta);
		});
	}
	//?} else {
	/*private static void addScreenControlsOverlay(Screen screen, PlaybackControls controls) {
		ScreenEvents.afterExtract(screen).register((s, guiGraphics) -> {
			controls.extractRenderState(guiGraphics);
		});
	}
	*///?}
	
	public static void register() {
		ClientTickEvents.END_CLIENT_TICK.register(client -> onKeyInput());
		
		ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			ScreenKeyboardEvents.allowKeyPress(screen).register((s, keyEvent) -> !handleScreenKey(s, keyEvent));
			
			if (screen instanceof PauseScreen && settingsManager.getSettings().isShowIngameMenueOverlay()) {
				final PlaybackControls controls = new PlaybackControls(0, 0, scaledWidth);
				
				@SuppressWarnings("unchecked")
				final List<GuiEventListener> list = (List<GuiEventListener>) screen.children();
				list.add(controls);
				
				addScreenControlsOverlay(screen, controls);
				
				ScreenEvents.afterTick(screen).register(s -> controls.tick());
			}
		});
		
		//? if >=26.2 && <26.4 {
		/*net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry.addLast(
			net.minecraft.resources.Identifier.fromNamespaceAndPath("musicplayer", "overlay"),
			(state, partialTick) -> onRenderGameOverlay(state, partialTick)
		);
		*///?}
		//? if >=26.4 {
		/*net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry.addLast(
			net.minecraft.resources.Identifier.fromNamespaceAndPath("musicplayer", "overlay"),
			state -> onRenderGameOverlay(state)
		);
		*///?}
	}
}
