package cross.comm.requests;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

public class PriceHistoryRequest extends Request {
    class PriceHistoryParams extends RequestParams {
        public String month; // MMYYYY
        public PriceHistoryParams(String month) {
            this.month = month;
        }
    }
    PriceHistoryParams values;

    public PriceHistoryRequest(String month) {
        this.operation = RequestType.getPriceHistory;
        this.values = new PriceHistoryParams(month);
    }

    public YearMonth getMonth() {
        return YearMonth.parse(
            this.values.month,
            DateTimeFormatter.ofPattern("MMYYYY"));
    }
}
