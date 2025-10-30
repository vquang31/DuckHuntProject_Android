package com.example.duckhuntproject.Game;

import com.example.duckhuntproject.CommonScripts.ConstGame;
import com.example.duckhuntproject.models.User;

import java.io.Serializable;

import java.util.Timer;
import java.util.TimerTask;
public class Player implements Serializable {

    private User user;
    private PlayerData playerData;

    public boolean isReloading = false;

    public Player(User user, int mode){
        this.user = user;
        initPlayerData(mode);
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
    public void shotWrong(){
        playerData.decreaseBullet();
    }

    public void initPlayerData(int mode){
        playerData = new PlayerData(mode);
    }

    public PlayerData getPlayerData() {
        return playerData;
    }

    public void shotCorrect() {
        playerData.increaseScore();
        this.reloadBullet();
    }

    public void resetRound() {
        reloadBullet();
        playerData.resetRound();
    }

    public void reloadBullet() {
        if(!isReloading){
            isReloading = true;
            new Timer().schedule(new TimerTask() {
                @Override
                public void run() {
                    playerData.reloadBullet();
                    isReloading = false;
                }
            }, ConstGame.TIME_SPAWN + 500);
        }
    }
}
