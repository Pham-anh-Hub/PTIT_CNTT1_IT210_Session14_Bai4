package sesson14_bai4.ptit_cntt1_it210_session14_bai4.repository;

public interface IPaymentRepository {
//    public void processPayment(Long orderId, Long walletId, Double totalAmount);
// Thay thế bằng checkout


    void  cancelOrder(Long orderId);

    public void checkout(Long productId, int quantity);

    public void pay(Long orderId);
    public void releaseExpiredOrders();
}
