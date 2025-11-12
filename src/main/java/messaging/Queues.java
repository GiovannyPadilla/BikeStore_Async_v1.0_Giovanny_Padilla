package messaging;

public final class Queues {
    private Queues(){}
    public static final String ORDERS_Q = "orders.q";
    public static final String ORDERS_PAID_Q = "orders.paid.q";
    public static final String DLQ = "DLQ";           // DLQ estándar de Artemis
    public static final String RETRY_HEADER = "x-retry";
}
