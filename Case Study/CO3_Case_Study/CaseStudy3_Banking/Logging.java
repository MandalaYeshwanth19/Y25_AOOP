package CaseStudy3_Banking;

import java.util.Objects;

record Logging(Gateway next) implements Gateway {
    Logging {
        Objects.requireNonNull(next, "next");
    }
    public boolean pay(String id,long c){
        Objects.requireNonNull(id, "id");
        boolean ok=next.pay(id,c);
        System.out.println(id+": "+ok); return ok;
    }
}
