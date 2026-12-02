package CaseStudy5_Hospital;

import java.util.Objects;

@DomainService class MaintenanceService {
    private final AlertPort alerts;
    MaintenanceService(AlertPort a){alerts=Objects.requireNonNull(a, "alerts");}
    void request(Equipment e){
        Objects.requireNonNull(e, "equipment");
        e.maintenance();alerts.send("Maintenance");
    }
}
