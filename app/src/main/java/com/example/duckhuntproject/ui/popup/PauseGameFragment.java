package com.example.duckhuntproject.ui.popup;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import com.example.duckhuntproject.Manager.GameManager;
import com.example.duckhuntproject.R;
import com.example.duckhuntproject.ui.GameFragment.MenuFragment;


public class PauseGameFragment extends PopupFragment{

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_pause_game, container, false);

        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

    }

    @Override
    protected void initData() {

    }

    @Override
    protected void addEvent(View view){
        // Resume
        Button resumeButton = view.findViewById(R.id.resumeButton);
        resumeButton.setOnClickListener(v -> {
            GameManager.getInstance().resumeGame();
            deleteThis();
        });

        // Setting
        Button settingButton = view.findViewById(R.id.settingButton);
        settingButton.setOnClickListener(v -> {

            getParentFragmentManager().beginTransaction()
                    .replace(R.id.popup_fragment, new SettingFragment())
                    .commit();
            deleteThis();
        });

        // Back to Menu
        Button backToMenuButton = view.findViewById(R.id.backToMenuButton);
        backToMenuButton.setOnClickListener(v -> {

            // load MenuFragment vào game_fragment
            MenuFragment menuFragment = MenuFragment.getInstance();
            requireActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.game_fragment, menuFragment)
                    .commit();

            deleteThis();
        });

        // Quit
        Button quitButton = view.findViewById(R.id.quitGameButton);
        quitButton.setOnClickListener(v -> {
            requireActivity().finishAffinity(); // thoát toàn bộ app
        });
    }

    @Override
    protected void updateUI(View view) {

    }

}
