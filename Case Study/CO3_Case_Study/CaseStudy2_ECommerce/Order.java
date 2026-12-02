package CaseStudy2_ECommerce;

import java.util.Objects;

record Order(Product product, Payment payment,
             Discount discount, Delivery delivery) {
    Order {
        Objects.requireNonNull(product, "product");
        Objects.requireNonNull(payment, "payment");
        Objects.requireNonNull(discount, "discount");
        Objects.requireNonNull(delivery, "delivery");
    }
}
