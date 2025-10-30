package com.example.duckhuntproject.ui.popup;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentManager;

import com.example.duckhuntproject.Manager.GameManager;
import com.example.duckhuntproject.Network.ApiClient;
import com.example.duckhuntproject.Network.ApiService;
import com.example.duckhuntproject.R;
import com.example.duckhuntproject.models.ScoreRecord;
import com.example.duckhuntproject.ui.GameFragment.MenuFragment;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
//
public class ScoreBoardFragment extends PopupFragment {
    private ApiService api;
    private TableLayout historyTable;
    private Button easyBtn, normalBtn, hardBtn , exitBtn, previousBtn, nextBtn;
    private String currentMode = "Normal";

    private TextView pageTextView;

    int page = 1;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_scoreboard, container, false);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }

    private void loadScoreBoard(String mode, int numberPage) {
        currentMode = mode;
        setPage(numberPage);
        // Reset colors
        easyBtn.setTextColor(getResources().getColor(android.R.color.black));
        normalBtn.setTextColor(getResources().getColor(android.R.color.black));
        hardBtn.setTextColor(getResources().getColor(android.R.color.black));

        // Set current mode button color to red
        if (currentMode.equals("Easy")) {
            easyBtn.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
        } else if (currentMode.equals("Normal")) {
            normalBtn.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
        } else if (currentMode.equals("Hard")) {
            hardBtn.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
        }

        api.getScoreBoard(mode).enqueue(new Callback<List<ScoreRecord>>() {
            @Override
            public void onResponse(Call<List<ScoreRecord>> call, Response<List<ScoreRecord>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    displayScoreBoard(response.body());
                } else {
                    Toast.makeText(getActivity(), "Không thể tải dữ liệu", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<ScoreRecord>> call, Throwable t) {
                Toast.makeText(getActivity(), "Lỗi mạng: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayScoreBoard(List<ScoreRecord> list) {
        // Chỉ giữ hàng tiêu đề
        int childCount = historyTable.getChildCount();
        for (int i = 1; i < childCount; i++) {
            TableRow row = (TableRow) historyTable.getChildAt(i);
            for (int j = 0; j < 4; j++) {
                ((TextView) row.getChildAt(j)).setText("");
            }
        }

        int rowsPerPage = 6;
        int startIndex = (page - 1) * rowsPerPage;
        int endIndex = Math.min(startIndex + rowsPerPage, list.size());

        int maxRows = endIndex - startIndex;
        for (int i = 0; i < maxRows; i++) {
            ScoreRecord record = list.get(startIndex + i);
            TableRow row = (TableRow) historyTable.getChildAt(i + 1);
            ((TextView) row.getChildAt(0)).setText(String.valueOf(list.indexOf(record) + 1)); // rank
            ((TextView) row.getChildAt(1)).setText(record.getName());
            ((TextView) row.getChildAt(2)).setText(String.valueOf(record.getScore()));
            ((TextView) row.getChildAt(3)).setText(String.valueOf(record.getRound())); // round -> level
        }
    }

    @Override
    protected void initData() {
        View view = getView();
        api = ApiClient.getClient().create(ApiService.class);
        historyTable = view.findViewById(R.id.scoreBoardTable);
        easyBtn = view.findViewById(R.id.easyModeBtn);
        normalBtn = view.findViewById(R.id.normalModeBtn);
        hardBtn = view.findViewById(R.id.hardModeBtn);

        exitBtn = view.findViewById(R.id.exitButton);
        previousBtn = view.findViewById(R.id.previousTableButton);
        nextBtn = view.findViewById(R.id.nextTableButton);

        pageTextView = view.findViewById(R.id.numberPageTextView);
    }

    @Override
    protected void addEvent(View view) {
        // Gán sự kiện chuyển mode
        easyBtn.setOnClickListener(v -> loadScoreBoard("Easy", 1));
        normalBtn.setOnClickListener(v -> loadScoreBoard("Normal" , 1));
        hardBtn.setOnClickListener(v -> loadScoreBoard("Hard", 1));

        exitBtn.setOnClickListener(v -> {
            deleteThis();
            MenuFragment menuFragment = MenuFragment.getInstance();
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.game_fragment, menuFragment)
                    .commit();
        });
        nextBtn.setOnClickListener(v -> {
            if(page < 10){
                setPage(page + 1);
            }

            loadScoreBoard(currentMode, page);
        });
        previousBtn.setOnClickListener(v -> {
            if(page > 1){
                setPage(page - 1);
            }

            loadScoreBoard(currentMode , page);
        });
    }

    @Override
    protected void updateUI(View view) {
        // Mặc định load Normal
        loadScoreBoard("Normal" ,1 );
        setPage(1);
    }

    private void setPage(int page) {
        this.page = page;
        updatePageTextView();
    }


    private void updatePageTextView() {
        pageTextView.setText(String.valueOf(page));
    }
}
