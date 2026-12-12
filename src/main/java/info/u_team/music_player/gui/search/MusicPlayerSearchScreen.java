package info.u_team.music_player.gui.search;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

import com.mojang.blaze3d.platform.InputConstants;

import info.u_team.music_player.gui.controls.PlaybackControls;
import info.u_team.music_player.gui.controls.TextureButton;
import info.u_team.music_player.gui.util.GuiTrackUtils;
import info.u_team.music_player.init.MusicPlayerResources;
import info.u_team.music_player.lavaplayer.api.audio.IAudioTrack;
import info.u_team.music_player.lavaplayer.api.audio.IAudioTrackList;
import info.u_team.music_player.musicplayer.MusicPlayerManager;
import info.u_team.music_player.musicplayer.playlist.Playlist;
//? if <=1.21.11 {
/*import net.minecraft.client.gui.GuiGraphics;
*///?} else {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?}
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * Search/Add tracks screen for Music Player Extended.
 * Allows adding tracks via URL, file, folder, and YouTube/SoundCloud search.
 * Built entirely with native Minecraft GUI widgets.
 */
public class MusicPlayerSearchScreen extends Screen {
	
	private static final Set<String> AUDIO_EXTENSIONS = Set.of(
			".mp3", ".flac", ".wav", ".ogg", ".oga", ".opus",
			".m4a", ".mp4", ".aac", ".webm", ".weba", ".mkv", ".m3u", ".pls"
	);
	
	private final Screen parentScreen;
	private final Playlist targetPlaylist;
	private PlaybackControls controlsBar;
	private EditBox urlInput;
	private EditBox searchInput;
	private TextureButton providerBtn;
	private Button addAllBtn;
	
	private boolean useSoundCloud = false;
	
	private int scrollOffset = 0;
	private static final int ENTRY_HEIGHT = 24;
	private static final int ENTRY_GAP = 2;
	private int listAreaY, listAreaHeight;
	
	private final List<SearchResultEntry> searchResults = new ArrayList<>();
	private final List<AbstractWidget> resultWidgets = new ArrayList<>();
	
	private String statusMessage = "";
	private int statusColor = 0xFFFFFFFF;
	
	public MusicPlayerSearchScreen(Screen parentScreen, Playlist targetPlaylist) {
		super(Component.literal("Add Tracks"));
		this.parentScreen = parentScreen;
		this.targetPlaylist = targetPlaylist;
	}
	
	@Override
	protected void init() {
		super.init();
		
		final int padding = 20;
		final int contentWidth = this.width - padding * 2;
		int currentY = padding;
		
		currentY += 18;
		
		controlsBar = new PlaybackControls(padding, currentY, contentWidth);
		addRenderableWidget(controlsBar);
		currentY += controlsBar.getHeight() + 6;
		
		int labelWidth = this.font.width("Enter URL to track:") + 6;
		final int urlInputWidth = Math.max(80, contentWidth - labelWidth - 28);
		urlInput = new EditBox(this.font, padding + labelWidth, currentY, urlInputWidth, 20, Component.literal("https://..."));
		urlInput.setMaxLength(10000);
		urlInput.setHint(Component.literal("https://... or file path"));
		addRenderableWidget(urlInput);
		
		Button addUrlBtn = Button.builder(Component.literal("+"), button -> submitUrlInput())
				.bounds(padding + labelWidth + urlInputWidth + 4, currentY, 24, 20).build();
		addRenderableWidget(addUrlBtn);
		
		currentY += 26;
		
		Button loadFileBtn = Button.builder(Component.literal("Load File"), button -> openFileDialog(false))
				.bounds(padding, currentY, 90, 20).build();
		addRenderableWidget(loadFileBtn);
		
		Button loadFolderBtn = Button.builder(Component.literal("Load Folder"), button -> openFileDialog(true))
				.bounds(padding + 96, currentY, 96, 20).build();
		addRenderableWidget(loadFolderBtn);
		
		addAllBtn = Button.builder(Component.literal("Add All"), button -> addAllResults())
				.bounds(padding + contentWidth - 70, currentY, 70, 20).build();
		addAllBtn.active = hasAddableResults();
		addRenderableWidget(addAllBtn);
		
		currentY += 26;
		
		int searchLabelWidth = this.font.width("Search:") + 6;
		providerBtn = new TextureButton(padding + searchLabelWidth, currentY + 2, 16, 16,
				getProviderTexture(), 128, 128, () -> {
			useSoundCloud = !useSoundCloud;
			providerBtn.setTexture(getProviderTexture());
			providerBtn.setTooltip(Tooltip.create(Component.literal(getProviderTooltip())));
		});
		providerBtn.setTooltip(Tooltip.create(Component.literal(getProviderTooltip())));
		addRenderableWidget(providerBtn);
		
		final int searchInputX = padding + searchLabelWidth + 22;
		final int searchInputWidth = Math.max(80, padding + contentWidth - searchInputX - 64);
		searchInput = new EditBox(this.font, searchInputX, currentY, searchInputWidth, 20, Component.literal("Search..."));
		searchInput.setMaxLength(1000);
		searchInput.setHint(Component.literal("Search YouTube or SoundCloud..."));
		addRenderableWidget(searchInput);
		
		Button searchBtn = Button.builder(Component.literal("Search"), button -> submitSearchInput())
				.bounds(searchInputX + searchInputWidth + 4, currentY, 60, 20).build();
		addRenderableWidget(searchBtn);
		
		currentY += 26;
		
		listAreaY = currentY;
		listAreaHeight = Math.max(40, this.height - currentY - padding - 24);
		
		int bottomY = this.height - padding - 20;
		Button backBtn = Button.builder(Component.literal("Back"), button -> onClose())
				.bounds(this.width / 2 - 50, bottomY, 100, 20).build();
		addRenderableWidget(backBtn);
		
		rebuildResultButtons();
	}
	
