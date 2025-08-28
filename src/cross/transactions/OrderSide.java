package cross.transactions;

public enum OrderSide {
    ask,
    bid;

    public static OrderSide fromString(String str) {
        String lower = str.toLowerCase();
        return switch (lower) {
            case "bid", "buy" -> OrderSide.bid;
            case "ask","sell" -> OrderSide.ask;
            default -> throw new IllegalArgumentException("Invalid OrderSide string");
        };
    }
}
