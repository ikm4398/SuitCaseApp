package np.com.indrakumarmehta.suitcaseapp.dbModel;

public class UserValidationDbModel {
    public int userAuthId;
    public String UserFirstName;
    public String UserLastName;
    public String dbmUserEmail;
    String password;
    byte[] profileImage;

    public byte[] getProfileImage() {
        return profileImage;
    }

    public void setProfileImage(byte[] profileImage) {
        this.profileImage = profileImage;
    }

    public int getUserAuthId() {
        return userAuthId;
    }

    public void setUserAuthId(int userAuthId) {
        this.userAuthId = userAuthId;
    }

    public String getUserFirstName() {
        return UserFirstName;
    }

    public void setUserFirstName(String userFirstName) {
        this.UserFirstName = userFirstName;
    }

    public String getUserLastName() {
        return UserLastName;
    }

    public void setUserLastName(String userLastName) {
        this.UserLastName = userLastName;
    }

    public String getDbmUserEmail() {
        return dbmUserEmail;
    }

    public void setDbmUserEmail(String dbmUserEmail) {
        this.dbmUserEmail = dbmUserEmail;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
