package es.obrafacil.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.obrafacil.dto.WorkRequest;
import es.obrafacil.dto.WorkResponse;
import es.obrafacil.exception.NotFoundException;
import es.obrafacil.model.Client;
import es.obrafacil.model.Work;
import es.obrafacil.model.WorkStatus;
import es.obrafacil.repository.WorkRepository;

/** Lógica de negocio de las obras. */
@Service
@Transactional(readOnly = true)
public class WorkService {

    private final WorkRepository workRepository;
    private final ClientService clientService;

    public WorkService(WorkRepository workRepository, ClientService clientService) {
        this.workRepository = workRepository;
        this.clientService = clientService;
    }

    /** Devuelve todas las obras o solo las del estado indicado (las más recientes primero). */
    public List<WorkResponse> findAll(WorkStatus status) {
        List<Work> works = status == null
                ? workRepository.findAllByOrderByIdDesc()
                : workRepository.findByStatusOrderByIdDesc(status);
        return works.stream().map(WorkResponse::from).toList();
    }

    public WorkResponse findById(Long id) {
        return WorkResponse.from(getWork(id));
    }

    @Transactional
    public WorkResponse create(WorkRequest request) {
        Client client = clientService.getClient(request.clientId());
        Work work = new Work(TextUtils.clean(request.title()), TextUtils.clean(request.description()),
                TextUtils.clean(request.address()), request.status(), request.startDate(), client);
        return WorkResponse.from(workRepository.save(work));
    }

    @Transactional
    public WorkResponse update(Long id, WorkRequest request) {
        Work work = getWork(id);
        Client client = clientService.getClient(request.clientId());
        work.update(TextUtils.clean(request.title()), TextUtils.clean(request.description()),
                TextUtils.clean(request.address()), request.status(), request.startDate(), client);
        return WorkResponse.from(work);
    }

    @Transactional
    public void delete(Long id) {
        workRepository.delete(getWork(id));
    }

    private Work getWork(Long id) {
        return workRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("No existe la obra con id " + id + "."));
    }
}
