package cross.requests;

import cross.Message;

public class Request implements Message {
	protected RequestType operation;
	
	public RequestType getRequestType() {
		return this.operation;
	}
}