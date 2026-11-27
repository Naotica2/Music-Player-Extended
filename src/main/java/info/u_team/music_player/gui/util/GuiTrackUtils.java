package info.u_team.music_player.gui.util;

import static info.u_team.music_player.init.MusicPlayerLocalization.GUI_TRACK_DURATION_UNDEFINED;
import static info.u_team.music_player.init.MusicPlayerLocalization.getTranslation;

import java.net.URI;
import java.util.function.Function;

import info.u_team.music_player.lavaplayer.api.audio.IAudioTrack;
import info.u_team.music_player.lavaplayer.api.audio.IAudioTrackInfo;
import info.u_team.music_player.musicplayer.MusicPlayerManager;
import info.u_team.music_player.util.TimeUtil;
import net.minecraft.client.Minecraft;
//? if <=1.21.11 {
/*import net.minecraft.client.gui.GuiGraphics;
*///?} else {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?}
import net.minecraft.network.chat.Component;


public final class GuiTrackUtils {
	
	private static final Minecraft MINECRAFT = Minecraft.getInstance();
	
	public static String trimToWith(String string, int width) {
		if (string == null || width <= 0) {
			return "";
		}
		String newString = MINECRAFT.font.plainSubstrByWidth(string, width);
		if (!newString.equals(string)) {
			newString += "...";
		}
		return newString;
	}
	
	//? if <=1.21.11 {
	/*public static void addTrackInfo(GuiGraphics guiGraphics, IAudioTrack track, int x, int y, int entryWidth, int leftMargin, int titleColor) {
		final int textSize = entryWidth - 150 - leftMargin;
		
		final IAudioTrackInfo info = track.getInfo();
		
		final String title = trimToWith(info.getFixedTitle(), textSize);
		final String author = trimToWith(info.getFixedAuthor(), textSize);
		final String duration = getFormattedDuration(track);
		
		guiGraphics.drawString(MINECRAFT.font, title, x + leftMargin, y + 5, titleColor, false);
		guiGraphics.drawString(MINECRAFT.font, author, x + leftMargin + 4, y + 25, 0xFFFFD86D, false);
		guiGraphics.drawString(MINECRAFT.font, duration, x + entryWidth - 140, y + 15, 0xFFFFFF00, false);
	}
	*///?} else {
	public static void addTrackInfo(GuiGraphicsExtractor guiGraphics, IAudioTrack track, int x, int y, int entryWidth, int leftMargin, int titleColor) {
		final int textSize = entryWidth - 150 - leftMargin;
		
		final IAudioTrackInfo info = track.getInfo();
		
		final String title = trimToWith(info.getFixedTitle(), textSize);
		final String author = trimToWith(info.getFixedAuthor(), textSize);
		final String duration = getFormattedDuration(track);
		
		guiGraphics.text(MINECRAFT.font, title, x + leftMargin, y + 5, titleColor, false);
		guiGraphics.text(MINECRAFT.font, author, x + leftMargin + 4, y + 25, 0xFFFFD86D, false);
		guiGraphics.text(MINECRAFT.font, duration, x + entryWidth - 140, y + 15, 0xFFFFFF00, false);
	}
	//?}
	
	public static boolean openURI(String uri) {
		//? if <=26.2 {
		try {
			new URI(uri);
			net.minecraft.util.Util.getPlatform().openUri(uri);
		} catch (final Exception ex) {
			net.minecraft.util.Util.getPlatform().openFile(new java.io.File(uri));
		}
		//?} else {
		/*try {
			com.mojang.blaze3d.Blaze3D.openUri(new URI(uri));
		} catch (final Exception ex) {
			com.mojang.blaze3d.Blaze3D.openPath(new java.io.File(uri).toPath());
		}
		*///?}
		return true;
	}
	
	public static String getFormattedDuration(IAudioTrack track) {
		final long seconds;
		if (track == null) {
			seconds = 0;
		} else {
			final IAudioTrackInfo info = track.getInfo();
			if (info.isStream()) {
				return getTranslation(GUI_TRACK_DURATION_UNDEFINED);
			}
			seconds = track.getDuration() / 1000;
		}
		return TimeUtil.timeConversion(seconds);
	}
	
	public static String getFormattedPosition(IAudioTrack track) {
		return TimeUtil.timeConversion(track == null ? 0 : track.getPosition() / 1000);
	}
	
	public static <T> T getValueOfPlayingTrack(Function<IAudioTrack, T> function) {
		return getValueOfNullableTrack(MusicPlayerManager.getPlayer().getTrackManager().getCurrentTrack(), function);
	}
	
	public static <T> T getValueOfNullableTrack(IAudioTrack track, Function<IAudioTrack, T> function) {
		if (track != null) {
			return function.apply(track);
		}
		return null;
	}
	
}
