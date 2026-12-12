package info.u_team.music_player.gui.controls;

import java.util.ArrayList;
import java.util.List;

import info.u_team.music_player.gui.MusicPlayerScreen;
import info.u_team.music_player.gui.settings.MusicPlayerSettingsScreen;
import info.u_team.music_player.gui.util.GuiTrackUtils;
import info.u_team.music_player.gui.util.ScreenUtil;
import info.u_team.music_player.init.MusicPlayerResources;
import info.u_team.music_player.lavaplayer.api.audio.IAudioTrack;
import info.u_team.music_player.lavaplayer.api.queue.ITrackManager;
import info.u_team.music_player.musicplayer.MusicPlayerManager;
import info.u_team.music_player.musicplayer.MusicPlayerUtils;
import info.u_team.music_player.musicplayer.settings.Repeat;
import info.u_team.music_player.musicplayer.settings.Settings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
//? if <=1.21.11 {
/*import net.minecraft.client.gui.GuiGraphics;
*///?} else {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?}
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class PlaybackControls extends AbstractContainerEventHandler implements Renderable, NarratableEntry {
	
	private final ITrackManager trackManager;
	private final Settings settings;
	
	private final List<GuiEventListener> children = new ArrayList<>();
	private final List<Renderable> renderables = new ArrayList<>();
	
	private int x, y, width, height;
	
	private boolean shuffleActive;
	private Repeat currentRepeat;
	private Identifier currentPlayTexture;
	
	private String cachedTitle = "";
	private String cachedAuthor = "";
	
	private TextureButton shuffleButton;
	private TextureButton playPauseButton;
	private TextureButton repeatButton;
	private VolumeSlider volumeSlider;
	
	public PlaybackControls(int x, int y, int width) {
		this.x = x;
		this.y = y;
		this.width = width;
		this.height = 50;
		
		this.trackManager = MusicPlayerManager.getPlayer().getTrackManager();
		this.settings = MusicPlayerManager.getSettingsManager().getSettings();
		this.shuffleActive = settings.isShuffle();
		this.currentRepeat = settings.getRepeat();
		this.currentPlayTexture = getPlayPauseTexture();
		
		buildControls();
	}
	
	private void buildControls() {
		children.clear();
		renderables.clear();
		
		final int iconSize = 16;
		final int buttonSpacing = 4;
		
		final int totalButtonsWidth = (iconSize * 5) + (buttonSpacing * 4);
		int centerX = x + (width / 2) - (totalButtonsWidth / 2);
		int centerY = y + (height / 2) - (iconSize / 2);
		
		shuffleButton = new TextureButton(centerX, centerY, iconSize, iconSize,
				MusicPlayerResources.TEXTURE_SHUFFLE, 128, 128, () -> {
			settings.setShuffle(!settings.isShuffle());
			syncState();
		});
		addWidget(shuffleButton);
		centerX += iconSize + buttonSpacing;
		
		TextureButton skipBackButton = new TextureButton(centerX, centerY, iconSize, iconSize,
				MusicPlayerResources.TEXTURE_SKIP_BACK, 128, 128, () -> {
			if (trackManager.getCurrentTrack() != null) {
				MusicPlayerUtils.skipBack();
			}
		});
		skipBackButton.setTooltip(Tooltip.create(Component.literal("Skip Back")));
		addWidget(skipBackButton);
		centerX += iconSize + buttonSpacing;
		
		playPauseButton = new TextureButton(centerX, centerY, iconSize, iconSize,
				currentPlayTexture, 128, 128, () -> {
			if (trackManager.getCurrentTrack() != null) {
				trackManager.setPaused(!trackManager.isPaused());
				syncState();
			}
		});
		addWidget(playPauseButton);
		centerX += iconSize + buttonSpacing;
		
		TextureButton skipForwardButton = new TextureButton(centerX, centerY, iconSize, iconSize,
				MusicPlayerResources.TEXTURE_SKIP_FORWARD, 128, 128, () -> {
			if (trackManager.getCurrentTrack() != null) {
				MusicPlayerUtils.skipForward();
			}
		});
		skipForwardButton.setTooltip(Tooltip.create(Component.literal("Skip Forward")));
		addWidget(skipForwardButton);
		centerX += iconSize + buttonSpacing;
		
		repeatButton = new TextureButton(centerX, centerY, iconSize, iconSize,
				currentRepeat.getResource(), 128, 128, () -> {
			settings.setRepeat(Repeat.forwardCycle(settings.getRepeat()));
			syncState();
		});
		addWidget(repeatButton);
		
		final int rightSectionWidth = Math.max(100, (int) (width * 0.35));
		final int homeWidth = 38;
		final int sliderWidth = Math.max(40, Math.min(110, rightSectionWidth - homeWidth - iconSize - 12));
		final int totalRightWidth = sliderWidth + 4 + homeWidth + 4 + iconSize;
		int rightX = x + width - totalRightWidth - 4;
		int rightY = y + (height / 2) - 10;
		
		volumeSlider = new VolumeSlider(rightX, rightY, sliderWidth, 20, settings.getVolume());
		addWidget(volumeSlider);
		rightX += sliderWidth + 4;
		
		final Screen currentScreen = ScreenUtil.getCurrentScreen(Minecraft.getInstance());
		Button homeBtn = Button.builder(Component.literal("Home"), button -> {
			final Minecraft mc = Minecraft.getInstance();
			final Screen cur = ScreenUtil.getCurrentScreen(mc);
			if (!(cur instanceof MusicPlayerScreen)) {
				mc.setScreenAndShow(new MusicPlayerScreen(cur));
			}
		}).bounds(rightX, rightY, homeWidth, 20).build();
		homeBtn.active = !(currentScreen instanceof MusicPlayerScreen);
		addWidget(homeBtn);
		rightX += homeWidth + 4;
		
		TextureButton settingsBtn = new TextureButton(rightX, y + (height / 2) - (iconSize / 2), iconSize, iconSize,
				MusicPlayerResources.TEXTURE_SETTINGS, 128, 128, () -> {
			final Minecraft mc = Minecraft.getInstance();
			final Screen cur = ScreenUtil.getCurrentScreen(mc);
			if (!(cur instanceof MusicPlayerSettingsScreen)) {
				mc.setScreenAndShow(new MusicPlayerSettingsScreen(cur));
			}
		});
		settingsBtn.setTooltip(Tooltip.create(Component.literal("Settings")));
		addWidget(settingsBtn);
		
		syncState();
	}
	
	private void syncState() {
		shuffleActive = settings.isShuffle();
		currentRepeat = settings.getRepeat();
		currentPlayTexture = getPlayPauseTexture();
		
		if (shuffleButton != null) {
			shuffleButton.setTooltip(Tooltip.create(
					Component.literal(shuffleActive ? "Shuffle: ON" : "Shuffle: OFF")));
		}
		if (playPauseButton != null) {
			playPauseButton.setTexture(currentPlayTexture);
			final IAudioTrack current = trackManager.getCurrentTrack();
			final String label = current == null ? "Stopped" : (trackManager.isPaused() ? "Play" : "Pause");
			playPauseButton.setTooltip(Tooltip.create(Component.literal(label)));
		}
		if (repeatButton != null) {
			repeatButton.setTexture(currentRepeat.getResource());
			repeatButton.setTooltip(Tooltip.create(
					Component.literal("Repeat: " + currentRepeat.name())));
		}
	}
	
	private void addWidget(AbstractWidget widget) {
		children.add(widget);
		renderables.add(widget);
	}
	
	public void tick() {
		final IAudioTrack track = trackManager.getCurrentTrack();
		if (track == null || track.getInfo() == null) {
			cachedTitle = "";
			cachedAuthor = "";
		} else {
			final int maxInfoWidth = Math.max(40, (width / 2) - 56);
			cachedTitle = GuiTrackUtils.trimToWith(track.getInfo().getFixedTitle(), maxInfoWidth);
			cachedAuthor = GuiTrackUtils.trimToWith(track.getInfo().getFixedAuthor(), maxInfoWidth);
		}
		
		final Identifier newPlay = getPlayPauseTexture();
		final Repeat newRepeat = settings.getRepeat();
		final boolean newShuffle = settings.isShuffle();
		if (!newPlay.equals(currentPlayTexture) || newRepeat != currentRepeat || newShuffle != shuffleActive) {
			syncState();
		}
	}
	
	//? if <=1.21.11 {
	/*@Override
	public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
		guiGraphics.fill(x, y, x + width, y + height, 0xDD333333);
		
		final var font = Minecraft.getInstance().font;
		int infoX = x + 4;
		int infoY = y + (height / 2) - 10;
		
		if (!cachedTitle.isEmpty()) {
			guiGraphics.drawString(font, cachedTitle, infoX, infoY, 0xFFFFFF00, false);
		}
		if (!cachedAuthor.isEmpty()) {
			guiGraphics.drawString(font, cachedAuthor, infoX, infoY + 12, 0xFFFFD86D, false);
		}
		if (shuffleActive && shuffleButton != null) {
			guiGraphics.fill(shuffleButton.getX(), shuffleButton.getY() + shuffleButton.getHeight() + 1,
					shuffleButton.getX() + shuffleButton.getWidth(), shuffleButton.getY() + shuffleButton.getHeight() + 3, 0xFF55FF55);
		}
		if (currentRepeat != Repeat.NO && repeatButton != null) {
			guiGraphics.fill(repeatButton.getX(), repeatButton.getY() + repeatButton.getHeight() + 1,
					repeatButton.getX() + repeatButton.getWidth(), repeatButton.getY() + repeatButton.getHeight() + 3, 0xFF55FF55);
		}
		
		for (Renderable renderable : renderables) {
			renderable.render(guiGraphics, mouseX, mouseY, partialTick);
		}
	}
	*///?} else if <=26.3 {
	@Override
	public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
		guiGraphics.fill(x, y, x + width, y + height, 0xDD333333);
		
		final var font = Minecraft.getInstance().font;
		int infoX = x + 4;
		int infoY = y + (height / 2) - 10;
		
		if (!cachedTitle.isEmpty()) {
			guiGraphics.text(font, cachedTitle, infoX, infoY, 0xFFFFFF00, false);
		}
		if (!cachedAuthor.isEmpty()) {
			guiGraphics.text(font, cachedAuthor, infoX, infoY + 12, 0xFFFFD86D, false);
		}
		if (shuffleActive && shuffleButton != null) {
			guiGraphics.fill(shuffleButton.getX(), shuffleButton.getY() + shuffleButton.getHeight() + 1,
					shuffleButton.getX() + shuffleButton.getWidth(), shuffleButton.getY() + shuffleButton.getHeight() + 3, 0xFF55FF55);
		}
		if (currentRepeat != Repeat.NO && repeatButton != null) {
			guiGraphics.fill(repeatButton.getX(), repeatButton.getY() + repeatButton.getHeight() + 1,
					repeatButton.getX() + repeatButton.getWidth(), repeatButton.getY() + repeatButton.getHeight() + 3, 0xFF55FF55);
		}
		
		for (Renderable renderable : renderables) {
			renderable.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
		}
	}
	//?} else {
	/*@Override
	public void extractRenderState(GuiGraphicsExtractor guiGraphics) {
		guiGraphics.fill(x, y, x + width, y + height, 0xDD333333);
		
		final var font = Minecraft.getInstance().font;
		int infoX = x + 4;
		int infoY = y + (height / 2) - 10;
		
		if (!cachedTitle.isEmpty()) {
			guiGraphics.text(font, cachedTitle, infoX, infoY, 0xFFFFFF00, false);
		}
		if (!cachedAuthor.isEmpty()) {
			guiGraphics.text(font, cachedAuthor, infoX, infoY + 12, 0xFFFFD86D, false);
		}
		if (shuffleActive && shuffleButton != null) {
			guiGraphics.fill(shuffleButton.getX(), shuffleButton.getY() + shuffleButton.getHeight() + 1,
					shuffleButton.getX() + shuffleButton.getWidth(), shuffleButton.getY() + shuffleButton.getHeight() + 3, 0xFF55FF55);
		}
		if (currentRepeat != Repeat.NO && repeatButton != null) {
			guiGraphics.fill(repeatButton.getX(), repeatButton.getY() + repeatButton.getHeight() + 1,
					repeatButton.getX() + repeatButton.getWidth(), repeatButton.getY() + repeatButton.getHeight() + 3, 0xFF55FF55);
		}
		
		for (Renderable renderable : renderables) {
			renderable.extractRenderState(guiGraphics);
		}
	}
	*///?}
	
	@Override
	public List<? extends GuiEventListener> children() {
		return children;
	}
	
	@Override
	public boolean isMouseOver(double mouseX, double mouseY) {
		for (GuiEventListener child : children) {
			if (child.isMouseOver(mouseX, mouseY)) {
				return true;
			}
		}
		return false;
	}
	
	private Identifier getPlayPauseTexture() {
		if (trackManager.getCurrentTrack() == null) {
			return MusicPlayerResources.TEXTURE_STOP;
		}
		return trackManager.isPaused() ? MusicPlayerResources.TEXTURE_PLAY : MusicPlayerResources.TEXTURE_PAUSE;
	}
	
	public int getX() { return x; }
	public int getY() { return y; }
	public int getWidth() { return width; }
	public int getHeight() { return height; }
	
	public void setPosition(int x, int y, int width) {
		this.x = x;
		this.y = y;
		this.width = width;
		buildControls();
	}
	
	//? if <=26.3 {
	@Override
	public NarrationPriority narrationPriority() {
		return NarrationPriority.NONE;
	}
	//?} else {
	/*//? if >=26.4 {
	@Override
	public NarrationPriority narrationPriority(net.minecraft.client.gui.narration.NarrationTrigger trigger) {
		return NarrationPriority.NONE;
	}
	//?}
	*///?}
	
	@Override
	public void updateNarration(NarrationElementOutput output) {
	}
	
	@Override
	public ComponentPath nextFocusPath(FocusNavigationEvent event) {
		return null;
	}
	
	private static class VolumeSlider extends AbstractSliderButton {
		
		public VolumeSlider(int x, int y, int width, int height, int volume) {
			super(x, y, width, height, Component.literal("Volume: " + volume + "%"), Math.max(0.0, Math.min(1.0, volume / 100.0)));
		}
		
		@Override
		protected void updateMessage() {
			setMessage(Component.literal("Volume: " + Math.round(value * 100.0) + "%"));
		}
		
		@Override
		protected void applyValue() {
			final int vol = (int) Math.round(value * 100.0);
			MusicPlayerManager.getSettingsManager().getSettings().setVolume(vol);
			MusicPlayerManager.getPlayer().setVolume(vol);
		}
	}
}
