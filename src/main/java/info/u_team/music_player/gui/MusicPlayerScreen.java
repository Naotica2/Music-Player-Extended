package info.u_team.music_player.gui;

import org.apache.commons.lang3.tuple.Pair;

import com.mojang.blaze3d.platform.InputConstants;

import info.u_team.music_player.gui.controls.PlaybackControls;
import info.u_team.music_player.gui.util.GuiTrackUtils;
import info.u_team.music_player.lavaplayer.api.audio.IAudioTrack;
import info.u_team.music_player.lavaplayer.api.queue.ITrackManager;
import info.u_team.music_player.musicplayer.MusicPlayerManager;
import info.u_team.music_player.musicplayer.playlist.LoadedTracks;
import info.u_team.music_player.musicplayer.playlist.Playlist;
import info.u_team.music_player.musicplayer.playlist.Playlists;
//? if <=1.21.11 {
/*import net.minecraft.client.gui.GuiGraphics;
*///?} else {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?}
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

/**
 * Main Music Player Extended screen - shows the list of playlists
 * with controls to add, remove, play, and manage them.
 * Built entirely with native Minecraft GUI widgets.
 */
public class MusicPlayerScreen extends Screen {
	
	private PlaybackControls controlsBar;
	private EditBox nameInput;
	
	private int scrollOffset = 0;
	private static final int ENTRY_HEIGHT = 28;
	private static final int ENTRY_GAP = 2;
	private int listAreaY, listAreaHeight;
	
	private final Screen parentScreen;
	private final java.util.List<AbstractWidget> playlistWidgets = new java.util.ArrayList<>();
	
	public MusicPlayerScreen() {
		this(null);
	}
	
	public MusicPlayerScreen(Screen parentScreen) {
		super(Component.translatable("gui.musicplayer.title"));
		this.parentScreen = parentScreen;
	}
	
	@Override
	protected void init() {
		super.init();
		
		final int padding = 20;
		final int contentWidth = this.width - padding * 2;
		int currentY = padding;
		
		currentY += 16;
		
		controlsBar = new PlaybackControls(padding, currentY, contentWidth);
		addRenderableWidget(controlsBar);
		currentY += controlsBar.getHeight() + 8;
		
		final int inputWidth = Math.max(80, contentWidth - 28);
		nameInput = new EditBox(this.font, padding, currentY, inputWidth, 20, Component.literal("Add playlist..."));
		nameInput.setMaxLength(200);
		nameInput.setHint(Component.literal("Add playlist..."));
		addRenderableWidget(nameInput);
		
		Button addButton = Button.builder(Component.literal("+"), button -> createPlaylist())
				.bounds(padding + inputWidth + 4, currentY, 24, 20).build();
		addRenderableWidget(addButton);
		
		currentY += 28;
		
		listAreaY = currentY;
		listAreaHeight = Math.max(40, this.height - currentY - padding - 24);
		
		rebuildPlaylistButtons();
		
		int bottomY = this.height - padding - 20;
		Button closeBtn = Button.builder(Component.literal("X"), button -> this.onClose())
				.bounds(this.width / 2 - 10, bottomY, 20, 20).build();
		addRenderableWidget(closeBtn);
	}
	
	private void createPlaylist() {
		if (nameInput == null) {
			return;
		}
		final String name = nameInput.getValue().trim();
		if (!name.isEmpty()) {
			MusicPlayerManager.getPlaylistManager().getPlaylists().add(new Playlist(name));
			nameInput.setValue("");
			rebuildPlaylistButtons();
		}
	}
	
	private void clampScroll() {
		final Playlists playlists = MusicPlayerManager.getPlaylistManager().getPlaylists();
		final int totalHeight = playlists.size() * (ENTRY_HEIGHT + ENTRY_GAP);
		final int maxScroll = Math.max(0, totalHeight - listAreaHeight);
		scrollOffset = Math.max(0, Math.min(maxScroll, scrollOffset));
	}
	
