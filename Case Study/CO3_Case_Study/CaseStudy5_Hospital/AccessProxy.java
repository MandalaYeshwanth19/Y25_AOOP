package CaseStudy5_Hospital;

import java.util.Objects;

record AccessProxy(AlertPort next,boolean allowed) implements AlertPort {
    AccessProxy {
        Objects.requireNonNull(next, "next");
    }
    public void send(String text){
        if(!allowed) throw new SecurityException(); next.send(text);
    }
}
