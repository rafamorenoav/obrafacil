package es.obrafacil.service;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.obrafacil.dto.ClientRequest;
import es.obrafacil.dto.ClientResponse;
import es.obrafacil.exception.ConflictException;
import es.obrafacil.exception.NotFoundException;
import es.obrafacil.model.Client;
import es.obrafacil.repository.ClientRepository;
import es.obrafacil.repository.WorkRepository;

/** Lógica de negocio de los clientes. */
@Service
@Transactional(readOnly = true)
public class ClientService {

    private final ClientRepository clientRepository;
    private final WorkRepository workRepository;

    public ClientService(ClientRepository clientRepository, WorkRepository workRepository) {
        this.clientRepository = clientRepository;
        this.workRepository = workRepository;
    }

    public List<ClientResponse> findAll() {
        return clientRepository.findAllByOrderByNameAsc().stream()
                .map(ClientResponse::from)
                .toList();
    }

    public ClientResponse findById(Long id) {
        return ClientResponse.from(getClient(id));
    }

    @Transactional
    public ClientResponse create(ClientRequest request) {
        String email = normalizeEmail(request.email());
        if (clientRepository.existsByEmailIgnoreCase(email)) {
            throw duplicatedEmail();
        }
        Client client = new Client(TextUtils.clean(request.name()), email,
                TextUtils.clean(request.phone()), TextUtils.clean(request.address()));
        return ClientResponse.from(clientRepository.save(client));
    }

    @Transactional
    public ClientResponse update(Long id, ClientRequest request) {
        Client client = getClient(id);
        String email = normalizeEmail(request.email());
        if (clientRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw duplicatedEmail();
        }
        client.update(TextUtils.clean(request.name()), email,
                TextUtils.clean(request.phone()), TextUtils.clean(request.address()));
        return ClientResponse.from(client);
    }

    @Transactional
    public void delete(Long id) {
        Client client = getClient(id);
        long works = workRepository.countByClientId(id);
        if (works > 0) {
            throw new ConflictException("No se puede eliminar el cliente porque tiene "
                    + works + (works == 1 ? " obra asociada" : " obras asociadas")
                    + ". Elimina primero sus obras.");
        }
        clientRepository.delete(client);
    }

    /** Busca un cliente o lanza 404 si no existe. Lo usa también el servicio de obras. */
    Client getClient(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("No existe el cliente con id " + id + "."));
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static ConflictException duplicatedEmail() {
        return new ConflictException("Ya existe un cliente con ese email.");
    }
}
