package cross.comm.notifications;

import cross.comm.Message;

public abstract class Notification implements Message {
    protected NotificationType notification;

    public NotificationType getType() {
        return notification;
    }

    public abstract String getMessage();
}
