package CaseStudy5_Hospital;

import java.util.Objects;

record Logging(AlertPort next) implements AlertPort {
    Logging {
        Objects.requireNonNull(next, "next");
    }
    public void send(String text){
        System.out.println("Audit"); next.send(text);
    }
}
