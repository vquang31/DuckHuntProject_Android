package com.example.duckhuntproject.ui.popup;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.duckhuntproject.R;

public abstract class PopupFragment extends Fragment {

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        View dimBackground = requireActivity().findViewById(R.id.dim_background);
        dimBackground.setVisibility(View.VISIBLE);
        init();
        addEvent(view);
        updateUI(view);
    }
    protected void deleteThis(){
        getParentFragmentManager().beginTransaction().remove(this).commit();
        hideDimBackground();
    }

    protected void hideDimBackground(){
        View dimBackground = requireActivity().findViewById(R.id.dim_background);
        dimBackground.setVisibility(View.GONE);
    }

    private void init(){
        initData();
    }

    protected abstract void initData();

    protected abstract void addEvent(View view);

    protected abstract void updateUI(View view);
}
