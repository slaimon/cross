package cross.comm.requests;

public enum RequestType {
	register,
	updateCredentials,
	login,
	logout,
	insertLimitOrder,
	insertMarketOrder,
	insertStopOrder,
	cancelOrder,
	getPriceHistory,
	priceAlert
}