package cross.comm.requests;

import cross.comm.Message;

public class Request implements Message {
	protected RequestType operation;
	
	public RequestType getRequestType() {
		return this.operation;
	}
}