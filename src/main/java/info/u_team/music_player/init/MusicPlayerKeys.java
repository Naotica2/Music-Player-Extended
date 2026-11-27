package info.u_team.music_player.init;

import static info.u_team.music_player.init.MusicPlayerLocalization.KEY_CATEGORY;
import static info.u_team.music_player.init.MusicPlayerLocalization.KEY_OPEN;
import static info.u_team.music_player.init.MusicPlayerLocalization.KEY_PAUSE;
import static info.u_team.music_player.init.MusicPlayerLocalization.KEY_SKIP_BACK;
import static info.u_team.music_player.init.MusicPlayerLocalization.KEY_SKIP_FORWARD;

import com.mojang.blaze3d.platform.InputConstants;

//? if <=1.21.11 {
/*import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
*///?} else {
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
//?}
import net.minecraft.client.KeyMapping;

public class MusicPlayerKeys {
	
	//? if <=26.2 {
	private static final InputConstants.Type KEY_TYPE = InputConstants.Type.KEYSYM;
	//?} else {
	/*private static final InputConstants.Type KEY_TYPE = InputConstants.Type.KEYBOARD;
	*///?}
	
	public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(net.minecraft.resources.Identifier.fromNamespaceAndPath(info.u_team.music_player.MusicPlayerReference.MODID, "category"));
	
	public static final KeyMapping OPEN = new KeyMapping(KEY_OPEN, KEY_TYPE, InputConstants.KEY_F8, CATEGORY);
	public static final KeyMapping PAUSE = new KeyMapping(KEY_PAUSE, KEY_TYPE, InputConstants.KEY_NUMPAD8, CATEGORY);
	public static final KeyMapping SKIP_FORWARD = new KeyMapping(KEY_SKIP_FORWARD, KEY_TYPE, InputConstants.KEY_NUMPAD9, CATEGORY);
	public static final KeyMapping SKIP_BACK = new KeyMapping(KEY_SKIP_BACK, KEY_TYPE, InputConstants.KEY_NUMPAD7, CATEGORY);
	
	public static void register() {
		//? if <=1.21.11 {
		/*KeyBindingHelper.registerKeyBinding(OPEN);
		KeyBindingHelper.registerKeyBinding(PAUSE);
		KeyBindingHelper.registerKeyBinding(SKIP_FORWARD);
		KeyBindingHelper.registerKeyBinding(SKIP_BACK);
		*///?} else {
		KeyMappingHelper.registerKeyMapping(OPEN);
		KeyMappingHelper.registerKeyMapping(PAUSE);
		KeyMappingHelper.registerKeyMapping(SKIP_FORWARD);
		KeyMappingHelper.registerKeyMapping(SKIP_BACK);
		//?}
	}
}
