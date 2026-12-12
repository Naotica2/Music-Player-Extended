package info.u_team.music_player.gui;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.apache.commons.lang3.tuple.Pair;

import info.u_team.music_player.gui.controls.PlaybackControls;
import info.u_team.music_player.gui.search.MusicPlayerSearchScreen;
import info.u_team.music_player.gui.util.GuiTrackUtils;
import info.u_team.music_player.lavaplayer.api.audio.IAudioTrack;
import info.u_team.music_player.lavaplayer.api.audio.IPlayingTrack;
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
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Playlist detail view for Music Player Extended.
 * Shows all tracks within a single playlist with play, move, and remove controls.
 * Built entirely with native Minecraft GUI widgets.
 */
public class MusicPlayerPlaylistScreen extends Screen {
	
	private final Playlist playlist;
	private final Screen parentScreen;
	private PlaybackControls controlsBar;
	
	private int scrollOffset = 0;
	private static final int ENTRY_HEIGHT = 28;
	private static final int ENTRY_GAP = 2;
	private int listAreaY, listAreaHeight;
	
	private final List<AbstractWidget> trackWidgets = new ArrayList<>();
	
	public MusicPlayerPlaylistScreen(Playlist playlist, Screen parentScreen) {
		super(Component.literal(playlist.getName() != null ? playlist.getName() : "Playlist"));
		this.playlist = playlist;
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
		currentY += controlsBar.getHeight() + 4;
		
		Button addTracksBtn = Button.builder(Component.literal("Add Tracks"), button -> {
			minecraft.setScreenAndShow(new MusicPlayerSearchScreen(this, playlist));
		}).bounds(padding, currentY, 100, 20).build();
		addRenderableWidget(addTracksBtn);
		
		Button playAllBtn = Button.builder(Component.literal("Play All"), button -> {
			playPlaylist();
		}).bounds(padding + 108, currentY, 80, 20).build();
		addRenderableWidget(playAllBtn);
		
		currentY += 28;
		
		listAreaY = currentY;
		listAreaHeight = Math.max(40, this.height - currentY - padding - 24);
		
		int bottomY = this.height - padding - 20;
		Button backBtn = Button.builder(Component.literal("Back"), button -> onClose())
				.bounds(this.width / 2 - 50, bottomY, 100, 20).build();
		addRenderableWidget(backBtn);
		
		if (!playlist.isLoaded()) {
			playlist.load(() -> minecraft.execute(this::rebuildTrackList));
		} else {
			rebuildTrackList();
		}
	}
	
	private void clampScroll() {
		final int totalHeight = playlist.getLoadedTracks().size() * (ENTRY_HEIGHT + ENTRY_GAP);
		final int maxScroll = Math.max(0, totalHeight - listAreaHeight);
		scrollOffset = Math.max(0, Math.min(maxScroll, scrollOffset));
	}
	
	private void rebuildTrackList() {
		clearTrackWidgets();
		clampScroll();
		
		final int padding = 20;
		final int contentWidth = this.width - padding * 2;
		final Collection<LoadedTracks> loadedTracks = playlist.getLoadedTracks();
		int index = 0;
		
		for (LoadedTracks loaded : loadedTracks) {
			final int entryY = listAreaY + 2 + (index * (ENTRY_HEIGHT + ENTRY_GAP)) - scrollOffset;
			index++;
			
			if (entryY + ENTRY_HEIGHT < listAreaY || entryY > listAreaY + listAreaHeight) {
				continue;
			}
			
			if (!loaded.hasError()) {
				Button playBtn = Button.builder(Component.literal(">"), button -> {
					playTrack(loaded);
				}).bounds(padding + contentWidth - 92, entryY + 4, 24, 20).build();
				addTrackWidget(playBtn);
			}
			
			Button upBtn = Button.builder(Component.literal("^"), button -> {
				playlist.move(loaded.getUri(), 1);
				rebuildTrackList();
			}).bounds(padding + contentWidth - 66, entryY + 4, 20, 20).build();
			addTrackWidget(upBtn);
			
			Button downBtn = Button.builder(Component.literal("v"), button -> {
				playlist.move(loaded.getUri(), -1);
				rebuildTrackList();
			}).bounds(padding + contentWidth - 44, entryY + 4, 20, 20).build();
			addTrackWidget(downBtn);
			
			Button removeBtn = Button.builder(Component.literal("X"), button -> {
				playlist.remove(loaded.getUri());
				rebuildTrackList();
			}).bounds(padding + contentWidth - 22, entryY + 4, 20, 20).build();
			addTrackWidget(removeBtn);
		}
	}
	
	private void addTrackWidget(AbstractWidget widget) {
		trackWidgets.add(widget);
		addRenderableWidget(widget);
	}
	
