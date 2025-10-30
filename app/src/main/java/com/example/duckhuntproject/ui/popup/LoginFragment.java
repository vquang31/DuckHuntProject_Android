package com.example.duckhuntproject.ui.popup;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;


import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.duckhuntproject.CommonScripts.ConstPrefName;
import com.example.duckhuntproject.Network.ApiClient;
import com.example.duckhuntproject.Network.ApiService;
import com.example.duckhuntproject.R;
import com.example.duckhuntproject.models.AuthRequest;
import com.example.duckhuntproject.models.UserResponse;
import com.example.duckhuntproject.ui.GameFragment.MenuFragment;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link LoginFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class LoginFragment extends PopupFragment {
    ApiService api;
    SharedPreferences prefs;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_login, container, false);
        return root;

    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

    }

    @Override
    protected void initData() {
        api = ApiClient.getApiService(); // KHỞI TẠO API
        prefs = requireActivity().getSharedPreferences(ConstPrefName.PREF_NAME_APP, Context.MODE_PRIVATE); // KHỞI TẠO PREFS
    }


    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (v.getId() == R.id.loginEditText) {
            menu.setHeaderTitle("Actions");
            menu.add(0, v.getId(), 0, "Copy");
            menu.add(0, v.getId(), 1, "Paste");
            menu.add(0, v.getId(), 2, "Clear");
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        // Lấy EditText
        EditText loginEditText = getView().findViewById(R.id.loginEditText);

        switch (item.getTitle().toString()) {
            case "Copy":
                String textToCopy = loginEditText.getText().toString();
                ClipboardManager clipboard = (ClipboardManager) requireActivity().getSystemService(Context.CLIPBOARD_SERVICE);
                ClipData clip = ClipData.newPlainText("label", textToCopy);
                clipboard.setPrimaryClip(clip);
                Toast.makeText(getActivity(), "Copied", Toast.LENGTH_SHORT).show();
                return true;

            case "Paste":
                ClipboardManager clipboardPaste = (ClipboardManager) requireActivity().getSystemService(Context.CLIPBOARD_SERVICE);
                if (clipboardPaste.hasPrimaryClip()) {
                    ClipData.Item pasteItem = clipboardPaste.getPrimaryClip().getItemAt(0);
                    loginEditText.append(pasteItem.getText());
                    Toast.makeText(getActivity(), "Pasted", Toast.LENGTH_SHORT).show();
                }
                return true;

            case "Clear":
                loginEditText.setText("");
                Toast.makeText(getActivity(), "Cleared", Toast.LENGTH_SHORT).show();
                return true;
        }
        return super.onContextItemSelected(item);
    }

    @Override
    protected void addEvent(View view){

        Button loginButton = view.findViewById(R.id.loginButton);
        Button registerButton = view.findViewById(R.id.registerButton);


        //
        EditText loginEditText = view.findViewById(R.id.loginEditText);
        registerForContextMenu(loginEditText);

        registerButton.setOnClickListener(v -> {
            // handle register
            // Redirect to the website: https://www.google.com/
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("http://10.0.2.2:3000/"));
            startActivity(intent);
        });



        loginButton.setOnClickListener(v -> {
            // handle login
            String username = ((EditText) view.findViewById(R.id.loginEditText)).getText().toString();
            String password = ((EditText) view.findViewById(R.id.editTextTextPassword)).getText().toString();
            doLogin(username, password);
            // check username and password
        });

    }
    private void doLogin(String username, String password) {
        AuthRequest body = new AuthRequest(username, password);
        api.login(body).enqueue(new Callback<UserResponse>() {
            @Override
            public void onResponse(Call<UserResponse> call, Response<UserResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    String token = response.body().getToken();
                    // lưu token vào SharedPreferences
                    prefs.edit().putString(ConstPrefName.KEY_NAME_TOKEN, token).apply();
                    prefs.edit().putString(ConstPrefName.KEY_USER_NAME, username).apply();
                    Toast.makeText(getActivity(), "Login Successful", Toast.LENGTH_SHORT).show();

                    // reload user data in MenuFragment
                    MenuFragment.getInstance().getUser();
                    deleteThis();
                } else {
                    // Login failed
                    Toast.makeText(getActivity(), "Invalid username or password", Toast.LENGTH_SHORT).show();
                    Log.e("API", "Login err: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<UserResponse> call, Throwable t) {
                Toast.makeText(getActivity(), "Network error", Toast.LENGTH_SHORT).show();
                Log.e("API", "onFailure", t);
            }
        });
    }

    @Override
    protected void updateUI(View view) {
        String token = prefs.getString(ConstPrefName.KEY_NAME_TOKEN, null);
//        String token = prefs.getString(ConstPrefName.KEY_NAME_TOKEN, null);
//        assert token != null;
//        Log.d("LoginFragment", token);
        if(token != null){
            deleteThis();
        }
    }


}