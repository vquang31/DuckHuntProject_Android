package com.example.duckhuntproject.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;

public class User implements Serializable {
    private String username;
    private String mail;
    private String phone;

    private String name ;
    private String address;
    private Date birthday;

    private ArrayList<HistoryPlay> historyPlayList = new ArrayList<>();



    public String getUsername() {
        return username;
    }

    public String getMail() {
        return mail;
    }

    public String getPhone() {
        return phone;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public Date getBirthday() {
        return birthday;
    }
}
