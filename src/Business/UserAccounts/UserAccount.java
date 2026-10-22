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
        username = un;
        password = pw;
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
        this.username = username;
        markUpdated();
    }

    public void setPassword(String password) {
        this.password = password;
        markUpdated();
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
        markUpdated();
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

        private void markUpdated() {
            lastUpdatedAt = LocalDateTime.now();
        }

    @Override
        public String toString(){

            return getUserLoginName();
        }

}

