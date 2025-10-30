package com.example.duckhuntproject.Sound;

import com.example.duckhuntproject.R;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;

import java.util.HashMap;

public class SoundEffectManager {
    private SoundPool soundPool;
    private HashMap<Integer, Integer> soundMap;
    private float volume = 0.5f;

    public SoundEffectManager(Context context) {
        AudioAttributes attrs = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();

        soundPool = new SoundPool.Builder()
                .setMaxStreams(10)
                .setAudioAttributes(attrs)
                .build();

        soundMap = new HashMap<>();
//         load trước các âm thanh
        soundMap.put(R.raw.gunshot_sfx, soundPool.load(context, R.raw.gunshot_sfx, 1));
        soundMap.put(R.raw.game_over, soundPool.load(context, R.raw.game_over, 1));
        soundMap.put(R.raw.round_clear, soundPool.load(context, R.raw.round_clear, 1));
        soundMap.put(R.raw.you_failed, soundPool.load(context, R.raw.you_failed, 1));

    }

    public void play(int resId) {
        Integer soundId = soundMap.get(resId);
        if (soundId != null) {
            soundPool.play(soundId, volume, volume, 1, 0, 1f);
        }
    }

    public void setVolume(float volume) {
        this.volume = volume;
    }

    public void release() {
        soundPool.release();
    }
}
