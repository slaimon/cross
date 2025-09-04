package cross.comm.requests;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

public class PriceHistoryRequest extends Request {
    private static DateTimeFormatter format =
        DateTimeFormatter.ofPattern("MM-yyyy");
     
    class PriceHistoryParams extends RequestParams {
        public String month;
        public PriceHistoryParams(String month) {
            this.month = month;
        }
    }
    PriceHistoryParams values;

    public PriceHistoryRequest(String month) {
        this.operation = RequestType.getPriceHistory;
        this.values = new PriceHistoryParams(month);
    }

    public PriceHistoryRequest(YearMonth month) {
        String monthString = month.format(format);
        this.operation = RequestType.getPriceHistory;
        this.values = new PriceHistoryParams(monthString);
    }

    public YearMonth getMonth() {
        return YearMonth.parse(this.values.month, format);
    }
}
