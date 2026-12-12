package info.u_team.music_player.lavaplayer.api.util;

import java.util.ArrayList;
import java.util.List;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.Line;
import javax.sound.sampled.Mixer;
import javax.sound.sampled.SourceDataLine;

public class AudioUtil {
	
	public static final String DEFAULT_AUDIO_MIXER_NAME = "Default";
	
	/**
	 * @return the shared Java Sound line, which is routed through the OS audio server where one is available
	 */
	public static SourceDataLine openDefaultLine(AudioFormat format) {
		try {
			final SourceDataLine line = AudioSystem.getSourceDataLine(format);
			line.open(format);
			line.start();
			return line;
		} catch (final Exception ignored) {
			return null;
		}
	}
	
	/**
	 * @return {@code true} if the mixer is a shared Java Sound device rather than a raw hardware device
	 */
	public static boolean isSharedMixer(Mixer mixer) {
		return mixer != null && mixer.getClass().getName().startsWith("com.sun.media.sound.");
	}
	
	/**
	 * @return playable mixer names, with the shared default device first under {@link #DEFAULT_AUDIO_MIXER_NAME}
	 */
	public static List<String> findAudioDevices(Line.Info lineInfo) {
		final List<String> list = new ArrayList<>();
		if (supportsDefault(lineInfo)) {
			list.add(DEFAULT_AUDIO_MIXER_NAME);
		}
		for (final Mixer.Info mixerInfo : AudioSystem.getMixerInfo()) {
			final Mixer mixer = AudioSystem.getMixer(mixerInfo);
			if (mixer.isLineSupported(lineInfo) && !isSharedMixer(mixer)) {
				list.add(mixerInfo.getName());
			}
		}
		return list;
	}
	
	/**
	 * @return the mixer bound to a name from {@link #findAudioDevices(Line.Info)}
	 */
	public static Mixer findMixer(String name, Line.Info lineInfo) {
		if (DEFAULT_AUDIO_MIXER_NAME.equals(name)) {
			return null;
		}
		Mixer fallback = null;
		for (final Mixer.Info mixerInfo : AudioSystem.getMixerInfo()) {
			final Mixer mixer = AudioSystem.getMixer(mixerInfo);
			if (!mixer.isLineSupported(lineInfo) || isSharedMixer(mixer)) {
				continue;
			}
			if (mixerInfo.getName().equals(name)) {
				return mixer;
			}
			if (fallback == null) {
				fallback = mixer;
			}
		}
		return fallback;
	}
	
	private static boolean supportsDefault(Line.Info lineInfo) {
		if (!(lineInfo instanceof DataLine.Info dataLineInfo) || !dataLineInfo.getLineClass().isAssignableFrom(SourceDataLine.class) || dataLineInfo.getFormats().length == 0) {
			return false;
		}
		final SourceDataLine line = openDefaultLine(dataLineInfo.getFormats()[0]);
		if (line == null) {
			return false;
		}
		line.close();
		return true;
	}
}

