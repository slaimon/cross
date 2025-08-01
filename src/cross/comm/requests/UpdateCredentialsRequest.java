package cross.comm.requests;

public class UpdateCredentialsRequest extends Request {
    class UpdateCredentialsParams extends RequestParams {
        public String username;
        public String old_password;
        public String new_password;
        public UpdateCredentialsParams(String username, String old_password, String new_password) {
            this.username = username;
            this.old_password = old_password;
            this.new_password = new_password;
        }
    }
    private UpdateCredentialsParams values;

    public UpdateCredentialsRequest(String username, String old_password, String new_password) {
        this.operation = RequestType.updateCredentials;
        this.values = new UpdateCredentialsParams(username, old_password, new_password);
    }

    public String getUsername() {
        return values.username;
    }

    public String getNewPassword() {
        return values.new_password;
    }

    public String getOldPassword() {
        return values.old_password;
    }
}
