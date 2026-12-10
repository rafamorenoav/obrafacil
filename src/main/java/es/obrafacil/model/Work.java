package es.obrafacil.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Obra o reforma. Cada obra pertenece obligatoriamente a un cliente.
 * La validación de los datos de entrada se hace en {@link es.obrafacil.dto.WorkRequest}.
 */
@Entity
@Table(name = "works")
public class Work {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    private String description;

    private String address;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "varchar(20)")
    private WorkStatus status = WorkStatus.PENDIENTE;

    private LocalDate startDate;

    @ManyToOne(optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    protected Work() {
        // Constructor vacío requerido por JPA
    }

    public Work(String title, String description, String address,
                WorkStatus status, LocalDate startDate, Client client) {
        update(title, description, address, status, startDate, client);
    }

    /** Actualiza todos los datos editables de la obra. */
    public void update(String title, String description, String address,
                       WorkStatus status, LocalDate startDate, Client client) {
        this.title = title;
        this.description = description;
        this.address = address;
        this.status = status != null ? status : WorkStatus.PENDIENTE;
        this.startDate = startDate;
        this.client = client;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getAddress() {
        return address;
    }

    public WorkStatus getStatus() {
        return status;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public Client getClient() {
        return client;
    }
}
