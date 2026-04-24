package sesson14_bai4.ptit_cntt1_it210_session14_bai4.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "status")
    private String status; // PENDING, PAID, EXPIRED

    @Column(name = "total_amount")
    private double totalAmount;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    // 🔥 QUAN TRỌNG NHẤT
    @Column(name = "expire_time")
    private LocalDateTime expireTime;
}