	private void clearTrackWidgets() {
		for (var widget : trackWidgets) {
			removeWidget(widget);
		}
		trackWidgets.clear();
	}
	
	private boolean isEntryPlaying(LoadedTracks loaded) {
		final Playlists playlists = MusicPlayerManager.getPlaylistManager().getPlaylists();
		if (playlists.getPlaying() != playlist) {
			return false;
		}
		final IPlayingTrack current = MusicPlayerManager.getPlayer().getTrackManager().getCurrentTrack();
		if (current == null) {
			return false;
		}
		final IAudioTrack orig = current.getOriginalTrack();
		if (orig == null) {
			return false;
		}
		if (loaded.isTrack()) {
			return loaded.getTrack() == orig;
		}
		if (loaded.isTrackList()) {
			return loaded.getTrackList().getTracks().contains(orig);
		}
		return false;
	}
	
	//? if <=1.21.11 {
	/*@Override
	public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
		final int padding = 20;
		final int contentWidth = this.width - padding * 2;
		
		String headerText = "Playlist: " + (playlist.getName() != null ? playlist.getName() : "Unnamed");
		guiGraphics.drawString(this.font, GuiTrackUtils.trimToWith(headerText, contentWidth), padding, padding, 0xFFFFFF00, false);
		
		guiGraphics.fill(padding, listAreaY, padding + contentWidth, listAreaY + listAreaHeight, 0xAA202020);
		
		final Collection<LoadedTracks> loadedTracks = playlist.getLoadedTracks();
		
		if (!playlist.isLoaded()) {
			guiGraphics.drawString(this.font, "Loading tracks...", padding + 4, listAreaY + 4, 0xFFFFFF00, false);
		} else if (loadedTracks.isEmpty()) {
			guiGraphics.drawString(this.font, "No tracks in this playlist", padding + 4, listAreaY + 4, 0xFFFFFFFF, false);
		} else {
			final int maxTextWidth = Math.max(40, contentWidth - 104);
			int index = 0;
			for (LoadedTracks loaded : loadedTracks) {
				final int entryY = listAreaY + 2 + (index * (ENTRY_HEIGHT + ENTRY_GAP)) - scrollOffset;
				index++;
				
				if (entryY + ENTRY_HEIGHT < listAreaY || entryY > listAreaY + listAreaHeight) {
					continue;
				}
				
				final boolean playing = isEntryPlaying(loaded);
				guiGraphics.fill(padding + 2, entryY, padding + contentWidth - 2, entryY + ENTRY_HEIGHT, playing ? 0xCC335533 : 0xCC404040);
				
				if (loaded.hasError()) {
					String err = GuiTrackUtils.trimToWith("Error: " + loaded.getErrorMessage(), maxTextWidth);
					guiGraphics.drawString(this.font, err, padding + 6, entryY + 8, 0xFFFF5555, false);
				} else {
					String title = GuiTrackUtils.trimToWith(loaded.getTitle() != null ? loaded.getTitle() : "Unknown", maxTextWidth);
					guiGraphics.drawString(this.font, title, padding + 6, entryY + 8, playing ? 0xFF80FF80 : 0xFFFFFFFF, false);
				}
			}
		}
		
		super.render(guiGraphics, mouseX, mouseY, partialTick);
	}
	*///?} else if <=26.3 {
	@Override
	public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
		final int padding = 20;
		final int contentWidth = this.width - padding * 2;
		
		String headerText = "Playlist: " + (playlist.getName() != null ? playlist.getName() : "Unnamed");
		guiGraphics.text(this.font, GuiTrackUtils.trimToWith(headerText, contentWidth), padding, padding, 0xFFFFFF00, false);
		
		guiGraphics.fill(padding, listAreaY, padding + contentWidth, listAreaY + listAreaHeight, 0xAA202020);
		
		final Collection<LoadedTracks> loadedTracks = playlist.getLoadedTracks();
		
