package com.example.duckhuntproject.ui.popup;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TableLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.duckhuntproject.CommonScripts.ConstPrefName;
import com.example.duckhuntproject.Network.ApiClient;
import com.example.duckhuntproject.Network.ApiService;
import com.example.duckhuntproject.R;
import com.example.duckhuntproject.models.HistoryPlay;

import android.content.SharedPreferences;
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

import com.example.duckhuntproject.Network.ApiClient;
import com.example.duckhuntproject.Network.ApiService;
import com.example.duckhuntproject.R;
import com.example.duckhuntproject.models.HistoryPlay;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
/**
 * A simple {@link Fragment} subclass.
 * Use the {@link HistoryFragment#newInstance} factory method to
 * create an instance of this fragment.
 */

public class HistoryFragment extends PopupFragment {

    private TableLayout historyTable;
    private TextView numberPage;
    private Button prevButton, nextButton, exitButton;
    private ApiService api;
    private SharedPreferences prefs;
    private int page = 1;
    private static final int ROWS_PER_PAGE = 6;
    private List<HistoryPlay> fullList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_history, container, false);

        return view;
    }

    private void loadHistory(String username) {
        api.getUserHistory(username).enqueue(new Callback<List<HistoryPlay>>() {
            @Override
            public void onResponse(Call<List<HistoryPlay>> call, Response<List<HistoryPlay>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    fullList = response.body();
                    page = 1;
                    displayPage(page);
                } else {
                    Toast.makeText(getActivity(), "Không thể tải lịch sử", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<HistoryPlay>> call, Throwable t) {
                Toast.makeText(getActivity(), "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayPage(int pageNumber) {
        if (historyTable == null || fullList == null) return;

        int childCount = historyTable.getChildCount();
        for (int i = 1; i < childCount; i++) {
            TableRow row = (TableRow) historyTable.getChildAt(i);
            for (int j = 0; j < 4; j++) {
                ((TextView) row.getChildAt(j)).setText("");
            }
        }

        int startIndex = (pageNumber - 1) * ROWS_PER_PAGE;
        int endIndex = Math.min(startIndex + ROWS_PER_PAGE, fullList.size());

        SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault());
        SimpleDateFormat outputFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

        for (int i = startIndex; i < endIndex; i++) {
            HistoryPlay record = fullList.get(i);
            TableRow row = (TableRow) historyTable.getChildAt((i - startIndex) + 1);

            String formattedDate = "";
            try {
                formattedDate = outputFormat.format(Objects.requireNonNull(inputFormat.parse(String.valueOf(record.getCreatedAt()))));
            } catch (ParseException e) {
                formattedDate = String.valueOf(record.getCreatedAt());
            }

            ((TextView) row.getChildAt(0)).setText(formattedDate);
            ((TextView) row.getChildAt(1)).setText(String.valueOf(record.getScore()));
            ((TextView) row.getChildAt(2)).setText(record.getMode());
            ((TextView) row.getChildAt(3)).setText(String.valueOf(record.getRound()));
        }

        int totalPages = (int) Math.ceil((double) fullList.size() / ROWS_PER_PAGE);
        numberPage.setText(pageNumber + "/" + totalPages);
    }

    @Override
    protected void initData() {
        View view = getView();
        historyTable = view.findViewById(R.id.historyTable);
        numberPage = view.findViewById(R.id.numberPage);
        prevButton = view.findViewById(R.id.previousHistoryButton);
        nextButton = view.findViewById(R.id.nextHistoryButton);
        exitButton = view.findViewById(R.id.exitButton);

        api = ApiClient.getClient().create(ApiService.class);
        prefs = requireActivity().getSharedPreferences(ConstPrefName.PREF_NAME_APP, Context.MODE_PRIVATE); // KHỞI TẠO PREFS


    }

    @Override
    protected void addEvent(View view) {
        prevButton.setOnClickListener(v -> {
            if (page > 1) {
                page--;
                displayPage(page);
            }
        });

        nextButton.setOnClickListener(v -> {
            if (fullList != null && page * ROWS_PER_PAGE < fullList.size()) {
                page++;
                displayPage(page);
            }
        });

        exitButton.setOnClickListener(v -> deleteThis());
    }

    @Override
    protected void updateUI(View view) {
        String username = prefs.getString(ConstPrefName.KEY_USER_NAME, null);
        if (username != null) {
            loadHistory(username);
        } else {
            Toast.makeText(getActivity(), "No username found", Toast.LENGTH_SHORT).show();
        }
    }
}