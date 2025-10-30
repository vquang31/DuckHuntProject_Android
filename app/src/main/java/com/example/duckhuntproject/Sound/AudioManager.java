package com.example.duckhuntproject.Sound;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.duckhuntproject.CommonScripts.ConstPrefName;

//import com.example.duckhuntproject.CommonScripts.Singleton;

public class AudioManager  {

    private SharedPreferences preferences;
    private static volatile AudioManager instance;

    public static AudioManager getInstance( Context context) {
        if(instance == null){
            synchronized (AudioManager.class){
                if(instance == null){
                    instance = new AudioManager(context);
                }
            }
        }
        return instance;
    }

    public static final String KEY_MASTER = "master_volume";
    public static final String KEY_BGM = "bgm_volume";
    public static final String KEY_SFX = "sfx_volume";

    public float masterVolume = 0.5f;
    public float bgmVolume = 0.5f;
    public float sfxVolume = 0.5f;



    public BackgroundMusicManager bgManager;
    private SoundEffectManager fxManager;
//    private float masterVolume = 0.5f;

    private AudioManager(Context context) {
        // SharedPreferences để load và lưu settings
        preferences = context.getSharedPreferences(ConstPrefName.PREF_NAME_AUDIO, Context.MODE_PRIVATE);
        masterVolume = preferences.getFloat(KEY_MASTER, 0.5f);
        bgmVolume = preferences.getFloat(KEY_BGM, 0.5f);
        sfxVolume = preferences.getFloat(KEY_SFX, 0.5f);


        bgManager = new BackgroundMusicManager(context);
        fxManager = new SoundEffectManager(context);


        setMasterVolume(masterVolume, bgmVolume, sfxVolume);
    }

    public void init(){
    }


    public void playSoundFX(int resId) {
        fxManager.play(resId);
    }

    public void setMasterVolume(float masterVolume, float bgmVolume, float sfxVolume)  {
        setBackgroundVolume(masterVolume, bgmVolume);
        setSoundEffectVolume(masterVolume, sfxVolume);
    }

    private void setBackgroundVolume(float masterVolume, float bgmVolume)  {
        this.masterVolume = masterVolume;
        this.bgmVolume = bgmVolume;
        bgManager.setVolume(masterVolume * bgmVolume);
    }

    private void setSoundEffectVolume(float masterVolume, float sfxVolume) {
        this.masterVolume = masterVolume;
        this.sfxVolume = sfxVolume;
        fxManager.setVolume(masterVolume * sfxVolume);
    }

    public void stopMusic() {
        bgManager.stop();
    }

    public void saveVolume(String key, float value) {
        preferences.edit().putFloat(key, value).apply();
    }
    public void release() {
        bgManager.stop();
        fxManager.release();
    }
}
