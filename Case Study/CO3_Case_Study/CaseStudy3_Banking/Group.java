package CaseStudy3_Banking;

import java.util.List;
import java.util.Objects;

record Group(List<Account> children) implements Account {
    Group {
        Objects.requireNonNull(children, "children");
        children = List.copyOf(children);
    }
    public long balance(){
        return children.stream().mapToLong(Account::balance).sum();
    }
}
