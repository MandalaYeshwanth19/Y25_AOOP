package CaseStudy3_Banking;

import java.util.Objects;

record AdapterB(B api) implements Gateway {
    AdapterB {
        Objects.requireNonNull(api, "api");
    }
    public boolean pay(String id,long c){
        Objects.requireNonNull(id, "id");
        return api.transfer(c,id)==0;
    }
}
