package com.example.duckhuntproject.Manager;
import android.util.Log;

import androidx.core.util.Pair;

import com.example.duckhuntproject.CommonScripts.ConstGame;
import com.example.duckhuntproject.Game.Duck;
import com.example.duckhuntproject.Game.Player;
import com.example.duckhuntproject.R;
import com.example.duckhuntproject.Sound.AudioManager;
import com.example.duckhuntproject.models.User;

public class GameManager {

    public static Pair<Integer,Integer>[] gameModeConfig = new Pair[]{
            new Pair<Integer, Integer>(ConstGame.EASY_MODE, ConstGame.DUCK_PER_ROUND_EASY_MODE),
            new Pair<Integer, Integer>(ConstGame.NORMAL_MODE, ConstGame.DUCK_PER_ROUND_NORMAL_MODE),
            new Pair<Integer, Integer>(ConstGame.HARD_MODE, ConstGame.DUCK_PER_ROUND_HARD_MODE)
    };
    private static volatile GameManager instance;
    private Player player;

    private int maxDuck = 0;
    private Duck duck ;

    private int round = 0;
    private int status = 0;

    public static final int STATUS_NOT_PLAYING = 0;
    public static final int STATUS_PLAYING = 1;
    public static final int STATUS_END = 2;
    public static final int STATUS_PAUSE = 3;
    public static final int STATUS_CHANGING_ROUND =  10;




    public int getStatus() {
        return status;
    }

    public int getMaxDuck() {
        return maxDuck;
    }

    /// 0: chưa bắt đầu
    /// 1: đang chơi
    /// 2: kết thúc
    private int remainDuck = 5;
    private int mode = ConstGame.NORMAL_MODE;

    public static GameManager getInstance() {
        if (instance == null) {
            synchronized (GameManager.class) {
                if (instance == null) {
                    instance = new GameManager();
                }
            }
        }
        return instance;
    }
    private GameManager() {
        // log
        Log.d("MainActivity", "INIT!");
    }

    public void init(User user, int mode, Duck duck){
        player = new Player(user, mode);
        setMode(mode);
        this.duck = duck;
    }

    public int getMode() {
        return mode;
    }
    public void setMode(int mode) {
        this.mode = mode;
    }
    public void startGame(){
        resetGame();
        startRound();
        duck.spawn(1, mode);
    }
    public void resetGame(){

        round = 0;
        status = STATUS_NOT_PLAYING;
        for (Pair<Integer, Integer> config : gameModeConfig) {
            if (config.first == mode) {
                maxDuck = config.second;
            }
        }
        status = STATUS_PLAYING;
    }
    public void pauseGame(){
        status = STATUS_PAUSE;
    }

    public void resumeGame(){
        status = STATUS_PLAYING;
    }
    public void startRound()
    {
        AudioManager.getInstance(null).playSoundFX(R.raw.round_clear);
        status = STATUS_CHANGING_ROUND;
        round ++;
        remainDuck = maxDuck;
        player.resetRound();

        // UI round
        // UI Duck
    }

    private void endGame(){
        status = STATUS_END;
    }
    public final static int SHOT_RESULT_WRONG = 0;
    public final static int SHOT_RESULT_CORRECT = 1;
    public final static int SHOT_RESULT_MISS = 2;
    public int shotCorrect() {
        duck.die();
        player.shotCorrect();
        checkRemainDuckAndSpawn(duck);
        //  UpdateUI
        // UI Bullet
        // UI DUCK
        // UI score
        return SHOT_RESULT_CORRECT;

    }
    public int shotWrong(){
        player.shotWrong();

        if(player.getPlayerData().getRemainTryInRound() == 0){
            endGame();
            return SHOT_RESULT_MISS;
        }
        else if(player.getPlayerData().getRemainBullet() == 0)
        {
            duck.miss();
            player.reloadBullet();
            checkRemainDuckAndSpawn(duck);
            return SHOT_RESULT_MISS;
        }
        return SHOT_RESULT_WRONG;

//        UI
        // UI Bullet
        // UI DUCK
    }
    private void checkRemainDuckAndSpawn(Duck duck) {
        remainDuck -= 1;
        if (remainDuck == 0)
            startRound();
        duck.spawn(round, mode);
    }


    public int getRound() {
        return round;
    }

    public Player getPlayer() {
        return player;
    }

    public int getRemainBullet() {
        return player.getPlayerData().getRemainBullet();
    }

    public int getRemainDuck() {
        return remainDuck;
    }

    public void setStatus(int status) {
        this.status = status;
    }
}
