package sesson14_bai4.ptit_cntt1_it210_session14_bai4.repository;


import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.hibernate.LockMode;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;
import sesson14_bai4.ptit_cntt1_it210_session14_bai4.model.Order;
import sesson14_bai4.ptit_cntt1_it210_session14_bai4.model.Product;
import sesson14_bai4.ptit_cntt1_it210_session14_bai4.model.Wallet;

import java.time.LocalDateTime;
import java.util.List;


@Repository
@RequiredArgsConstructor
@Transactional
public class PaymentRepositoryImpl implements IPaymentRepository {

    private final SessionFactory sessionFactory;

    // 1. Checkout -> giữ hàng 15 phút
    @Override
    public void checkout(Long productId, int quantity) {
        Session session = sessionFactory.getCurrentSession();

        Product product = session.get(
                Product.class,
                productId,
                LockMode.PESSIMISTIC_WRITE
        );

        if (product == null) {
            throw new RuntimeException("Sản phẩm không tồn tại");
        }

        if (product.getStock() < quantity) {
            throw new RuntimeException("Hết hàng");
        }

        // trừ kho
        product.setStock(product.getStock() - quantity);

        // tạo order tạm
        Order order = new Order();
        order.setProductId(productId);
        order.setQuantity(quantity);
        order.setStatus("PENDING");
        order.setExpireTime(LocalDateTime.now().plusMinutes(15));

        session.persist(order);
    }

    // 2. Thanh toán
    @Override
    public void pay(Long orderId) {
        Session session = sessionFactory.getCurrentSession();

        Order order = session.get(Order.class, orderId);

        if (order == null) {
            throw new RuntimeException("Order không tồn tại");
        }

        if (!"PENDING".equals(order.getStatus())) {
            throw new RuntimeException("Order không hợp lệ");
        }

        if (order.getExpireTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Đơn đã hết hạn");
        }

        order.setStatus("PAID");
    }

    // 3. Hủy đơn (manual)
    @Override
    public void cancelOrder(Long orderId) {
        Session session = sessionFactory.getCurrentSession();

        Order order = session.get(Order.class, orderId);

        if (order == null) {
            throw new RuntimeException("Đơn không tồn tại");
        }

        if (!"PENDING".equals(order.getStatus())) {
            throw new RuntimeException("Chỉ hủy được đơn PENDING");
        }

        Product product = session.get(
                Product.class,
                order.getProductId(),
                LockMode.PESSIMISTIC_WRITE
        );

        if (product != null) {
            product.setStock(product.getStock() + order.getQuantity());
        }

        order.setStatus("CANCELLED");
    }

    // 4. Job tự động hoàn kho
    @Override
    public void releaseExpiredOrders() {
        Session session = sessionFactory.getCurrentSession();

        List<Order> orders = session.createQuery(
                        "FROM Order WHERE status = 'PENDING' AND expireTime < :now",
                        Order.class
                ).setParameter("now", LocalDateTime.now())
                .getResultList();

        for (Order order : orders) {

            Product product = session.get(
                    Product.class,
                    order.getProductId(),
                    LockMode.PESSIMISTIC_WRITE
            );

            if (product != null) {
                product.setStock(product.getStock() + order.getQuantity());
            }

            order.setStatus("EXPIRED");
        }
    }
}