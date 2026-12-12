package info.u_team.music_player.render;

import info.u_team.music_player.gui.util.GuiTrackUtils;
import info.u_team.music_player.init.MusicPlayerColors;
import info.u_team.music_player.lavaplayer.api.audio.IAudioTrack;
import info.u_team.music_player.lavaplayer.api.queue.ITrackManager;
import info.u_team.music_player.musicplayer.MusicPlayerManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
//? if <=1.21.11 {
/*import net.minecraft.client.gui.GuiGraphics;
*///?} else {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?}
import net.minecraft.client.gui.components.Renderable;

public class RenderOverlayMusicDisplay implements Renderable {
	
	private final ITrackManager manager;
	
	private final int width;
	private final int height;
	
	public RenderOverlayMusicDisplay() {
		manager = MusicPlayerManager.getPlayer().getTrackManager();
		height = 35;
		width = 120;
	}
	
	//? if <=1.21.11 {
	/*@Override
	public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
		final IAudioTrack track = manager.getCurrentTrack();
		if (track == null || track.getInfo() == null) {
			return;
		}
		
		final Font font = Minecraft.getInstance().font;
		
		guiGraphics.fill(0, 0, width, height, 0xFF212121);
		
		final String title = GuiTrackUtils.trimToWith(track.getInfo().getFixedTitle(), width - 6);
		guiGraphics.drawString(font, title, 3, 2, MusicPlayerColors.YELLOW, false);
		
		final String author = GuiTrackUtils.trimToWith(track.getInfo().getFixedAuthor(), (int) ((width - 6) / 0.75F));
		final org.joml.Matrix3x2fStack poseStack = guiGraphics.pose();
		poseStack.pushMatrix();
		poseStack.translate(3, 12);
		poseStack.scale(0.75F, 0.75F);
		guiGraphics.drawString(font, author, 0, 0, MusicPlayerColors.YELLOW, false);
		poseStack.popMatrix();
		
		guiGraphics.fill(6, 23, width - 6, 26, 0xFF555555);
		
		final double progress;
		if (track.getInfo().isStream()) {
			progress = 0.5;
		} else {
			final long duration = track.getDuration();
			progress = duration > 0 ? Math.max(0.0, Math.min(1.0, (double) track.getPosition() / duration)) : 0.0;
		}
		guiGraphics.fill(6, 23, 6 + (int) ((width - 12) * progress), 26, 0xFF3E9100);
		
		final String position = GuiTrackUtils.getFormattedPosition(track);
		poseStack.pushMatrix();
		poseStack.translate(6, 28);
		poseStack.scale(0.5F, 0.5F);
		guiGraphics.drawString(font, position, 0, 0, MusicPlayerColors.YELLOW, false);
		poseStack.popMatrix();
		
		final String duration = GuiTrackUtils.getFormattedDuration(track);
		final int durationWidth = font.width(duration);
		poseStack.pushMatrix();
		poseStack.translate(width - 6 - (durationWidth * 0.5F), 28);
		poseStack.scale(0.5F, 0.5F);
		guiGraphics.drawString(font, duration, 0, 0, MusicPlayerColors.YELLOW, false);
		poseStack.popMatrix();
	}
	*///?} else if <=26.3 {
	@Override
	public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
		final IAudioTrack track = manager.getCurrentTrack();
		if (track == null || track.getInfo() == null) {
			return;
		}
		
		final Font font = Minecraft.getInstance().font;
		
		guiGraphics.fill(0, 0, width, height, 0xFF212121);
		
		final String title = GuiTrackUtils.trimToWith(track.getInfo().getFixedTitle(), width - 6);
		guiGraphics.text(font, title, 3, 2, MusicPlayerColors.YELLOW, false);
		
