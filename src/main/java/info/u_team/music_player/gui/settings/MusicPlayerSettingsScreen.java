package info.u_team.music_player.gui.settings;

import java.util.List;

import info.u_team.music_player.gui.MusicPlayerScreen;
import info.u_team.music_player.gui.util.GuiTrackUtils;
import info.u_team.music_player.lavaplayer.api.IMusicPlayer;
import info.u_team.music_player.lavaplayer.api.util.AudioUtil;
import info.u_team.music_player.musicplayer.MusicPlayerManager;
import info.u_team.music_player.musicplayer.settings.IngameOverlayPosition;
import info.u_team.music_player.musicplayer.settings.Settings;
//? if <=1.21.11 {
/*import net.minecraft.client.gui.GuiGraphics;
*///?} else {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?}
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Settings screen for Music Player Extended.
 * Provides toggles, audio device selection, and speed/pitch sliders
 * built with native Minecraft GUI widgets.
 */
public class MusicPlayerSettingsScreen extends Screen {
	
	private static final int PADDING = 14;
	private static final int HEADER_OFFSET = 18;
	private static final int ROW_HEIGHT = 20;
	private static final int ROW_GAP = 4;
	
	private static final String[] SETTING_LABELS = {
		"Ingame Overlay", "Menu Overlay", "Keybinds in GUI",
		"Overlay Position:", "Speed:", "Pitch:", "Audio Device:"
	};
	
	private final Screen parentScreen;
	private SpeedSlider speedSlider;
	private PitchSlider pitchSlider;
	
	public MusicPlayerSettingsScreen(Screen parentScreen) {
		super(Component.literal("Settings"));
		this.parentScreen = parentScreen;
	}
	
	@Override
	protected void init() {
		super.init();
		
		final Settings settings = MusicPlayerManager.getSettingsManager().getSettings();
		final IMusicPlayer player = MusicPlayerManager.getPlayer();
		
		final int contentWidth = this.width - PADDING * 2;
		final int labelWidth = 120;
		final int controlX = PADDING + labelWidth;
		final int maxControlWidth = Math.max(80, contentWidth - labelWidth - 8);
		int currentY = PADDING + HEADER_OFFSET + 4;
		
		addRenderableWidget(createToggleButton(
				controlX, currentY, 60,
				settings.isShowIngameOverlay(),
				settings::setShowIngameOverlay
		));
		currentY += ROW_HEIGHT + ROW_GAP;
		
		addRenderableWidget(createToggleButton(
				controlX, currentY, 60,
				settings.isShowIngameMenueOverlay(),
				settings::setShowIngameMenueOverlay
		));
		currentY += ROW_HEIGHT + ROW_GAP;
		
		addRenderableWidget(createToggleButton(
				controlX, currentY, 60,
				settings.isKeyWorkInGui(),
				settings::setKeyWorkInGui
		));
		currentY += ROW_HEIGHT + ROW_GAP;
		
		Button posBtn = Button.builder(
				Component.literal(getPositionName(settings.getIngameOverlayPosition())),
				button -> {
					final IngameOverlayPosition newPos = IngameOverlayPosition.forwardCycle(settings.getIngameOverlayPosition());
					settings.setIngameOverlayPosition(newPos);
					button.setMessage(Component.literal(getPositionName(newPos)));
				}
		).bounds(controlX, currentY, Math.min(120, maxControlWidth), ROW_HEIGHT).build();
		addRenderableWidget(posBtn);
		currentY += ROW_HEIGHT + ROW_GAP;
		
		final int resetBtnWidth = 44;
		final int sliderWidth = Math.max(60, maxControlWidth - resetBtnWidth - 4);
		
		speedSlider = new SpeedSlider(controlX, currentY, sliderWidth, ROW_HEIGHT);
		addRenderableWidget(speedSlider);
		addRenderableWidget(Button.builder(Component.literal("1.0x"), button -> {
			player.setSpeed(1.0F);
			speedSlider.syncFromPlayer();
		}).bounds(controlX + sliderWidth + 4, currentY, resetBtnWidth, ROW_HEIGHT).build());
		currentY += ROW_HEIGHT + ROW_GAP;
		
		pitchSlider = new PitchSlider(controlX, currentY, sliderWidth, ROW_HEIGHT);
		addRenderableWidget(pitchSlider);
		addRenderableWidget(Button.builder(Component.literal("1.0x"), button -> {
			player.setPitch(1.0F);
			pitchSlider.syncFromPlayer();
		}).bounds(controlX + sliderWidth + 4, currentY, resetBtnWidth, ROW_HEIGHT).build());
		currentY += ROW_HEIGHT + ROW_GAP;
		
		final List<String> devices = AudioUtil.findAudioDevices(player.getSpeakerInfo());
		final String initialDevice = getCurrentDeviceLabel(player, devices);
		Button deviceBtn = Button.builder(
				Component.literal(GuiTrackUtils.trimToWith(initialDevice, maxControlWidth - 10)),
				button -> {
					final List<String> currentDevices = AudioUtil.findAudioDevices(player.getSpeakerInfo());
					if (currentDevices.isEmpty()) {
						button.setMessage(Component.literal("No Audio Device"));
						return;
					}
					final String active = player.getMixer();
					// Fall back to the first (preferably shared default) device when the saved one no longer exists,
					// which previously selected a stale/wrong device after an OS audio server restart.
					final int idx = active == null ? -1 : currentDevices.indexOf(active);
					final String next = currentDevices.get((idx + 1) % currentDevices.size());
					player.setMixer(next);
					settings.setMixerName(next);
					button.setMessage(Component.literal(GuiTrackUtils.trimToWith(next, maxControlWidth - 10)));
				}
		).bounds(controlX, currentY, maxControlWidth, ROW_HEIGHT).build();
		deviceBtn.active = !devices.isEmpty();
		addRenderableWidget(deviceBtn);
		currentY += ROW_HEIGHT + ROW_GAP + 6;
		
		final int backY = Math.min(this.height - PADDING - 10, currentY);
		Button backBtn = Button.builder(Component.literal("Back"), button -> onClose())
				.bounds(this.width / 2 - 50, backY, 100, ROW_HEIGHT).build();
		addRenderableWidget(backBtn);
	}
	