		if (!playlist.isLoaded()) {
			guiGraphics.text(this.font, "Loading tracks...", padding + 4, listAreaY + 4, 0xFFFFFF00, false);
		} else if (loadedTracks.isEmpty()) {
			guiGraphics.text(this.font, "No tracks in this playlist", padding + 4, listAreaY + 4, 0xFFFFFFFF, false);
		} else {
			final int maxTextWidth = Math.max(40, contentWidth - 104);
			int index = 0;
			for (LoadedTracks loaded : loadedTracks) {
				final int entryY = listAreaY + 2 + (index * (ENTRY_HEIGHT + ENTRY_GAP)) - scrollOffset;
				index++;
				
				if (entryY + ENTRY_HEIGHT < listAreaY || entryY > listAreaY + listAreaHeight) {
					continue;
				}
				
				final boolean playing = isEntryPlaying(loaded);
				guiGraphics.fill(padding + 2, entryY, padding + contentWidth - 2, entryY + ENTRY_HEIGHT, playing ? 0xCC335533 : 0xCC404040);
				
				if (loaded.hasError()) {
					String err = GuiTrackUtils.trimToWith("Error: " + loaded.getErrorMessage(), maxTextWidth);
					guiGraphics.text(this.font, err, padding + 6, entryY + 8, 0xFFFF5555, false);
				} else {
					String title = GuiTrackUtils.trimToWith(loaded.getTitle() != null ? loaded.getTitle() : "Unknown", maxTextWidth);
					guiGraphics.text(this.font, title, padding + 6, entryY + 8, playing ? 0xFF80FF80 : 0xFFFFFFFF, false);
				}
			}
		}
		
		super.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
	}
	//?} else {
	/*@Override
	public void extractRenderState(GuiGraphicsExtractor guiGraphics) {
		final int padding = 20;
		final int contentWidth = this.width - padding * 2;
		
		String headerText = "Playlist: " + (playlist.getName() != null ? playlist.getName() : "Unnamed");
		guiGraphics.text(this.font, GuiTrackUtils.trimToWith(headerText, contentWidth), padding, padding, 0xFFFFFF00, false);
		
		guiGraphics.fill(padding, listAreaY, padding + contentWidth, listAreaY + listAreaHeight, 0xAA202020);
		
		final Collection<LoadedTracks> loadedTracks = playlist.getLoadedTracks();
		
		if (!playlist.isLoaded()) {
			guiGraphics.text(this.font, "Loading tracks...", padding + 4, listAreaY + 4, 0xFFFFFF00, false);
		} else if (loadedTracks.isEmpty()) {
			guiGraphics.text(this.font, "No tracks in this playlist", padding + 4, listAreaY + 4, 0xFFFFFFFF, false);
		} else {
			final int maxTextWidth = Math.max(40, contentWidth - 104);
			int index = 0;
			for (LoadedTracks loaded : loadedTracks) {
				final int entryY = listAreaY + 2 + (index * (ENTRY_HEIGHT + ENTRY_GAP)) - scrollOffset;
				index++;
				
				if (entryY + ENTRY_HEIGHT < listAreaY || entryY > listAreaY + listAreaHeight) {
					continue;
				}
				
				final boolean playing = isEntryPlaying(loaded);
				guiGraphics.fill(padding + 2, entryY, padding + contentWidth - 2, entryY + ENTRY_HEIGHT, playing ? 0xCC335533 : 0xCC404040);
				
				if (loaded.hasError()) {
					String err = GuiTrackUtils.trimToWith("Error: " + loaded.getErrorMessage(), maxTextWidth);
					guiGraphics.text(this.font, err, padding + 6, entryY + 8, 0xFFFF5555, false);
				} else {
					String title = GuiTrackUtils.trimToWith(loaded.getTitle() != null ? loaded.getTitle() : "Unknown", maxTextWidth);
					guiGraphics.text(this.font, title, padding + 6, entryY + 8, playing ? 0xFF80FF80 : 0xFFFFFFFF, false);
				}
			}
		}
		
		super.extractRenderState(guiGraphics);
	}
	*///?}
	
	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
		scrollOffset = (int) (scrollOffset - verticalAmount * 10);
		rebuildTrackList();
		return true;
	}
	
	private void playPlaylist() {
		playlist.load(() -> minecraft.execute(() -> {
			final Playlists playlists = MusicPlayerManager.getPlaylistManager().getPlaylists();
			final ITrackManager trackManager = MusicPlayerManager.getPlayer().getTrackManager();
			final Pair<LoadedTracks, IAudioTrack> first = playlist.getFirstPlayableTrack();
			
			if (first.getLeft() != null && first.getRight() != null) {
				playlists.setPlaying(playlist);
				playlists.setPlayingLock();
				playlist.setPlayable(first.getLeft(), first.getRight());
				trackManager.setTrackQueue(playlist);
				trackManager.start();
			}
		}));
	}
	
	private void playTrack(LoadedTracks loaded) {
		final Playlists playlists = MusicPlayerManager.getPlaylistManager().getPlaylists();
		final ITrackManager trackManager = MusicPlayerManager.getPlayer().getTrackManager();
		
		final IAudioTrack track = loaded.getFirstTrack();
		if (track != null) {
			playlists.setPlaying(playlist);
			playlists.setPlayingLock();
			playlist.setPlayable(loaded, track);
			trackManager.setTrackQueue(playlist);
			trackManager.start();
		}
	}
	
	@Override
	public void onClose() {
		minecraft.setScreenAndShow(parentScreen);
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