	private void rebuildPlaylistButtons() {
		clearPlaylistWidgets();
		clampScroll();
		
		final int padding = 20;
		final int contentWidth = this.width - padding * 2;
		final Playlists playlists = MusicPlayerManager.getPlaylistManager().getPlaylists();
		final ITrackManager trackManager = MusicPlayerManager.getPlayer().getTrackManager();
		
		for (int i = 0; i < playlists.size(); i++) {
			final Playlist playlist = playlists.get(i);
			final int entryY = listAreaY + 2 + (i * (ENTRY_HEIGHT + ENTRY_GAP)) - scrollOffset;
			
			if (entryY + ENTRY_HEIGHT < listAreaY || entryY > listAreaY + listAreaHeight) {
				continue;
			}
			
			Button playBtn = Button.builder(Component.literal(">"), button -> {
				playlist.load(() -> minecraft.execute(() -> {
					final Pair<LoadedTracks, IAudioTrack> first = playlist.getFirstPlayableTrack();
					if (first.getLeft() != null && first.getRight() != null) {
						playlists.setPlaying(playlist);
						playlists.setPlayingLock();
						playlist.setPlayable(first.getLeft(), first.getRight());
						trackManager.setTrackQueue(playlist);
						trackManager.start();
					}
				}));
			}).bounds(padding + contentWidth - 80, entryY + 4, 24, 20).build();
			addPlaylistWidget(playBtn);
			
			Button openBtn = Button.builder(Component.literal("..."), button -> {
				minecraft.setScreenAndShow(new MusicPlayerPlaylistScreen(playlist, this));
			}).bounds(padding + contentWidth - 52, entryY + 4, 28, 20).build();
			addPlaylistWidget(openBtn);
			
			Button removeBtn = Button.builder(Component.literal("X"), button -> {
				playlists.remove(playlist);
				rebuildPlaylistButtons();
			}).bounds(padding + contentWidth - 22, entryY + 4, 20, 20).build();
			addPlaylistWidget(removeBtn);
		}
	}
	
	private void addPlaylistWidget(AbstractWidget widget) {
		playlistWidgets.add(widget);
		addRenderableWidget(widget);
	}
	
	private void clearPlaylistWidgets() {
		for (var widget : playlistWidgets) {
			removeWidget(widget);
		}
		playlistWidgets.clear();
	}
	
	//? if <=1.21.11 {
	/*@Override
	public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
		final int padding = 20;
		final int contentWidth = this.width - padding * 2;
		
		guiGraphics.drawString(this.font, "Music Player Extended", padding, padding, 0xFFFFFF00, false);
		guiGraphics.fill(padding, padding + 12, padding + contentWidth, padding + 14, 0xFFFFFFFF);
		
		int sepY = padding + 16 + controlsBar.getHeight() + 2;
		guiGraphics.fill(padding, sepY, padding + contentWidth, sepY + 2, 0xFFFFFFFF);
		guiGraphics.fill(padding, listAreaY, padding + contentWidth, listAreaY + listAreaHeight, 0xAA202020);
		
		final Playlists playlists = MusicPlayerManager.getPlaylistManager().getPlaylists();
		final Playlist playing = playlists.getPlaying();
		for (int i = 0; i < playlists.size(); i++) {
			final Playlist playlist = playlists.get(i);
			final int entryY = listAreaY + 2 + (i * (ENTRY_HEIGHT + ENTRY_GAP)) - scrollOffset;
			
			if (entryY + ENTRY_HEIGHT < listAreaY || entryY > listAreaY + listAreaHeight) {
				continue;
			}
			
			final boolean isPlaying = playlist == playing;
			guiGraphics.fill(padding + 2, entryY, padding + contentWidth - 2, entryY + ENTRY_HEIGHT, isPlaying ? 0xCC335533 : 0xCC404040);
			
			String rawName = playlist.getName() != null && !playlist.getName().isEmpty() ? playlist.getName() : "No name";
			String name = GuiTrackUtils.trimToWith(rawName, Math.max(40, contentWidth - 96));
			guiGraphics.drawString(this.font, name, padding + 6, entryY + 4, isPlaying ? 0xFF80FF80 : 0xFFFFFFFF, false);
			
			String count = "(" + playlist.getEntrySize() + " " +
					(playlist.getEntrySize() == 1 ? "Entry" : "Entries") + ")";
			guiGraphics.drawString(this.font, count, padding + 6, entryY + 16, 0xFFAAAAAA, false);
		}
		
		super.render(guiGraphics, mouseX, mouseY, partialTick);
	}
	*///?} else if <=26.3 {
	@Override
	public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
		final int padding = 20;
		final int contentWidth = this.width - padding * 2;
		
		guiGraphics.text(this.font, "Music Player Extended", padding, padding, 0xFFFFFF00, false);
		guiGraphics.fill(padding, padding + 12, padding + contentWidth, padding + 14, 0xFFFFFFFF);
		
		int sepY = padding + 16 + controlsBar.getHeight() + 2;
		guiGraphics.fill(padding, sepY, padding + contentWidth, sepY + 2, 0xFFFFFFFF);
		guiGraphics.fill(padding, listAreaY, padding + contentWidth, listAreaY + listAreaHeight, 0xAA202020);
		
