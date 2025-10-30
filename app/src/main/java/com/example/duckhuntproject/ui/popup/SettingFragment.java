package com.example.duckhuntproject.ui.popup;


import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.SeekBar;

//import com.example.duckhuntproject.CommonScripts.Singleton;
import com.example.duckhuntproject.CommonScripts.ConstPrefName;
import com.example.duckhuntproject.Manager.GameManager;
import com.example.duckhuntproject.R;
import com.example.duckhuntproject.Sound.AudioManager;

public class SettingFragment extends PopupFragment {

    private AudioManager audioManager;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_setting, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }

    @Override
    protected void initData() {
        Context context = requireContext();
        audioManager = AudioManager.getInstance(context);
        audioManager.setMasterVolume(audioManager.masterVolume, audioManager.bgmVolume, audioManager.sfxVolume);
    }

    @Override
    protected void addEvent(View view) {
        SeekBar masterSlider = view.findViewById(R.id.masterSeekBar);
        SeekBar  bgmSlider = view.findViewById(R.id.bgmSeekBar);
        SeekBar  sfxSlider = view.findViewById(R.id.sfxSeekBar);
        Button exitButton = view.findViewById(R.id.exitButton);

        // Gán giá trị cũ cho slider
        masterSlider.setProgress((int)(audioManager.masterVolume * 100));
        bgmSlider.setProgress((int)(audioManager.bgmVolume * 100));
        sfxSlider.setProgress((int)(audioManager.sfxVolume * 100));

        masterSlider.setOnSeekBarChangeListener(createSeekBarChangeListener(AudioManager.KEY_MASTER));
        bgmSlider.setOnSeekBarChangeListener(createSeekBarChangeListener(AudioManager.KEY_BGM));
        sfxSlider.setOnSeekBarChangeListener(createSeekBarChangeListener(AudioManager.KEY_SFX));

        exitButton.setOnClickListener(v -> {
            FragmentManager fm = getParentFragmentManager();
            GameManager.getInstance().resumeGame();
            deleteThis();
        });
    }

    @Override
    protected void updateUI(View view) {

    }

    private SeekBar.OnSeekBarChangeListener createSeekBarChangeListener(final String key) {
        return new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                float volume = progress / 100f;
                switch (key) {
                    case AudioManager.KEY_MASTER:
                        audioManager.masterVolume = volume;
                        break;
                    case AudioManager.KEY_BGM:
                        audioManager.bgmVolume = volume;
                        break;
                    case AudioManager.KEY_SFX:
                        audioManager.sfxVolume = volume;
                        break;
                }
                audioManager.setMasterVolume(audioManager.masterVolume, audioManager.bgmVolume, audioManager.sfxVolume);

                audioManager.saveVolume(key, volume);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        };
    }



}