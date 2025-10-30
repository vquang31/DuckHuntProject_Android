package com.example.duckhuntproject.ui.popup;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import com.example.duckhuntproject.CommonScripts.ConstBundle;
import com.example.duckhuntproject.Manager.GameManager;
import com.example.duckhuntproject.R;
import com.example.duckhuntproject.models.User;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link ProfileFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class ProfileFragment extends PopupFragment {



    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

    }

    @Override
    protected void initData() {

    }

    @Override
    protected void addEvent(View view) {
        Button exitButton = view.findViewById(R.id.exitButton);
        exitButton.setOnClickListener(v -> {
//            FragmentManager fm = getParentFragmentManager();
//            GameManager.getInstance().resumeGame();
            deleteThis();
        });
    }

    @Override
    protected void updateUI(View view) {
        if(getArguments() != null){
            User user = (User) getArguments().getSerializable(ConstBundle.BUNDLE_USER);
            if(user != null){
                TextView usernameTextView = view.findViewById(R.id.usernameLabel);
                TextView emailTextView = view.findViewById(R.id.emailLabel);
                TextView phoneTextView = view.findViewById(R.id.phoneLabel);
                TextView nameTextView = view.findViewById(R.id.nameLabel);
                TextView addressTextView = view.findViewById(R.id.addressLabel);

                usernameTextView.setText(getString(R.string.profile_username, user.getUsername() != null ? user.getUsername() : ""));
                emailTextView.setText(getString(R.string.profile_email, user.getMail() != null ? user.getMail() : ""));
                phoneTextView.setText(getString(R.string.profile_phone, user.getPhone() != null ? user.getPhone() : ""));
                nameTextView.setText(getString(R.string.profile_name, user.getName() != null ? user.getName() : ""));
                addressTextView.setText(getString(R.string.profile_address, user.getAddress() != null ? user.getAddress() : ""));
            }
        }
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }
}