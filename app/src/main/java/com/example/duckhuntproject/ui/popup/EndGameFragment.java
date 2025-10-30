package com.example.duckhuntproject.ui.popup;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.example.duckhuntproject.CommonScripts.CommonMethod;
import com.example.duckhuntproject.CommonScripts.ConstBundle;
import com.example.duckhuntproject.Game.Player;
import com.example.duckhuntproject.Game.PlayerData;
import com.example.duckhuntproject.Manager.GameManager;
import com.example.duckhuntproject.Network.ApiService;
import com.example.duckhuntproject.R;
import com.example.duckhuntproject.models.HistoryPlay;
import com.example.duckhuntproject.models.HistoryResponse;
import com.example.duckhuntproject.ui.GameFragment.InGameFragment;
import com.example.duckhuntproject.ui.GameFragment.MenuFragment;
import com.example.duckhuntproject.Network.ApiClient;



import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link EndGameFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class EndGameFragment extends PopupFragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_end_game, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sendHistoryToServer();
    }

    @Override
    protected void initData() {

    }

    @Override
    protected void updateUI(View view) {
        if (getArguments() != null) {
            Player player = (Player) getArguments().getSerializable(ConstBundle.BUNDLE_PLAYER);
            if (player != null) {
                PlayerData playerData = player.getPlayerData();

                TextView scoreTextView = view.findViewById(R.id.scoreEndGameTextView);
                scoreTextView.setText(getString(R.string.msg_score, playerData.getScore()));

            }
        }
    }

    @Override
    protected void addEvent(View view) {
//        // Nút Restart
//        Button restartButton = view.findViewById(R.id.restartGameButton);
//        restartButton.setOnClickListener(v -> {
//            InGameFragment.getInstance().onDestroy();
//            deleteThis();
//            InGameFragment newGame = InGameFragment.getInstance();
//
//            getParentFragmentManager().beginTransaction()
//                    .replace(R.id.game_fragment, newGame)
//                    .commit();
//        });

        // Nút ScoreBoard
        Button scoreBoardButton = view.findViewById(R.id.scoreBoardButton);
        scoreBoardButton.setOnClickListener(v -> {
            deleteThis();
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.popup_fragment, new ScoreBoardFragment())
                    .commit();
        });

        // Nút BackToMenu
        Button backToMenuButton = view.findViewById(R.id.backToMenuButton);
        backToMenuButton.setOnClickListener(v -> {
            deleteThis();
            MenuFragment menuFragment = MenuFragment.getInstance();
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.game_fragment, menuFragment)
                    .commit();

        });
    }


    private void sendHistoryToServer() {
        // Tạo object history
        Player player = (Player) getArguments().getSerializable(ConstBundle.BUNDLE_PLAYER);
        String username = player.getUser().getUsername();
        int score = player.getPlayerData().getScore();
        int round = GameManager.getInstance().getRound();
        String mode = CommonMethod.getModeName(GameManager.getInstance().getMode());

        HistoryPlay history = new HistoryPlay(username, score, mode, round);

        // Lấy ApiService (sử dụng ApiClient.getApiService())
        ApiService api = ApiClient.getApiService();

        Call<HistoryResponse> call = api.saveHistory(history);
        call.enqueue(new Callback<HistoryResponse>() {
            @Override
            public void onResponse(Call<HistoryResponse> call, Response<HistoryResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    String msg = response.body().getMessage();
                    Toast.makeText(getActivity(), "Saved: " + (msg != null ? msg : "OK"), Toast.LENGTH_SHORT).show();
                    // nếu cần, bạn có thể lấy response.body().getHistory() và cập nhật UI
                } else {
                    Toast.makeText(getActivity(), "Failed to save history: " + response.code(), Toast.LENGTH_SHORT).show();
                    try {
                        Log.e("API", "error body: " + response.errorBody().string());
                    } catch (Exception e) {
                        Log.e("API", "err reading errorBody", e);
                    }
                }
            }
            @Override
            public void onFailure(Call<HistoryResponse> call, Throwable t) {
                Toast.makeText(getActivity(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                Log.e("API", "saveHistory onFailure", t);
            }
        });
    }
}
