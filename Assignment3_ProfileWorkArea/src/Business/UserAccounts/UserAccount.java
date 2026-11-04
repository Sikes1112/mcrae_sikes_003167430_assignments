/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Business.UserAccounts;

import Business.Profiles.Profile;
import java.time.LocalDateTime;

/**
 *
 * @author kal bugrara
 */
public class UserAccount {

    private Profile profile;
    private String username;
    private String password;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime lastLoginAt;
    private LocalDateTime lastUpdatedAt;

    public UserAccount(Profile profile, String un, String pw) {
        if (profile == null) {
            throw new IllegalArgumentException("Profile is required.");
        }
        username = requireValue(un, "Username");
        password = requireValue(pw, "Password");
        this.profile = profile;
        active = true;
        createdAt = LocalDateTime.now();
        lastUpdatedAt = createdAt;

    }

    public String getPersonId(){
        return profile.getPerson().getPersonId();
    }
    public String getUserLoginName(){
        return username;
    }

    public void setUserLoginName(String username) {
        String updatedUsername = requireValue(username, "Username");
        if (!this.username.equals(updatedUsername)) {
            this.username = updatedUsername;
            markUpdated();
        }
    }

    public void setPassword(String password) {
        String updatedPassword = requireValue(password, "Password");
        if (!this.password.equals(updatedPassword)) {
            this.password = updatedPassword;
            markUpdated();
        }
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        if (this.active != active) {
            this.active = active;
            markUpdated();
        }
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getLastLoginAt() {
        return lastLoginAt;
    }

    public LocalDateTime getLastUpdatedAt() {
        return lastUpdatedAt;
    }

        public boolean isMatch(String id){
        if(getPersonId().equals(id)) return true;
        return false;
    }
        public boolean IsValidUser(String un, String pw){
            return active && username.equalsIgnoreCase(un) && password.equals(pw);
        }

        public void recordLogin() {
            lastLoginAt = LocalDateTime.now();
        }
        public String getRole(){
            return profile.getRole();
        }

        public Profile getAssociatedPersonProfile(){
            return profile;
        }

        public void setAssociatedPersonProfile(Profile profile) {
            if (profile == null) {
                throw new IllegalArgumentException("Profile is required.");
            }
            if (this.profile != profile) {
                this.profile = profile;
                markUpdated();
            }
        }

        private void markUpdated() {
            lastUpdatedAt = LocalDateTime.now();
        }

        private String requireValue(String value, String fieldName) {
            if (value == null || value.trim().isEmpty()) {
                throw new IllegalArgumentException(
                        fieldName + " is required.");
            }
            return value.trim();
        }

    @Override
        public String toString(){

            return getUserLoginName();
        }

}

