package info.u_team.music_player.gui.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public class ScreenUtil {

	public static Screen getCurrentScreen(Minecraft mc) {
		if (mc == null) {
			return null;
		}
		//? if <=26.1.2 {
		return mc.screen;
		//?} else {
		/*return mc.gui.screen();
		*///?}
	}
}