	private Identifier getProviderTexture() {
		return useSoundCloud ? MusicPlayerResources.TEXTURE_SOCIAL_SOUNDCLOUD : MusicPlayerResources.TEXTURE_SOCIAL_YOUTUBE;
	}
	
	private String getProviderTooltip() {
		return useSoundCloud ? "Search Provider: SoundCloud (click to switch)" : "Search Provider: YouTube (click to switch)";
	}
	
	private void submitUrlInput() {
		if (urlInput == null) {
			return;
		}
		final String url = urlInput.getValue().trim();
		if (!url.isEmpty()) {
			addTrackFromUrlOrPath(url);
			urlInput.setValue("");
		}
	}
	
	private void submitSearchInput() {
		if (searchInput == null) {
			return;
		}
		final String query = searchInput.getValue().trim();
		if (!query.isEmpty()) {
			final String fullQuery = (query.startsWith("ytsearch:") || query.startsWith("scsearch:")
					|| query.startsWith("http://") || query.startsWith("https://"))
					? query
					: (useSoundCloud ? "scsearch:" : "ytsearch:") + query;
			searchTracks(fullQuery);
		}
	}
	
	private void ensurePlaylistLoaded(Runnable onLoaded) {
		if (targetPlaylist == null) {
			return;
		}
		if (targetPlaylist.isLoaded()) {
			onLoaded.run();
		} else {
			targetPlaylist.load(() -> minecraft.execute(onLoaded));
		}
	}
	
	private void addTrackFromUrlOrPath(String input) {
		if (targetPlaylist == null) {
			return;
		}
		if (!input.startsWith("http://") && !input.startsWith("https://")) {
			try {
				final Path potentialDir = Path.of(input);
				if (Files.isDirectory(potentialDir)) {
					addFolderTracks(potentialDir);
					return;
				}
			} catch (final java.nio.file.InvalidPathException ignored) {
			}
		}
		
		statusMessage = "Loading...";
		statusColor = 0xFFFFFF00;
		
		ensurePlaylistLoaded(() -> MusicPlayerManager.getPlayer().getTrackSearch().getTracks(input, result -> {
			minecraft.execute(() -> {
				if (result.hasError()) {
					statusMessage = "Error: " + result.getErrorMessage();
					statusColor = 0xFFFF5555;
				} else if (!result.isList()) {
					targetPlaylist.add(result.getTrack());
					statusMessage = "Added: " + result.getTrack().getInfo().getFixedTitle();
					statusColor = 0xFF55FF55;
				} else {
					final IAudioTrackList list = result.getTrackList();
					if (!list.isSearch() && list.hasUri()) {
						targetPlaylist.add(list);
						statusMessage = "Added playlist: " + list.getName();
					} else {
						int added = 0;
						for (IAudioTrack t : list.getTracks()) {
							targetPlaylist.add(t);
							added++;
						}
						statusMessage = "Added " + added + " tracks";
					}
					statusColor = 0xFF55FF55;
				}
			});
		}));
	}
	
