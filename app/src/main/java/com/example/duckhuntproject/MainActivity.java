package com.example.duckhuntproject;


import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;

import android.content.Context;
import android.os.Bundle;
import android.view.View;

import com.example.duckhuntproject.Sound.AudioManager;
import com.example.duckhuntproject.ui.popup.LoginFragment;
import com.example.duckhuntproject.ui.GameFragment.MenuFragment;

public class MainActivity extends AppCompatActivity {

    FragmentManager fragmentManager;
    AudioManager audioManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main); // layout bạn tạo ở res/layout

//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
//            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
//            return insets;
//        });
        fragmentManager = getSupportFragmentManager();
        initGameFragment();
        initPopupFragment();
        initSoundSystem();

    }

    private void initSoundSystem() {
        audioManager = AudioManager.getInstance(this);
    }

    private void initPopupFragment() {
        fragmentManager.beginTransaction()
                .replace(R.id.popup_fragment, new LoginFragment())
                .commit();

    }


    private void initGameFragment()
    {
        MenuFragment menuFragment = MenuFragment.getInstance();
        fragmentManager.beginTransaction()
                .replace(R.id.game_fragment, menuFragment)
                .commit();
    }

    @Override
    protected void onStart(){
        super.onStart();
        AudioManager.getInstance( this).bgManager.play(R.raw.title_screen,true);
    }




    @Override
    protected void onDestroy() {
        super.onDestroy();
        AudioManager.getInstance( this).release();
    }
    @Override
    protected void onPause() {
        super.onPause();
        AudioManager.getInstance( this).bgManager.pause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        AudioManager.getInstance( this).bgManager.resume();
    }
}
