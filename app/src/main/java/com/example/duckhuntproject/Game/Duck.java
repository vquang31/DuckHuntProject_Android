package com.example.duckhuntproject.Game;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.graphics.Point;
import android.util.Log;
import android.widget.ImageView;
import android.util.Pair;

import com.example.duckhuntproject.CommonScripts.CommonMethod;
import com.example.duckhuntproject.CommonScripts.ConstGame;
import com.example.duckhuntproject.Interface.IMoveable;
import com.example.duckhuntproject.R;

import java.util.Random;

public class Duck implements IMoveable {
    public Point velocity;
    public Point position;
    private boolean alive = true;

    public int status = 1;
    /// 0: miss
    /// 1: in screen
    ///
    private ImageView duckView; // liên kết tới UI
    private Context context;
    private Point screenSize;

//        R.drawable.duck_0  vector velocity -1, 1
//        R.drawable.duck_1  vector velocity 1,1
//        R.drawable.duck_2  vector velocity -1,-1
//        R.drawable.duck_3  vector velocity 1,-1
    public static final Pair<Point, Integer>[] DIRECTIONS_TO_IMAGE = new Pair[]{
            new Pair<>(new Point(-1, -1), R.drawable.duck_0), // tây bắc
            new Pair<>(new Point(1, -1), R.drawable.duck_1),  // đông bắc
            new Pair<>(new Point(-1, 1), R.drawable.duck_2),  // tây nam
            new Pair<>(new Point(1, 1), R.drawable.duck_3)   // đông nam
    };

    public Duck(ImageView duckView, Context context) {
        this.duckView = duckView;
        this.context = context;
        this.screenSize = CommonMethod.getScreenSize(context);
        this.velocity = new Point(0, 0); // tốc độ mặc định, hướng đông nam
        this.position = new Point(screenSize.x / 2, screenSize.y - duckView.getHeight() * 3 / 2);
    }

    // Cập nhật vị trí và di chuyển trên UI
    public void move() {

        if(alive && status == 1) updatePositionAndGraphic();
        // cập nhật vị trí
        position.x += velocity.x;
        position.y += velocity.y;

        // update UI trên main thread
        duckView.setX(position.x);
        duckView.setY(position.y);
    }


    // cập nhật hình ảnh dựa trên hướng di chuyển
    private void updatePositionAndGraphic() {
        for (Pair<Point, Integer> directionPair : DIRECTIONS_TO_IMAGE) {
            Point direction = directionPair.first;
            int imageRes = directionPair.second;

            if (Integer.signum(velocity.x) == direction.x && Integer.signum(velocity.y) == direction.y) {
                duckView.setImageResource(imageRes);
                break;
            }
        }
        // Kiểm tra va chạm với rìa màn hình
        if (position.x <= 0 || position.x + duckView.getWidth() >= screenSize.x) {
            velocity.x = -velocity.x; // Đảo ngược hướng x
        }
        if (position.y <= 0 || position.y + duckView.getHeight() >= screenSize.y) {
            velocity.y = -velocity.y; // Đảo ngược hướng y
        }
    }

    public void changeDirection() {
        // Đổi hướng ngẫu nhiên khi chạm vào màn hình
        velocity.x = -velocity.x; // Đảo ngược hướng x
        velocity.y = -velocity.y; // Đảo ngược hướng y
    }

    public ImageView getDuckView() {
        return duckView;
    }

    public void die(){
        alive = false;
        velocity.x = 0;
        velocity.y = 25;
        duckView.setImageResource(R.drawable.duck_die);
    }



    public void spawn(int round, int difficulty){
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                alive = true;
                status = 1;

                duckView.setImageResource(R.drawable.duck_0); // Reset to a default flying image
                Random random = new Random();

                Point tmpVelocity = new Point();               //       min -> max
                //        int randomNum = rand.nextInt(max – min + 1) + min;
                int speedBaseX = 15;
                int speedBaseY = 18;
                int speedRange = 8;

                tmpVelocity.x = random.nextInt(round + difficulty + speedRange) + speedBaseX;
                tmpVelocity.y = random.nextInt(round + difficulty + speedRange) + speedBaseY;

                int tmp = random.nextBoolean() ? -1 : 1;  // random hướng bay
                tmpVelocity.x *= tmp;

                position = new Point(random.nextInt(screenSize.x * 3 / 5) + screenSize.x / 5, screenSize.y * 7 / 10); // Start from bottom
                Log.d("Duck", "Spawned at (" + position.x + ", " + position.y + ")");
                velocity = tmpVelocity;
            }
        }, ConstGame.TIME_SPAWN); // 4000 milliseconds = 4 seconds
    }

    public void miss() {
        status = 0;
    }
}