	private void addFolderTracks(Path folder) {
		final List<Path> audioFiles = new ArrayList<>();
		try (Stream<Path> stream = Files.list(folder)) {
			stream.filter(Files::isRegularFile).forEach(path -> {
				final String lower = path.getFileName().toString().toLowerCase(Locale.ROOT);
				final int dot = lower.lastIndexOf('.');
				if (dot >= 0 && AUDIO_EXTENSIONS.contains(lower.substring(dot))) {
					audioFiles.add(path);
				}
			});
		} catch (final IOException ex) {
			statusMessage = "Error reading folder: " + ex.getMessage();
			statusColor = 0xFFFF5555;
			return;
		}
		
		if (audioFiles.isEmpty()) {
			statusMessage = "No supported audio files found in folder";
			statusColor = 0xFFFF5555;
			return;
		}
		
		statusMessage = "Loading " + audioFiles.size() + " files from folder...";
		statusColor = 0xFFFFFF00;
		
		ensurePlaylistLoaded(() -> {
			final AtomicInteger pending = new AtomicInteger(audioFiles.size());
			final AtomicInteger addedCount = new AtomicInteger(0);
			final var search = MusicPlayerManager.getPlayer().getTrackSearch();
			
			for (final Path file : audioFiles) {
				search.getTracks(file.toAbsolutePath().toString(), result -> {
					minecraft.execute(() -> {
						if (!result.hasError()) {
							if (!result.isList()) {
								targetPlaylist.add(result.getTrack());
								addedCount.incrementAndGet();
							} else {
								for (IAudioTrack t : result.getTrackList().getTracks()) {
									targetPlaylist.add(t);
									addedCount.incrementAndGet();
								}
							}
						}
						if (pending.decrementAndGet() == 0) {
							statusMessage = "Added " + addedCount.get() + " track(s) from folder";
							statusColor = addedCount.get() > 0 ? 0xFF55FF55 : 0xFFFF5555;
						}
					});
				});
			}
		});
	}
	
	private void searchTracks(String query) {
		searchResults.clear();
		clearResultWidgets();
		scrollOffset = 0;
		statusMessage = "Searching...";
		statusColor = 0xFFFFFF00;
		if (addAllBtn != null) {
			addAllBtn.active = false;
		}
		
		MusicPlayerManager.getPlayer().getTrackSearch().getTracks(query, result -> {
			minecraft.execute(() -> {
				searchResults.clear();
				statusMessage = "";
				
				if (result.hasError()) {
					statusMessage = "Error: " + result.getErrorMessage();
					statusColor = 0xFFFF5555;
					rebuildResultButtons();
					return;
				}
				
				if (result.isList()) {
					for (IAudioTrack track : result.getTrackList().getTracks()) {
						searchResults.add(new SearchResultEntry(track));
					}
				} else {
					searchResults.add(new SearchResultEntry(result.getTrack()));
				}
				
				rebuildResultButtons();
			});
		});
	}
	
	private void addAllResults() {
		if (!hasAddableResults()) {
			return;
		}
		ensurePlaylistLoaded(() -> {
			int count = 0;
			for (SearchResultEntry entry : searchResults) {
				if (!entry.added) {
					targetPlaylist.add(entry.track);
					entry.added = true;
					count++;
				}
			}
			statusMessage = "Added " + count + " tracks";
			statusColor = 0xFF55FF55;
			rebuildResultButtons();
		});
	}
	
	private boolean hasAddableResults() {
		for (SearchResultEntry entry : searchResults) {
			if (!entry.added) {
				return true;
			}
		}
		return false;
	}
	
	private void clampScroll() {
		int totalHeight = searchResults.size() * (ENTRY_HEIGHT + ENTRY_GAP);
		int maxScroll = Math.max(0, totalHeight - listAreaHeight);
		scrollOffset = Math.max(0, Math.min(maxScroll, scrollOffset));
	}
	
	private void rebuildResultButtons() {
		clearResultWidgets();
		clampScroll();
		
		if (addAllBtn != null) {
			addAllBtn.active = hasAddableResults();
		}
		
		final int padding = 20;
		final int contentWidth = this.width - padding * 2;
		
		for (int i = 0; i < searchResults.size(); i++) {
			final SearchResultEntry entry = searchResults.get(i);
			final int entryY = listAreaY + 2 + (i * (ENTRY_HEIGHT + ENTRY_GAP)) - scrollOffset;
			
			if (entryY + ENTRY_HEIGHT < listAreaY || entryY > listAreaY + listAreaHeight) {
				continue;
			}
			
			Button addBtn = Button.builder(
					Component.literal(entry.added ? "Added" : "+"),
					button -> {
						if (!entry.added) {
							ensurePlaylistLoaded(() -> {
								targetPlaylist.add(entry.track);
								entry.added = true;
								button.active = false;
								button.setMessage(Component.literal("Added"));
								if (addAllBtn != null) {
									addAllBtn.active = hasAddableResults();
								}
							});
						}
					}
			).bounds(padding + contentWidth - 40, entryY + 2, 36, 20).build();
			
			if (entry.added) {
				addBtn.active = false;
			}
			
			addResultWidget(addBtn);
		}
	}
	
