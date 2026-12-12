package info.u_team.music_player.gui.controls;

//? if <=1.21.11 {
/*import net.minecraft.client.gui.GuiGraphics;
*///?} else {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?}
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class TextureButton extends Button {
	
	private Identifier texture;
	private final int textureWidth;
	private final int textureHeight;
	
	public TextureButton(int x, int y, int width, int height, Identifier texture, int textureWidth, int textureHeight, Runnable onPress) {
		super(x, y, width, height, Component.empty(), button -> onPress.run(), Button.DEFAULT_NARRATION);
		this.texture = texture;
		this.textureWidth = textureWidth;
		this.textureHeight = textureHeight;
	}
	
	public TextureButton(int x, int y, int size, Identifier texture, Runnable onPress) {
		this(x, y, size, size, texture, 128, 128, onPress);
	}
	
	public void setTexture(Identifier texture) {
		this.texture = texture;
	}
	
	//? if <=1.21.11 {
	/*@Override
	public void renderContents(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
		if (isHoveredOrFocused()) {
			guiGraphics.fill(getX() - 1, getY() - 1, getX() + getWidth() + 1, getY() + getHeight() + 1, 0x44FFFFFF);
		}
		int texX = getX() + (getWidth() - 16) / 2;
		int texY = getY() + (getHeight() - 16) / 2;
		guiGraphics.pose().pushMatrix();
		guiGraphics.pose().translate(texX, texY);
		float scaleX = 16f / textureWidth;
		float scaleY = 16f / textureHeight;
		guiGraphics.pose().scale(scaleX, scaleY);
		
		guiGraphics.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, texture,
				0, 0,
				0f, 0f,
				textureWidth, textureHeight,
				textureWidth, textureHeight
		);
		
		guiGraphics.pose().popMatrix();
	}
	*///?} else if <=26.3 {
	@Override
	public void extractContents(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
		if (isHoveredOrFocused()) {
			guiGraphics.fill(getX() - 1, getY() - 1, getX() + getWidth() + 1, getY() + getHeight() + 1, 0x44FFFFFF);
		}
		int texX = getX() + (getWidth() - 16) / 2;
		int texY = getY() + (getHeight() - 16) / 2;
		
		guiGraphics.pose().pushMatrix();
		guiGraphics.pose().translate(texX, texY);
		float scaleX = 16f / textureWidth;
		float scaleY = 16f / textureHeight;
		guiGraphics.pose().scale(scaleX, scaleY);
		
		guiGraphics.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, texture,
				0, 0,
				0f, 0f,
				textureWidth, textureHeight,
				textureWidth, textureHeight
		);
		
		guiGraphics.pose().popMatrix();
	}
	//?} else {
	/*@Override
	protected void extractContents(GuiGraphicsExtractor guiGraphics) {
		if (isHovered() || isFocused()) {
			guiGraphics.fill(getX() - 1, getY() - 1, getX() + getWidth() + 1, getY() + getHeight() + 1, 0x44FFFFFF);
		}
		int texX = getX() + (getWidth() - 16) / 2;
		int texY = getY() + (getHeight() - 16) / 2;
		
		guiGraphics.pose().pushMatrix();
		guiGraphics.pose().translate(texX, texY);
		float scaleX = 16f / textureWidth;
		float scaleY = 16f / textureHeight;
		guiGraphics.pose().scale(scaleX, scaleY);
		
		guiGraphics.blit(net.minecraft.client.gui.GuiPipeline.TEXTURED, texture,
				0, 0,
				0f, 0f,
				textureWidth, textureHeight,
				textureWidth, textureHeight
		);
		
		guiGraphics.pose().popMatrix();
	}
	*///?}
}
