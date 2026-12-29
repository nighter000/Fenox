package com.local.filemanager.playback

import android.app.PendingIntent
import android.content.Intent
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.local.filemanager.MainActivity

/**
 * Hosts the ExoPlayer instance and its MediaSession so audio keeps playing
 * while the app is in the background. Media3 provides the media notification
 * (with artwork, play/pause and skip controls) for the session automatically.
 */
class PlaybackService : MediaSessionService() {

  private var mediaSession: MediaSession? = null

  override fun onCreate() {
    super.onCreate()
    val player = ExoPlayer.Builder(this)
      .setAudioAttributes(
        AudioAttributes.Builder()
          .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
          .setUsage(C.USAGE_MEDIA)
          .build(),
        /* handleAudioFocus = */ true,
      )
      .setHandleAudioBecomingNoisy(true)
      .build()

    // Tapping the notification brings the app back to the front.
    val sessionActivity = PendingIntent.getActivity(
      this,
      0,
      Intent(this, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
      },
      PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    mediaSession = MediaSession.Builder(this, player)
      .setSessionActivity(sessionActivity)
      .build()
  }

  override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

  override fun onTaskRemoved(rootIntent: Intent?) {
    val player = mediaSession?.player
    // Background playback continues while playing; stop the service when the
    // task is swiped away and nothing is playing anymore.
    val stillPlaying = player != null &&
      player.playWhenReady &&
      player.mediaItemCount > 0 &&
      player.playbackState != Player.STATE_ENDED &&
      player.playbackState != Player.STATE_IDLE
    if (!stillPlaying) stopSelf()
  }

  override fun onDestroy() {
    mediaSession?.run {
      player.release()
      release()
    }
    mediaSession = null
    super.onDestroy()
  }
}
