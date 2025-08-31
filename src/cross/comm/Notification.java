package cross.comm;

public abstract class Notification implements Message {
    protected String notification;

    public String getType() {
        return notification;
    }
}
