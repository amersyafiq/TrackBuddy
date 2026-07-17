package com.example.trackbuddy.model;

import java.io.Serializable;

public class Friend implements Serializable {

    private int id;
    private String photoUri;
    private String name;
    private String gender;
    private String hpNo;
    private String email;
    private String address1;
    private String address2;
    private String address3;
    private String address4; // State

    public Friend() {
    }

    public Friend(int id, String photoUri, String name, String gender, String hpNo, String email,
                  String address1, String address2, String address3, String address4) {
        this.id = id;
        this.photoUri = photoUri;
        this.name = name;
        this.gender = gender;
        this.hpNo = hpNo;
        this.email = email;
        this.address1 = address1;
        this.address2 = address2;
        this.address3 = address3;
        this.address4 = address4;
    }

    // Getters
    public int getId() { return id; }
    public String getPhotoUri() { return photoUri; }
    public String getName() { return name; }
    public String getGender() { return gender; }
    public String getHpNo() { return hpNo; }
    public String getEmail() { return email; }
    public String getAddress1() { return address1; }
    public String getAddress2() { return address2; }
    public String getAddress3() { return address3; }
    public String getAddress4() { return address4; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setPhotoUri(String photoUri) { this.photoUri = photoUri; }
    public void setName(String name) { this.name = name; }
    public void setGender(String gender) { this.gender = gender; }
    public void setHpNo(String hpNo) { this.hpNo = hpNo; }
    public void setEmail(String email) { this.email = email; }
    public void setAddress1(String address1) { this.address1 = address1; }
    public void setAddress2(String address2) { this.address2 = address2; }
    public void setAddress3(String address3) { this.address3 = address3; }
    public void setAddress4(String address4) { this.address4 = address4; }

    /** Convenience: builds a single-line display address from the 4 address fields. */
    public String getFullAddress() {
        StringBuilder sb = new StringBuilder();
        String[] parts = {address1, address2, address3, address4};
        for (String part : parts) {
            if (part != null && !part.trim().isEmpty()) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(part.trim());
            }
        }
        return sb.length() > 0 ? sb.toString() : "No address on file";
    }

    /** Convenience: initials used for the avatar placeholder when there is no photo. */
    public String getInitials() {
        if (name == null || name.trim().isEmpty()) return "?";
        String[] words = name.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(2, words.length); i++) {
            if (!words[i].isEmpty()) sb.append(Character.toUpperCase(words[i].charAt(0)));
        }
        return sb.toString();
    }
}
