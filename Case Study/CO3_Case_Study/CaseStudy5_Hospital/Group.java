package CaseStudy5_Hospital;

import java.util.List;
import java.util.Objects;

record Group(List<Facility> children) implements Facility {
    Group {
        Objects.requireNonNull(children, "children");
        children = List.copyOf(children);
    }
    public int count(){return children.stream().mapToInt(Facility::count).sum();}
}
