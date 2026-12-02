package CaseStudy3_Banking;

import java.util.Objects;

record Security(Gateway next,boolean allowed) implements Gateway {
    Security {
        Objects.requireNonNull(next, "next");
    }
    public boolean pay(String id,long c){
        Objects.requireNonNull(id, "id");
        return allowed && c>0 && next.pay(id,c);
    }
}