		final String author = GuiTrackUtils.trimToWith(track.getInfo().getFixedAuthor(), (int) ((width - 6) / 0.75F));
		final org.joml.Matrix3x2fStack poseStack = guiGraphics.pose();
		poseStack.pushMatrix();
		poseStack.translate(3, 12);
		poseStack.scale(0.75F, 0.75F);
		guiGraphics.text(font, author, 0, 0, MusicPlayerColors.YELLOW, false);
		poseStack.popMatrix();
		
		guiGraphics.fill(6, 23, width - 6, 26, 0xFF555555);
		
		final double progress;
		if (track.getInfo().isStream()) {
			progress = 0.5;
		} else {
			final long duration = track.getDuration();
			progress = duration > 0 ? Math.max(0.0, Math.min(1.0, (double) track.getPosition() / duration)) : 0.0;
		}
		guiGraphics.fill(6, 23, 6 + (int) ((width - 12) * progress), 26, 0xFF3E9100);
		
		final String position = GuiTrackUtils.getFormattedPosition(track);
		poseStack.pushMatrix();
		poseStack.translate(6, 28);
		poseStack.scale(0.5F, 0.5F);
		guiGraphics.text(font, position, 0, 0, MusicPlayerColors.YELLOW, false);
		poseStack.popMatrix();
		
		final String duration = GuiTrackUtils.getFormattedDuration(track);
		final int durationWidth = font.width(duration);
		poseStack.pushMatrix();
		poseStack.translate(width - 6 - (durationWidth * 0.5F), 28);
		poseStack.scale(0.5F, 0.5F);
		guiGraphics.text(font, duration, 0, 0, MusicPlayerColors.YELLOW, false);
		poseStack.popMatrix();
	}
	//?} else {
	/*@Override
	public void extractRenderState(GuiGraphicsExtractor guiGraphics) {
		final IAudioTrack track = manager.getCurrentTrack();
		if (track == null || track.getInfo() == null) {
			return;
		}
		
		final Font font = Minecraft.getInstance().font;
		
		guiGraphics.fill(0, 0, width, height, 0xFF212121);
		
		final String title = GuiTrackUtils.trimToWith(track.getInfo().getFixedTitle(), width - 6);
		guiGraphics.text(font, title, 3, 2, MusicPlayerColors.YELLOW, false);
		
		final String author = GuiTrackUtils.trimToWith(track.getInfo().getFixedAuthor(), (int) ((width - 6) / 0.75F));
		final org.joml.Matrix3x2fStack poseStack = guiGraphics.pose();
		poseStack.pushMatrix();
		poseStack.translate(3, 12);
		poseStack.scale(0.75F, 0.75F);
		guiGraphics.text(font, author, 0, 0, MusicPlayerColors.YELLOW, false);
		poseStack.popMatrix();
		
		guiGraphics.fill(6, 23, width - 6, 26, 0xFF555555);
		
		final double progress;
		if (track.getInfo().isStream()) {
			progress = 0.5;
		} else {
			final long duration = track.getDuration();
			progress = duration > 0 ? Math.max(0.0, Math.min(1.0, (double) track.getPosition() / duration)) : 0.0;
		}
		guiGraphics.fill(6, 23, 6 + (int) ((width - 12) * progress), 26, 0xFF3E9100);
		
		final String position = GuiTrackUtils.getFormattedPosition(track);
		poseStack.pushMatrix();
		poseStack.translate(6, 28);
		poseStack.scale(0.5F, 0.5F);
		guiGraphics.text(font, position, 0, 0, MusicPlayerColors.YELLOW, false);
		poseStack.popMatrix();
		
		final String duration = GuiTrackUtils.getFormattedDuration(track);
		final int durationWidth = font.width(duration);
		poseStack.pushMatrix();
		poseStack.translate(width - 6 - (durationWidth * 0.5F), 28);
		poseStack.scale(0.5F, 0.5F);
		guiGraphics.text(font, duration, 0, 0, MusicPlayerColors.YELLOW, false);
		poseStack.popMatrix();
	}
	*///?}
	
	public int getWidth() {
		return width;
	}
	
	public int getHeight() {
		return height;
	}
	
}
