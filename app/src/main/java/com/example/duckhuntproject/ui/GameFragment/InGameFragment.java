package com.example.duckhuntproject.ui.GameFragment;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Point;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.os.Handler;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.duckhuntproject.CommonScripts.CommonMethod;
import com.example.duckhuntproject.CommonScripts.ConstBundle;
import com.example.duckhuntproject.CommonScripts.ConstGame;
import com.example.duckhuntproject.CommonScripts.ConstPrefName;
import com.example.duckhuntproject.Game.Duck;
import com.example.duckhuntproject.Game.Player;
import com.example.duckhuntproject.Manager.GameManager;
import com.example.duckhuntproject.Network.ApiClient;
import com.example.duckhuntproject.Network.ApiService;
import com.example.duckhuntproject.Sound.AudioManager;
import com.example.duckhuntproject.models.User;

import com.example.duckhuntproject.R;
import com.example.duckhuntproject.ui.popup.EndGameFragment;
import com.example.duckhuntproject.ui.popup.PauseGameFragment;
import com.example.duckhuntproject.ui.popup.SelectModeFragment;

import java.io.Serializable;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link InGameFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class InGameFragment extends Fragment {
    GameManager gameManager;
    Duck duck;
    User user;
    Handler handler = new Handler();
    Runnable duckRunnable;
    private static InGameFragment instance;

    SharedPreferences prefs;

    public static InGameFragment getInstance() {
        if(instance == null){
            instance = new InGameFragment();
        }
        return instance;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_in_game, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initData(view);

        SelectModeFragment selectModeFragment = new SelectModeFragment();
        getParentFragmentManager().beginTransaction()
                .replace(R.id.popup_fragment, selectModeFragment)
                .commit();
    }

    public void initGame(int mode) {
        View view = getView();
        ImageView duckImageView = view.findViewById(R.id.duckImageView);
        if(getArguments() != null){
            user = (User) getArguments().getSerializable(ConstBundle.BUNDLE_USER);
            if(user != null){
                gameManager.init(user, mode, duck);
                gameManager.startGame();
                initUI();
            }
        }
//        String token = prefs.getString(ConstPrefName.KEY_NAME_TOKEN, null);
//        if (token != null) {
//            String bearer = "Bearer " + token;
//            api.getProfile(bearer).enqueue(new Callback<UserResponse>() {
//                @Override
//                public void onResponse(Call<UserResponse> call, Response<UserResponse> response) {
//                    User user;
//                    if (response.isSuccessful() && response.body() != null) {
//                        user = response.body().getUser();
//                    } else {
//                        // token hết hạn hoặc invalid, tạo user mặc định
//                        user = new User();
//                    }
//                    gameManager.init(user, ConstGame.NORMAL_MODE, duck);
//                    gameManager.startGame();
//                    initUI();
//                }
//                @Override
//                public void onFailure(Call<UserResponse> call, Throwable t) {
//                    // lỗi mạng, tạo user mặc định
//                    gameManager.init(new User(), ConstGame.NORMAL_MODE, duck);
//                    gameManager.startGame();
//                    initUI();
//                }
//            });
//        } else {
//            // không có token, tạo user mặc định
//            gameManager.init(new User(), ConstGame.NORMAL_MODE, duck);
//            gameManager.startGame();
//            initUI();
//        }

        // bắt đầu di chuyển

        duckRunnable = new Runnable() {
            @Override
            public void run() {
                duck.move();
                handler.postDelayed(this, 16); // ~60fps
            }
        };
        handler.post(duckRunnable);
        addShootEvents(view, duckImageView);
        addPauseButtonEvent(view);
    }

    private void initData(View view){

        prefs = requireActivity().getSharedPreferences(ConstPrefName.PREF_NAME_APP, Context.MODE_PRIVATE);
        ImageView duckImageView = view.findViewById(R.id.duckImageView);
        duck = new Duck(duckImageView, getContext());
        gameManager = GameManager.getInstance();
    }

    private void initUI() {
        updateRoundTextViewUI();
        initStatusDucksUI();
    }

    private void updateRoundTextViewUI()
    {
        TextView roundTextView = getView().findViewById(R.id.roundTextView);
        roundTextView.setText(getString(R.string.text_round_in_game, gameManager.getRound()));
    }

    private void initStatusDucksUI()
    {
        ImageView [] statusDuckImageView = new ImageView[11];
        int level = gameManager.getMode();
        int maxDuck = gameManager.getMaxDuck();
        for (int i = 0; i < 10; i++) {
            String viewId = "statusDuckImageView" + (i + 1);
            int resID = getResources().getIdentifier(viewId, "id", getContext().getPackageName());
            statusDuckImageView[i] = getView().findViewById(resID);
            statusDuckImageView[i].setImageResource(R.drawable.duck_status_0);
            if(i + 1 > maxDuck)
                statusDuckImageView[i].setVisibility(View.GONE);
        }
        gameManager.setStatus(GameManager.STATUS_PLAYING);
    }
    private void addPauseButtonEvent(View view){
        Button pauseButton = view.findViewById(R.id.pauseButton);
        pauseButton.setOnClickListener(v -> {
            gameManager.pauseGame();
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.popup_fragment, new PauseGameFragment())
                    .commit();
        });
    }

    private void addShootEvents(View root, ImageView duckView) {
        ImageView cursorImageView = root.findViewById(R.id.cursorImageView);
        Point screenSize = CommonMethod.getScreenSize(requireContext());
        // Post a runnable to get the dimensions after the view has been laid out
        cursorImageView.post(() -> {
            root.setOnTouchListener((v, event) -> {
                if (event.getAction() != MotionEvent.ACTION_DOWN) {
                    return true; // Chỉ xử lý ACTION_DOWN
                }
                float x = event.getX();
                float y = event.getY();

                if(gameManager.getStatus() == GameManager.STATUS_PAUSE) return true;
                if(gameManager.getPlayer().isReloading) return true;
                if (y > screenSize.y * 0.7f) return true;

                float currentCursorWidthHalf = cursorImageView.getWidth() * 0.5f;
                float currentCursorHeightHalf = cursorImageView.getHeight() * 0.5f;

//                Log.d("InGameFragment", "Current Cursor width half: " + currentCursorWidthHalf);
//                Log.d("InGameFragment", "Current Cursor height half: " + currentCursorHeightHalf);
//                Log.d("InGameFragment", "Screen height: " + screenSize.y);
//                Log.d("InGameFragment", "Screen width: " + screenSize.x);
//                Log.d("InGameFragment", "Event x: " + x);
//                Log.d("InGameFragment", "Event y: " + y);
//                Log.d("InGameFragment", "Cursor x: " + cursorImageView.getX());
//                Log.d("InGameFragment", "Cursor y: " + cursorImageView.getY());
//                Log.d("InGameFragment", "Duck x: " + x + " + " + currentCursorWidthHalf);
//                Log.d("InGameFragment", "Duck y: " + y + " + " + currentCursorHeightHalf);

                // Cập nhật vị trí cursor
                cursorImageView.setX(x - currentCursorWidthHalf);
                cursorImageView.setY(y - currentCursorHeightHalf);

                // Hiển thị cursor
                cursorImageView.setVisibility(View.VISIBLE);
                // tọa độ con vịt
                float duckX = duckView.getX();
                float duckY = duckView.getY();
                float duckW = duckView.getWidth();
                float duckH = duckView.getHeight();

                // kiểm tra trúng vịt?
                boolean hit = x >= duckX && x <= duckX + duckW &&
                        y >= duckY && y <= duckY + duckH;
                int result;
                AudioManager.getInstance(getContext()).playSoundFX(R.raw.gunshot_sfx);
                if (hit) {
                    result = gameManager.shotCorrect();
//                    Toast.makeText(getContext(), "Hit!", Toast.LENGTH_SHORT).show();
                } else {
                    result = gameManager.shotWrong();
//                    Toast.makeText(getContext(), "Miss!", Toast.LENGTH_SHORT).show();
                }
                updateUI(result);

                checkEndGame();
                return true;
            });
        });
    }

    private void checkEndGame() {
        if(gameManager.getStatus() == GameManager.STATUS_END){
            Player player = gameManager.getPlayer();
            EndGameFragment endGameFragment = new EndGameFragment();

            AudioManager.getInstance(getContext()).bgManager.play(R.raw.game_over, false);

            Bundle bundle = new Bundle();
            bundle.putSerializable(ConstBundle.BUNDLE_PLAYER, player);
            endGameFragment.setArguments(bundle);

            getParentFragmentManager().beginTransaction()
                    .replace(R.id.popup_fragment, endGameFragment)
                    .addToBackStack(null)
                    .commit();
        }
    }

    private void updateUI(int result)
    {
        //UI
        /// UI RemainBullet
        /// UI DUCK
        /// UI score
        /// UI Round

        updateRoundTextViewUI();
        updateScoreTextViewUI();
        updateRemainBulletUI();
        updateStatusDucksUI(result);
    }
    private void updateRemainBulletUI() {
        int delay = 10;
        if(gameManager.getPlayer().isReloading)
            delay += ConstGame.TIME_SPAWN + 500;

        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                ImageView [] bulletImageView = new ImageView[3];
                int remainBullet = gameManager.getRemainBullet();
                for(int i = 0; i < 3; i++){
                    String viewId = "bullet" + (i+1) + "ImageView";
                    if (getContext() == null) return;
                    int resID = getResources().getIdentifier(viewId, "id", getContext().getPackageName());
                    if (getView() == null) return;
                    bulletImageView[i] = getView().findViewById(resID);
                    if (bulletImageView[i] == null) return;
                    bulletImageView[i].setVisibility(View.VISIBLE);
                    if((i+1) > remainBullet){
                        bulletImageView[i].setVisibility(View.GONE);
                    }
                }
            }
        }, delay);
    }
    private void updateScoreTextViewUI() {
        TextView scoreTextView = getView().findViewById(R.id.scoreTextView);
        scoreTextView.setText(String.valueOf(gameManager.getPlayer().getPlayerData().getScore()));
    }
    private void updateStatusDucksUI(int result) {
        if(result == GameManager.SHOT_RESULT_WRONG) return;
        if(gameManager.getStatus() == GameManager.STATUS_CHANGING_ROUND){
//            next round
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        initStatusDucksUI();
                    }
                }, ConstGame.TIME_RESET_UI_PER_ROUND); // 1000 milliseconds = 1 second
        }
        ImageView statusDuckImageView ;

        int maxDuck = gameManager.getMaxDuck();
        int remainDuck = gameManager.getRemainDuck();
        String viewId ;
        if(maxDuck == remainDuck){
            viewId = "statusDuckImageView" + maxDuck;
        }
        else{
            viewId = "statusDuckImageView" + (maxDuck - remainDuck);
        }

        int resID = getResources().getIdentifier(viewId, "id", getContext().getPackageName());
        statusDuckImageView = getView().findViewById(resID);
        int [] RES_ID_STATUS0_DUCK_IMAGE = new int[]{
                R.drawable.duck_status_0,
                R.drawable.duck_status_1,
                R.drawable.duck_status_2,
        };
        statusDuckImageView.setImageResource(RES_ID_STATUS0_DUCK_IMAGE[result]);

    }


    // Xoá instance khi fragment bị destroy
    @Override
    public void onDestroy() {
        super.onDestroy();
        instance = null;
    }

    public User getUser() {
        return user;
    }
}
