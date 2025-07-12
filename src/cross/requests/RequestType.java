package cross.requests;

public enum RequestType {
	register,
	updateCredentials,
	login,
	logout,
	insertLimitOrder,
	insertMarketOrder,
	insertStopOrder,
	cancelOrder,
	getPriceHistory
}