	private void addResultWidget(AbstractWidget widget) {
		resultWidgets.add(widget);
		addRenderableWidget(widget);
	}
	
	private void clearResultWidgets() {
		for (var widget : resultWidgets) {
			removeWidget(widget);
		}
		resultWidgets.clear();
	}
	
	//? if <=1.21.11 {
	/*@Override
	public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
		final int padding = 20;
		final int contentWidth = this.width - padding * 2;
		
		guiGraphics.drawString(this.font, "Add New Tracks", padding, padding, 0xFFFFFF00, false);
		
		int urlLabelY = padding + 18 + controlsBar.getHeight() + 6;
		guiGraphics.drawString(this.font, "Enter URL to track:", padding, urlLabelY + 5, 0xFFFFFFFF, false);
		
		int searchLabelY = urlLabelY + 26 + 26;
		guiGraphics.drawString(this.font, "Search:", padding, searchLabelY + 5, 0xFFFFFFFF, false);
		
		guiGraphics.fill(padding, listAreaY, padding + contentWidth, listAreaY + listAreaHeight, 0xAA202020);
		
		if (!statusMessage.isEmpty()) {
			guiGraphics.drawString(this.font, GuiTrackUtils.trimToWith(statusMessage, contentWidth - 8), padding + 4, listAreaY + 4, statusColor, false);
		}
		
		final int maxTitleWidth = Math.max(40, contentWidth - 56);
		for (int i = 0; i < searchResults.size(); i++) {
			final SearchResultEntry entry = searchResults.get(i);
			final int entryY = listAreaY + 2 + (i * (ENTRY_HEIGHT + ENTRY_GAP)) - scrollOffset;
			
			if (entryY + ENTRY_HEIGHT < listAreaY || entryY > listAreaY + listAreaHeight) {
				continue;
			}
			
			guiGraphics.fill(padding + 2, entryY, padding + contentWidth - 2, entryY + ENTRY_HEIGHT, 0xCC404040);
			
			String title = GuiTrackUtils.trimToWith(entry.track.getInfo().getFixedTitle(), maxTitleWidth);
			guiGraphics.drawString(this.font, title, padding + 6, entryY + 3, 0xFFFFFFFF, false);
			
			String duration = GuiTrackUtils.getFormattedDuration(entry.track);
			guiGraphics.drawString(this.font, duration, padding + 6, entryY + 14, 0xFFFFFF00, false);
		}
		
		super.render(guiGraphics, mouseX, mouseY, partialTick);
	}
	*///?} else if <=26.3 {
	@Override
	public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
		final int padding = 20;
		final int contentWidth = this.width - padding * 2;
		
		guiGraphics.text(this.font, "Add New Tracks", padding, padding, 0xFFFFFF00, false);
		
		int urlLabelY = padding + 18 + controlsBar.getHeight() + 6;
		guiGraphics.text(this.font, "Enter URL to track:", padding, urlLabelY + 5, 0xFFFFFFFF, false);
		
		int searchLabelY = urlLabelY + 26 + 26;
		guiGraphics.text(this.font, "Search:", padding, searchLabelY + 5, 0xFFFFFFFF, false);
		
		guiGraphics.fill(padding, listAreaY, padding + contentWidth, listAreaY + listAreaHeight, 0xAA202020);
		
		if (!statusMessage.isEmpty()) {
			guiGraphics.text(this.font, GuiTrackUtils.trimToWith(statusMessage, contentWidth - 8), padding + 4, listAreaY + 4, statusColor, false);
		}
		
		final int maxTitleWidth = Math.max(40, contentWidth - 56);
		for (int i = 0; i < searchResults.size(); i++) {
			final SearchResultEntry entry = searchResults.get(i);
			final int entryY = listAreaY + 2 + (i * (ENTRY_HEIGHT + ENTRY_GAP)) - scrollOffset;
			
			if (entryY + ENTRY_HEIGHT < listAreaY || entryY > listAreaY + listAreaHeight) {
				continue;
			}
			
			guiGraphics.fill(padding + 2, entryY, padding + contentWidth - 2, entryY + ENTRY_HEIGHT, 0xCC404040);
			
			String title = GuiTrackUtils.trimToWith(entry.track.getInfo().getFixedTitle(), maxTitleWidth);
			guiGraphics.text(this.font, title, padding + 6, entryY + 3, 0xFFFFFFFF, false);
			
			String duration = GuiTrackUtils.getFormattedDuration(entry.track);
			guiGraphics.text(this.font, duration, padding + 6, entryY + 14, 0xFFFFFF00, false);
		}
		
