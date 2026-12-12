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
	
	/**
	 * Java Sound's default unmixer. On Linux this routes through the system audio server (PulseAudio/PipeWire) instead of
	 * grabbing an exclusive ALSA device, which is what Minecraft's OpenAL context uses.
	 */
	public static final String DEFAULT_AUDIO_MIXER_VENDOR = "Sun";
	public static final String DEFAULT_AUDIO_MIXER_DESCRIPTION = "Direct Audio Device";
	
	/**
	 * Returns a working {@link SourceDataLine} for the provided audio format on Java's default shared mixer.
	 *
	 * @param format the format to open
	 * @return an opened and started line, or {@code null} when the default mixer cannot provide one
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
				// Fall back to AudioSystem.getSourceDataLine / other mixers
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
	 * @param mixerInfo the mixer to check
	 * @return {@code true} if the mixer is Java Sound's default unmixer (shared, server routed)
	 */
	public static boolean isDefaultAudioMixer(Mixer.Info mixerInfo) {
		if (mixerInfo == null) {
			return false;
		}
		final String vendor = mixerInfo.getVendor();
		final String description = mixerInfo.getDescription();
		// Generic Java Sound mixers are provided by "Sun"/"Oracle". Native backends (e.g. "ALSA (http://www.alsa-project.org)")
		// report their own vendor, so requiring the vendor here avoids treating raw hardware devices as the default mixer.
		final boolean genericVendor = vendor != null && (vendor.startsWith("Sun") || vendor.startsWith("Oracle"));
		final boolean genericDescription = description != null && description.startsWith(DEFAULT_AUDIO_MIXER_DESCRIPTION);
		return genericVendor && genericDescription;
	}
	
	/**
	 * Find all mixers (devices) which can play the supplied line info. The default shared mixer is always listed first
	 * (when available) so that users can fall back to the audio server.
	 *
	 * @param lineInfo the line info to check against
	 * @return ordered list of mixer names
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

