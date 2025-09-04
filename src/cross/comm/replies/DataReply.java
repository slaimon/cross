package cross.comm.replies;

public abstract class DataReply implements Reply {
    protected boolean OK;

    public boolean getStatus() {
        return OK;
    }
}