	private String getCurrentDeviceLabel(IMusicPlayer player, List<String> devices) {
		final String mixer = player.getMixer();
		if (mixer != null && !mixer.isEmpty()) {
			if (!devices.isEmpty() && devices.get(0).equals(mixer)) {
				return mixer + " (default)";
			}
			return mixer;
		}
		return devices.isEmpty() ? "No Audio Device" : devices.get(0) + " (default)";
	}
	
	//? if <=1.21.11 {
	/*@Override
	public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
		guiGraphics.drawString(this.font, "Music Player Extended - Settings", PADDING, PADDING, 0xFFFFFF00, false);
		
		int settingsAreaY = PADDING + HEADER_OFFSET;
		int settingsAreaHeight = Math.max(40, this.height - settingsAreaY - PADDING - 24);
		guiGraphics.fill(PADDING, settingsAreaY, this.width - PADDING, settingsAreaY + settingsAreaHeight, 0xAA202020);
		
		int currentY = settingsAreaY + 4;
		for (String label : SETTING_LABELS) {
			guiGraphics.drawString(this.font, label, PADDING + 8, currentY + 6, 0xFFFFFFFF, false);
			currentY += ROW_HEIGHT + ROW_GAP;
		}
		
		super.render(guiGraphics, mouseX, mouseY, partialTick);
	}
	*///?} else if <=26.3 {
	@Override
	public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
		guiGraphics.text(this.font, "Music Player Extended - Settings", PADDING, PADDING, 0xFFFFFF00, false);
		
		int settingsAreaY = PADDING + HEADER_OFFSET;
		int settingsAreaHeight = Math.max(40, this.height - settingsAreaY - PADDING - 24);
		guiGraphics.fill(PADDING, settingsAreaY, this.width - PADDING, settingsAreaY + settingsAreaHeight, 0xAA202020);
		
