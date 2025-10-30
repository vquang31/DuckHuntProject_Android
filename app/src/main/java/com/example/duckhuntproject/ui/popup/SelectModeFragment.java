package com.example.duckhuntproject.ui.popup;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.duckhuntproject.CommonScripts.ConstGame;
import com.example.duckhuntproject.R;
import com.example.duckhuntproject.ui.GameFragment.InGameFragment;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link SelectModeFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class SelectModeFragment extends PopupFragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_select_mode, container, false);
    }


    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

    }

    @Override
    protected void initData() {

    }

    @Override
    protected void addEvent(View view) {
        view.findViewById(R.id.easyModeBtn).setOnClickListener(v -> {
            InGameFragment.getInstance().initGame(ConstGame.EASY_MODE);
            deleteThis();
        });
        view.findViewById(R.id.normalModeBtn).setOnClickListener(v -> {
            InGameFragment.getInstance().initGame(ConstGame.NORMAL_MODE);
            deleteThis();
        });
        view.findViewById(R.id.hardModeBtn).setOnClickListener(v -> {
            InGameFragment.getInstance().initGame(ConstGame.HARD_MODE);
            deleteThis();
        });
    }

    @Override
    protected void updateUI(View view) {

    }
}