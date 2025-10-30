package com.example.duckhuntproject.Game;

import com.example.duckhuntproject.CommonScripts.ConstGame;
import com.example.duckhuntproject.Manager.GameManager;
import com.example.duckhuntproject.models.User;


public class PlayerData {
    private int score = 0 ;
    private int maxBullet = ConstGame.BULLET_PER_DUCK;
    private int remainBullet;

    private int mode ;
    private int remainTryInRound = ConstGame.ROUND_TRY_COUNT_EASY_MODE;

    public PlayerData(int mode){
        remainBullet = maxBullet;
        this.mode = mode;
        updateRemainTryInRound();
    }

    private void updateRemainTryInRound() {
        switch (GameManager.getInstance().getMode()) {
            case ConstGame.EASY_MODE:
                remainTryInRound = ConstGame.ROUND_TRY_COUNT_EASY_MODE;
                break;
            case ConstGame.NORMAL_MODE:
                remainTryInRound = ConstGame.ROUND_TRY_COUNT_NORMAL_MODE;
                break;
            case ConstGame.HARD_MODE:
                remainTryInRound = ConstGame.ROUND_TRY_COUNT_HARD_MODE;
                break;
        }
    }

    public int getRemainBullet() {
        return remainBullet;
    }

    public int getScore() {
        return score;
    }

    public void decreaseBullet() {
        remainBullet--;
        if(remainBullet == 0) remainTryInRound--;
    }

    public void increaseScore() {
        score += ConstGame.POINTS_PER_REMAIN_BULLET_PER_DUCK * remainBullet;
    }

    public int getRemainTryInRound() {
        return remainTryInRound;
    }

    public void resetRound() {
        updateRemainTryInRound();
    }

    public void reloadBullet(){
        remainBullet = maxBullet;
    }

}
