package com.example.duckhuntproject.Sound;

import android.content.Context;
import android.media.MediaPlayer;

import com.example.duckhuntproject.R;

public class BackgroundMusicManager {
    private MediaPlayer mediaPlayer;
    private Context context;
    private float volume = 0.5f; // giá trị từ 0.0f đến 1.0f

    public BackgroundMusicManager(Context context) {
        this.context = context;
//        // load backgroundMusic
//        play(R.raw.title_screen,true);
    }

    public void play(int resId, boolean loop) {
        stop();
        mediaPlayer = MediaPlayer.create(context, resId);
        mediaPlayer.setLooping(loop);
        mediaPlayer.setVolume(volume, volume);
        mediaPlayer.start();
    }

    public void pause() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
        }
    }
    public void resume() {
        if (mediaPlayer != null) {
            mediaPlayer.start();
        }
    }
    public void setVolume(float volume) {
        this.volume = volume;
        if (mediaPlayer != null) {
            mediaPlayer.setVolume(volume, volume);
        }
    }

    public void stop() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}