		super.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
	}
	//?} else {
	/*@Override
	public void extractRenderState(GuiGraphicsExtractor guiGraphics) {
		final int padding = 20;
		final int contentWidth = this.width - padding * 2;
		
		guiGraphics.text(this.font, "Add New Tracks", padding, padding, 0xFFFFFF00, false);
		
		int urlLabelY = padding + 18 + controlsBar.getHeight() + 6;
		guiGraphics.text(this.font, "Enter URL to track:", padding, urlLabelY + 5, 0xFFFFFFFF, false);
		
		int searchLabelY = urlLabelY + 26 + 26;
		guiGraphics.text(this.font, "Search:", padding, searchLabelY + 5, 0xFFFFFFFF, false);
		
		guiGraphics.fill(padding, listAreaY, padding + contentWidth, listAreaY + listAreaHeight, 0xAA202020);
		
		if (!statusMessage.isEmpty()) {
			guiGraphics.text(this.font, GuiTrackUtils.trimToWith(statusMessage, contentWidth - 8), padding + 4, listAreaY + 4, statusColor, false);
		}
		
		final int maxTitleWidth = Math.max(40, contentWidth - 56);
		for (int i = 0; i < searchResults.size(); i++) {
			final SearchResultEntry entry = searchResults.get(i);
			final int entryY = listAreaY + 2 + (i * (ENTRY_HEIGHT + ENTRY_GAP)) - scrollOffset;
			
			if (entryY + ENTRY_HEIGHT < listAreaY || entryY > listAreaY + listAreaHeight) {
				continue;
			}
			
			guiGraphics.fill(padding + 2, entryY, padding + contentWidth - 2, entryY + ENTRY_HEIGHT, 0xCC404040);
			
			String title = GuiTrackUtils.trimToWith(entry.track.getInfo().getFixedTitle(), maxTitleWidth);
			guiGraphics.text(this.font, title, padding + 6, entryY + 3, 0xFFFFFFFF, false);
			
			String duration = GuiTrackUtils.getFormattedDuration(entry.track);
			guiGraphics.text(this.font, duration, padding + 6, entryY + 14, 0xFFFFFF00, false);
		}
		
		super.extractRenderState(guiGraphics);
	}
	*///?}
	
	@Override
	public boolean keyPressed(KeyEvent keyEvent) {
		final int key = keyEvent.key();
		if (key == InputConstants.KEY_RETURN || key == InputConstants.KEY_NUMPADENTER) {
			if (urlInput != null && urlInput.isFocused()) {
				submitUrlInput();
				return true;
			}
			if (searchInput != null && searchInput.isFocused()) {
				submitSearchInput();
				return true;
			}
		}
		return super.keyPressed(keyEvent);
	}
	
	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
		scrollOffset = (int) (scrollOffset - verticalAmount * 10);
		rebuildResultButtons();
		return true;
	}
	
	private void openFileDialog(boolean folder) {
		new Thread(() -> {
			try {
				final javax.swing.JFileChooser chooser = new javax.swing.JFileChooser();
				chooser.setFileSelectionMode(folder
						? javax.swing.JFileChooser.DIRECTORIES_ONLY
						: javax.swing.JFileChooser.FILES_ONLY);
				chooser.setDialogTitle(folder ? "Select Folder" : "Select Music File");
				
				if (chooser.showOpenDialog(null) == javax.swing.JFileChooser.APPROVE_OPTION) {
					final File file = chooser.getSelectedFile();
					minecraft.execute(() -> {
						if (folder) {
							addFolderTracks(file.toPath());
						} else {
							addTrackFromUrlOrPath(file.getAbsolutePath());
						}
					});
				}
			} catch (final Throwable ex) {
				minecraft.execute(() -> {
					statusMessage = "File dialog unavailable; paste path in URL box";
					statusColor = 0xFFFF5555;
				});
			}
		}, "MusicPlayer-FileChooser").start();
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
	
	private static class SearchResultEntry {
		final IAudioTrack track;
		boolean added = false;
		
		SearchResultEntry(IAudioTrack track) {
			this.track = track;
		}
	}
}