		final Playlists playlists = MusicPlayerManager.getPlaylistManager().getPlaylists();
		final Playlist playing = playlists.getPlaying();
		for (int i = 0; i < playlists.size(); i++) {
			final Playlist playlist = playlists.get(i);
			final int entryY = listAreaY + 2 + (i * (ENTRY_HEIGHT + ENTRY_GAP)) - scrollOffset;
			
			if (entryY + ENTRY_HEIGHT < listAreaY || entryY > listAreaY + listAreaHeight) {
				continue;
			}
			
			final boolean isPlaying = playlist == playing;
			guiGraphics.fill(padding + 2, entryY, padding + contentWidth - 2, entryY + ENTRY_HEIGHT, isPlaying ? 0xCC335533 : 0xCC404040);
			
			String rawName = playlist.getName() != null && !playlist.getName().isEmpty() ? playlist.getName() : "No name";
			String name = GuiTrackUtils.trimToWith(rawName, Math.max(40, contentWidth - 96));
			guiGraphics.text(this.font, name, padding + 6, entryY + 4, isPlaying ? 0xFF80FF80 : 0xFFFFFFFF, false);
			
			String count = "(" + playlist.getEntrySize() + " " +
					(playlist.getEntrySize() == 1 ? "Entry" : "Entries") + ")";
			guiGraphics.text(this.font, count, padding + 6, entryY + 16, 0xFFAAAAAA, false);
		}
		
		super.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
	}
	//?} else {
	/*@Override
	public void extractRenderState(GuiGraphicsExtractor guiGraphics) {
		final int padding = 20;
		final int contentWidth = this.width - padding * 2;
		
		guiGraphics.text(this.font, "Music Player Extended", padding, padding, 0xFFFFFF00, false);
		guiGraphics.fill(padding, padding + 12, padding + contentWidth, padding + 14, 0xFFFFFFFF);
		
		int sepY = padding + 16 + controlsBar.getHeight() + 2;
		guiGraphics.fill(padding, sepY, padding + contentWidth, sepY + 2, 0xFFFFFFFF);
		guiGraphics.fill(padding, listAreaY, padding + contentWidth, listAreaY + listAreaHeight, 0xAA202020);
		
		final Playlists playlists = MusicPlayerManager.getPlaylistManager().getPlaylists();
		final Playlist playing = playlists.getPlaying();
		for (int i = 0; i < playlists.size(); i++) {
			final Playlist playlist = playlists.get(i);
			final int entryY = listAreaY + 2 + (i * (ENTRY_HEIGHT + ENTRY_GAP)) - scrollOffset;
			
			if (entryY + ENTRY_HEIGHT < listAreaY || entryY > listAreaY + listAreaHeight) {
				continue;
			}
			
			final boolean isPlaying = playlist == playing;
			guiGraphics.fill(padding + 2, entryY, padding + contentWidth - 2, entryY + ENTRY_HEIGHT, isPlaying ? 0xCC335533 : 0xCC404040);
			
			String rawName = playlist.getName() != null && !playlist.getName().isEmpty() ? playlist.getName() : "No name";
			String name = GuiTrackUtils.trimToWith(rawName, Math.max(40, contentWidth - 96));
			guiGraphics.text(this.font, name, padding + 6, entryY + 4, isPlaying ? 0xFF80FF80 : 0xFFFFFFFF, false);
			
			String count = "(" + playlist.getEntrySize() + " " +
					(playlist.getEntrySize() == 1 ? "Entry" : "Entries") + ")";
			guiGraphics.text(this.font, count, padding + 6, entryY + 16, 0xFFAAAAAA, false);
		}
		
		super.extractRenderState(guiGraphics);
	}
	*///?}
	
	@Override
	public boolean keyPressed(KeyEvent keyEvent) {
		if (nameInput != null && nameInput.isFocused()
				&& (keyEvent.key() == InputConstants.KEY_RETURN || keyEvent.key() == InputConstants.KEY_NUMPADENTER)) {
			createPlaylist();
			return true;
		}
		return super.keyPressed(keyEvent);
	}
	
	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
		scrollOffset = (int) (scrollOffset - verticalAmount * 10);
		rebuildPlaylistButtons();
		return true;
	}
	
	@Override
	public void onClose() {
		this.minecraft.setScreenAndShow(parentScreen);
	}
	
	@Override
	public void tick() {
		super.tick();
		if (controlsBar != null) {
			controlsBar.tick();
		}
	}
	
	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
