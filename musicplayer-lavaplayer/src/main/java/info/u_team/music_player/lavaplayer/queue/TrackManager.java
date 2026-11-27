package info.u_team.music_player.lavaplayer.queue;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.sedmelluq.discord.lavaplayer.player.AudioPlayer;
import com.sedmelluq.discord.lavaplayer.player.event.AudioEventAdapter;
import com.sedmelluq.discord.lavaplayer.tools.FriendlyException;
import com.sedmelluq.discord.lavaplayer.track.AudioTrack;
import com.sedmelluq.discord.lavaplayer.track.AudioTrackEndReason;

import info.u_team.music_player.lavaplayer.MusicPlayer;
import info.u_team.music_player.lavaplayer.api.audio.IPlayingTrack;
import info.u_team.music_player.lavaplayer.api.queue.ITrackManager;
import info.u_team.music_player.lavaplayer.api.queue.ITrackQueue;
import info.u_team.music_player.lavaplayer.impl.PlayingTrackImpl;

public class TrackManager extends AudioEventAdapter implements ITrackManager {
	
	private static final Logger LOGGER = LoggerFactory.getLogger(TrackManager.class);
	private static final int MAX_CONSECUTIVE_LOAD_FAILURES = 3;
	
	private final MusicPlayer musicPlayer;
	
	private final AudioPlayer audioPlayer;
	
	private volatile TrackQueueWrapper queueWrapper;
	private final AtomicInteger consecutiveLoadFailures = new AtomicInteger();
	private final AtomicBoolean trackProducedAudio = new AtomicBoolean();
	private final AtomicReference<AudioTrack> lastFailedTrack = new AtomicReference<>();
	
	public TrackManager(MusicPlayer musicPlayer, AudioPlayer audioPlayer) {
		this.musicPlayer = musicPlayer;
		this.audioPlayer = audioPlayer;
		audioPlayer.addListener(this);
	}
	
	public void markAudioProduced() {
		trackProducedAudio.set(true);
		consecutiveLoadFailures.set(0);
	}
	
	@Override
	public void onTrackStart(AudioPlayer player, AudioTrack track) {
		trackProducedAudio.set(false);
	}
	
	@Override
	public void onTrackException(AudioPlayer player, AudioTrack track, FriendlyException exception) {
		lastFailedTrack.set(track);
		final String title = track != null && track.getInfo() != null ? track.getInfo().title : "unknown";
		LOGGER.warn("Audio track error for '{}': {}", title, exception.getMessage());
	}
	
	@Override
	public void onTrackStuck(AudioPlayer player, AudioTrack track, long thresholdMs) {
		lastFailedTrack.set(track);
		final String title = track != null && track.getInfo() != null ? track.getInfo().title : "unknown";
		LOGGER.warn("Audio track stalled for '{}' ({}ms); skipping", title, thresholdMs);
		skip();
	}
	
	@Override
	public void onTrackEnd(AudioPlayer player, AudioTrack track, AudioTrackEndReason endReason) {
		if (endReason != AudioTrackEndReason.FINISHED && endReason != AudioTrackEndReason.LOAD_FAILED) {
			return;
		}
		final boolean hadException = track != null && track == lastFailedTrack.get();
		final boolean producedAudio = trackProducedAudio.get();
		final boolean failed = endReason == AudioTrackEndReason.LOAD_FAILED || hadException || !producedAudio;
		if (!failed) {
			consecutiveLoadFailures.set(0);
			skip();
			return;
		}
		final int failures = consecutiveLoadFailures.incrementAndGet();
		final String title = track != null && track.getInfo() != null ? track.getInfo().title : "unknown";
		if (failures >= MAX_CONSECUTIVE_LOAD_FAILURES) {
			LOGGER.error("Stopping playback after {} consecutive track load failures (last failed: '{}')", failures, title);
			stop();
			return;
		}
		LOGGER.warn("Track failed to load ({}/{}) - skipping '{}'", failures, MAX_CONSECUTIVE_LOAD_FAILURES, title);
		skipAfterFailure(track);
	}
	
	@Override
	public void start() {
		consecutiveLoadFailures.set(0);
		trackProducedAudio.set(false);
		lastFailedTrack.set(null);
		setPaused(false);
		skip();
	}
	
	@Override
	public void stop() {
		consecutiveLoadFailures.set(0);
		trackProducedAudio.set(false);
		lastFailedTrack.set(null);
		setPaused(false);
		audioPlayer.stopTrack();
		queueWrapper = null;
	}
	
	@Override
	public void setTrackQueue(ITrackQueue queue) {
		consecutiveLoadFailures.set(0);
		trackProducedAudio.set(false);
		lastFailedTrack.set(null);
		if (queue == null) {
			queueWrapper = null;
			return;
		}
		queueWrapper = new TrackQueueWrapper(queue);
	}
	
	@Override
	public void skip() {
		skipInternal(null);
	}
	
	private void skipAfterFailure(AudioTrack failedTrack) {
		skipInternal(failedTrack);
	}
	
	private void skipInternal(AudioTrack failedTrack) {
		final TrackQueueWrapper wrapper = this.queueWrapper;
		if (wrapper == null) {
			stop();
			return;
		}
		if (wrapper.calculateNext()) {
			final AudioTrack nextTrack = wrapper.getNext();
			if (nextTrack != null) {
				if (failedTrack != null && failedTrack.getUserData() != null && nextTrack.getUserData() == failedTrack.getUserData()) {
					LOGGER.warn("Stopping playback instead of retrying the same failing track '{}'",
							failedTrack.getInfo() != null ? failedTrack.getInfo().title : "unknown");
					stop();
					return;
				}
				audioPlayer.startTrack(nextTrack, false);
				return;
			}
		}
		stop();
	}
	
	@Override
	public void setPaused(boolean value) {
		audioPlayer.setPaused(value);
	}
	
	@Override
	public boolean isPaused() {
		return audioPlayer.isPaused();
	}
	
	@Override
	public IPlayingTrack getCurrentTrack() {
		return audioPlayer.getPlayingTrack() == null ? null : new PlayingTrackImpl(musicPlayer, audioPlayer.getPlayingTrack());
	}
}
