package com.labpro.controller;
import com.labpro.controller.components.Date;
import com.labpro.enumeration.*;
import com.labpro.interfaces.*;

public class Courier implements Identifiable<String> {
    private String username;
    private String fullName;
    private Date birthDate;
    private Gender gender;
    private String photo = "";
    private boolean isActive;
    private Date joinDate;

    public Courier() {
        this.username = "No username";
        this.fullName = "No fullName";
        this.birthDate = new Date();
        this.gender = Gender.Male;
        this.photo = "No photo";
        this.isActive = false;
        this.joinDate = new Date();
    }

    // Parameterized constructor
    public Courier(String un, String fn, Date bd, Gender g, String photo, boolean act, Date joinDate) {
        this.username = un;
        this.fullName = fn;
        this.birthDate = bd;
        this.gender = g;
        this.photo = photo;
        this.isActive = act;
        this.joinDate = joinDate;
    }

    // Getter
    public String getUsername() { return username; }
    public String getPrimaryKey() { return getUsername(); }
    public String getFullName() { return fullName; }
    public Date getBirthDate() { return birthDate; }
    public Gender getGender() { return gender; }
    public String getPhoto() { return photo; }
    public boolean isActive() { return isActive; }
    public Date getJoinDate() { return joinDate; }
    public String getStatus(){
        if(isActive){return "Aktif";}
        return "Tidak Aktif";
    }

    // Setters
    public void setUsername(String username) { this.username = username; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setBirthDate(Date birthDate) { this.birthDate = birthDate; }
    public void setGender(Gender gender) { this.gender = gender; }
    public void setPhoto(String photo) { this.photo = photo; }
    public void setActive(boolean active) { isActive = active; }
    public void setJoinDate(Date joinDate) { this.joinDate = joinDate; }

    // Print
    public void print(){
        System.out.println("=== Courier ===");
        System.out.println("Username: " + username);
        System.out.println("Fullname: " + fullName);
        System.out.print("Birth Date: ");
        birthDate.print();
        System.out.println("Gender: " + gender);
        System.out.println("Photo: " + photo);
        System.out.println("Is Active: " + isActive);
        System.out.print("Join Date: ");
        joinDate.print();
    }

    public boolean isDefault() {
        return "No username".equals(username) &&
                "No fullName".equals(fullName) &&
                birthDate != null && birthDate.isDefault() &&
                gender == Gender.Male &&
                "No photo".equals(photo) &&
                !isActive &&
                joinDate != null && joinDate.isDefault();
    }
}
