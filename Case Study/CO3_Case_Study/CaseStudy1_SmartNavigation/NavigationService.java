package CaseStudy1_SmartNavigation;

import java.util.Objects;

class NavigationService {
    private final LocationPort gps;
    private final RouteStore store;
    private final NotificationPort notice;
    NavigationService(LocationPort g, RouteStore s,
                      NotificationPort n) {
        gps=Objects.requireNonNull(g, "gps");
        store=Objects.requireNonNull(s, "store");
        notice=Objects.requireNonNull(n, "notice");
    }
    double navigate(Order order) {
        Objects.requireNonNull(order, "order");
        Point a=Objects.requireNonNull(gps.current(), "current location");
        Point b=order.destination();
        double d=Math.hypot((double)a.x()-b.x(), (double)a.y()-b.y());
        store.save(d); notice.send("Distance: "+d);
        return d;
    }
}
