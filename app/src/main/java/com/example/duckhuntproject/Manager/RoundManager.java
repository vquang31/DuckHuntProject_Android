package com.example.duckhuntproject.Manager;

public class RoundManager {

    private int round = 0 ;

    public int getRound() {
        return round;
    }
    public void setRound(int round){
        this.round = round;
    }
    public void increaseRound(){
        this.round++;
    }
    public void resetRound(){
        this.round = 0;
    }



}
