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
	
	public static final String DEFAULT_AUDIO_MIXER_VENDOR = "Sun";
	public static final String DEFAULT_AUDIO_MIXER_DESCRIPTION = "Direct Audio Device";
	
	/**
	 * @return an opened and started line from Java Sound's shared default mixer, or {@code null} if unavailable
	 */
	public static SourceDataLine openDefaultLine(AudioFormat format) {
		final DataLine.Info lineInfo = new DataLine.Info(SourceDataLine.class, format);
		for (final Mixer.Info mixerInfo : AudioSystem.getMixerInfo()) {
			if (!isDefaultAudioMixer(mixerInfo)) {
				continue;
			}
			final Mixer mixer = AudioSystem.getMixer(mixerInfo);
			if (!mixer.isLineSupported(lineInfo)) {
				continue;
			}
			try {
				final SourceDataLine line = (SourceDataLine) mixer.getLine(lineInfo);
				line.open(format);
				line.start();
				return line;
			} catch (final Exception ignored) {
			}
		}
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
	 * @return {@code true} if the mixer is Java Sound's shared default unmixer
	 */
	public static boolean isDefaultAudioMixer(Mixer.Info mixerInfo) {
		if (mixerInfo == null) {
			return false;
		}
		final String vendor = mixerInfo.getVendor();
		final String description = mixerInfo.getDescription();
		final boolean genericVendor = vendor != null && (vendor.startsWith("Sun") || vendor.startsWith("Oracle"));
		final boolean genericDescription = description != null && description.startsWith(DEFAULT_AUDIO_MIXER_DESCRIPTION);
		return genericVendor && genericDescription;
	}
	
	/**
	 * @return playable mixer names, with the shared default mixer first
	 */
	public static List<String> findAudioDevices(Line.Info lineInfo) {
		final List<String> list = new ArrayList<>();
		String defaultName = null;
		for (final Mixer.Info mixerInfo : AudioSystem.getMixerInfo()) {
			final Mixer mixer = AudioSystem.getMixer(mixerInfo);
			if (mixer.isLineSupported(lineInfo)) {
				if (isDefaultAudioMixer(mixerInfo)) {
					if (defaultName == null) {
						defaultName = mixerInfo.getName();
					}
				} else {
					list.add(mixerInfo.getName());
				}
			}
		}
		if (defaultName != null) {
			list.add(0, defaultName);
		}
		return list;
	}
}

