package CaseStudy3_Banking;

import java.util.Objects;

record AdapterA(A api) implements Gateway {
    AdapterA {
        Objects.requireNonNull(api, "api");
    }
    public boolean pay(String id,long c){
        Objects.requireNonNull(id, "id");
        return api.charge(id,c);
    }
}