		int currentY = settingsAreaY + 4;
		for (String label : SETTING_LABELS) {
			guiGraphics.text(this.font, label, PADDING + 8, currentY + 6, 0xFFFFFFFF, false);
			currentY += ROW_HEIGHT + ROW_GAP;
		}
		
		super.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
	}
	//?} else {
	/*@Override
	public void extractRenderState(GuiGraphicsExtractor guiGraphics) {
		guiGraphics.text(this.font, "Music Player Extended - Settings", PADDING, PADDING, 0xFFFFFF00, false);
		
		int settingsAreaY = PADDING + HEADER_OFFSET;
		int settingsAreaHeight = Math.max(40, this.height - settingsAreaY - PADDING - 24);
		guiGraphics.fill(PADDING, settingsAreaY, this.width - PADDING, settingsAreaY + settingsAreaHeight, 0xAA202020);
		
		int currentY = settingsAreaY + 4;
		for (String label : SETTING_LABELS) {
			guiGraphics.text(this.font, label, PADDING + 8, currentY + 6, 0xFFFFFFFF, false);
			currentY += ROW_HEIGHT + ROW_GAP;
		}
		
		super.extractRenderState(guiGraphics);
	}
	*///?}
	
	private Button createToggleButton(int x, int y, int width, boolean initialValue, java.util.function.Consumer<Boolean> onChange) {
		return Button.builder(
				Component.literal(initialValue ? "ON" : "OFF"),
				button -> {
					final boolean current = button.getMessage().getString().equals("ON");
					final boolean newVal = !current;
					button.setMessage(Component.literal(newVal ? "ON" : "OFF"));
					onChange.accept(newVal);
				}
		).bounds(x, y, width, ROW_HEIGHT).build();
	}
	
	private String getPositionName(IngameOverlayPosition pos) {
		return switch (pos) {
			case UP_LEFT -> "Top Left";
			case UP_RIGHT -> "Top Right";
			case DOWN_RIGHT -> "Bottom Right";
			case DOWN_LEFT -> "Bottom Left";
		};
	}
	
	@Override
	public void onClose() {
		minecraft.setScreenAndShow(parentScreen != null ? parentScreen : new MusicPlayerScreen());
	}
	
	@Override
	public boolean isPauseScreen() {
		return false;
	}
	
	private static double toSliderValue(float multiplier) {
		return Math.max(0.0, Math.min(1.0, (multiplier - 0.05) / 9.95));
	}
	
	private static float fromSliderValue(double sliderValue) {
		return (float) (0.05 + sliderValue * 9.95);
	}
	
	private static class SpeedSlider extends AbstractSliderButton {
		
		public SpeedSlider(int x, int y, int width, int height) {
			super(x, y, width, height,
					Component.literal(String.format("%.2fx", MusicPlayerManager.getPlayer().getSpeed())),
					toSliderValue(MusicPlayerManager.getPlayer().getSpeed()));
		}
		
		public void syncFromPlayer() {
			this.value = toSliderValue(MusicPlayerManager.getPlayer().getSpeed());
			updateMessage();
		}
		
		@Override
		protected void updateMessage() {
			setMessage(Component.literal(String.format("%.2fx", fromSliderValue(value))));
		}
		
		@Override
		protected void applyValue() {
			MusicPlayerManager.getPlayer().setSpeed(fromSliderValue(value));
		}
	}
	
	private static class PitchSlider extends AbstractSliderButton {
		
		public PitchSlider(int x, int y, int width, int height) {
			super(x, y, width, height,
					Component.literal(String.format("%.2fx", MusicPlayerManager.getPlayer().getPitch())),
					toSliderValue(MusicPlayerManager.getPlayer().getPitch()));
		}
		
		public void syncFromPlayer() {
			this.value = toSliderValue(MusicPlayerManager.getPlayer().getPitch());
			updateMessage();
		}
		
		@Override
		protected void updateMessage() {
			setMessage(Component.literal(String.format("%.2fx", fromSliderValue(value))));
		}
		
		@Override
		protected void applyValue() {
			MusicPlayerManager.getPlayer().setPitch(fromSliderValue(value));
		}
	}
}
