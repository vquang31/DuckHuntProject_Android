package com.example.duckhuntproject.CommonScripts;

import android.content.Context;
import android.graphics.Point;
import android.view.Display;
import android.view.WindowManager;

public class CommonMethod {
    public static Point getScreenSize(Context context) {
        Display display = ((WindowManager) context.getSystemService(Context.WINDOW_SERVICE)).getDefaultDisplay();
        Point size = new Point();
        display.getSize(size);
        return size;
    }
    public static String getModeName(int mode) {
        switch (mode) {
            case ConstGame.EASY_MODE:
                return "Easy";
            case ConstGame.NORMAL_MODE:
                return "Normal";
            case ConstGame.HARD_MODE:
                return "Hard";
            default:
                return "";
        }
    }
}
