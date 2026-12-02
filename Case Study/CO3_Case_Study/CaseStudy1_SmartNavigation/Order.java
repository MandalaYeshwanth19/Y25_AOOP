package CaseStudy1_SmartNavigation;

import java.util.Objects;

record Order(Point destination) {
    Order {
        Objects.requireNonNull(destination, "destination");
    }
}
