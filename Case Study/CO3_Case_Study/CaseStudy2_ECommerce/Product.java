package CaseStudy2_ECommerce;

import java.util.Objects;

record Product(String name, long cents) {
    Product {
        Objects.requireNonNull(name, "name");
        if (name.isBlank()) {
            throw new IllegalArgumentException("Product name must not be blank");
        }
        if (cents < 0) {
            throw new IllegalArgumentException("Product price must not be negative");
        }
    }
}
