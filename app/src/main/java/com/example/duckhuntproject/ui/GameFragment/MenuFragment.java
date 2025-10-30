package com.example.duckhuntproject.ui.GameFragment;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import com.example.duckhuntproject.CommonScripts.ConstBundle;
import com.example.duckhuntproject.CommonScripts.ConstGame;
import com.example.duckhuntproject.CommonScripts.ConstPrefName;
import com.example.duckhuntproject.Network.ApiClient;
import com.example.duckhuntproject.Network.ApiService;
import com.example.duckhuntproject.R;
import com.example.duckhuntproject.Sound.AudioManager;
import com.example.duckhuntproject.models.User;
import com.example.duckhuntproject.models.UserResponse;
import com.example.duckhuntproject.ui.popup.HistoryFragment;
import com.example.duckhuntproject.ui.popup.LoginFragment;
import com.example.duckhuntproject.ui.popup.ProfileFragment;
import com.example.duckhuntproject.ui.popup.ScoreBoardFragment;
import com.example.duckhuntproject.ui.popup.SettingFragment;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link MenuFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class MenuFragment extends Fragment {

    private static MenuFragment instance;

    public static MenuFragment getInstance() {
        if(instance == null){
            instance = new MenuFragment();
        }
        return instance;
    }

    User user;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_menu, container, false);

        addEvent(root);
        updateUI(root);
        AudioManager.getInstance( getContext()).bgManager.play(R.raw.title_screen,true);
        return root; //  trả về root đã inflate
    }

    private void updateUI(View root) {
        TextView versionTextView = root.findViewById(R.id.versionTextView);
        versionTextView.setText(getString(R.string.version, ConstGame.GAME_VERSION));
    }

    private void addEvent(View root) {
        Button playButton = root.findViewById(R.id.playGameButton);
        Button profileButton = root.findViewById(R.id.profileButton);
        Button scoreBoardButton = root.findViewById(R.id.scoreBoardButton);
        Button settingButton = root.findViewById(R.id.settingButton);
        Button exitButton = root.findViewById(R.id.exitGameButton);
        Button historyButton = root.findViewById(R.id.historyButton);
        Button logOutButton = root.findViewById(R.id.logoutButton);

        // Play
        playButton.setOnClickListener(v -> {
            getParentFragmentManager().popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
            MenuFragment.getInstance().onDestroy();

            InGameFragment newGame = InGameFragment.getInstance();
            Bundle bundle = new Bundle();
            bundle.putSerializable(ConstBundle.BUNDLE_USER, user);
            newGame.setArguments(bundle);

            getParentFragmentManager().beginTransaction()
                    .replace(R.id.game_fragment, newGame)
                    .commit();
        });

        // Profile
        profileButton.setOnClickListener(v -> {
            ProfileFragment profileFragment = new ProfileFragment();
            Bundle bundle = new Bundle();
            bundle.putSerializable(ConstBundle.BUNDLE_USER, user);
            profileFragment.setArguments(bundle);

            getParentFragmentManager().beginTransaction()
                    .replace(R.id.popup_fragment, profileFragment)
//                    .addToBackStack(null)
                    .commit();
        });

        // Scoreboard
        scoreBoardButton.setOnClickListener(v -> {
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.popup_fragment, new ScoreBoardFragment())
//                    .addToBackStack(null)
                    .commit();
        });

        // history
        historyButton.setOnClickListener(v -> {
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.popup_fragment, new HistoryFragment())
//                    .addToBackStack(null)
                    .commit();
        });

        // Setting
        settingButton.setOnClickListener(v -> {
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.popup_fragment, new SettingFragment())
//                    .addToBackStack(null)
                    .commit();
        });

//
        logOutButton.setOnClickListener(v -> {
            SharedPreferences prefs = requireActivity().getSharedPreferences(ConstPrefName.PREF_NAME_APP, Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            editor.remove(ConstPrefName.KEY_NAME_TOKEN);
            editor.apply();

            getParentFragmentManager().beginTransaction()
                    .replace(R.id.popup_fragment,new LoginFragment())
                    .commit();
        });


        // Exit
        exitButton.setOnClickListener(v -> requireActivity().finish());

    }

    public void getUser() {


        Log.d("MenuFragment", "getUser:" );
        if (!isAdded() ) {
            Log.e("MenuFragment", "Fragment not attached to a context. Cannot get user.");
            return; // Dừng lại nếu Fragment không hợp lệ
        }
        if(getContext() == null){
            Log.e("MenuFragment", "Context is null. Cannot get user.");
            return; // Dừng lại nếu Context không hợp lệ
        }
        ApiService api;
        SharedPreferences prefs;
        api = ApiClient.getApiService();
        prefs = requireActivity().getSharedPreferences(ConstPrefName.PREF_NAME_APP, Context.MODE_PRIVATE);
        String token = prefs.getString(ConstPrefName.KEY_NAME_TOKEN, null);
        if (token != null) {
            String bearer = "Bearer " + token;
            api.getProfile(bearer).enqueue(new Callback<UserResponse>() {
                @Override
                public void onResponse(Call<UserResponse> call, Response<UserResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Log.d("MenuFragment", "getUser: Success" );
                        user = response.body().getUser();
                    } else {
                        // token hết hạn hoặc invalid, tạo user mặc định
                        user =  new User();
                    }
                }
                @Override
                public void onFailure(Call<UserResponse> call, Throwable t) {
                    // lỗi mạng, tạo user mặc định
                }
            });
        } else {
            user = new User();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        getUser(); // Lúc này fragment đã được add
    }

    // Xoá instance khi fragment bị destroy
    @Override
    public void onDestroy() {
        super.onDestroy();
        instance = null;
    }
}
