package es.obrafacil;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;

import es.obrafacil.repository.ClientRepository;
import es.obrafacil.repository.WorkRepository;

/**
 * Pruebas de la API REST con una base de datos H2 en memoria.
 * Comprueban las historias de usuario del incremento 1 (HU01-HU10).
 */
@SpringBootTest
@AutoConfigureMockMvc
class ObraFacilApiTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private WorkRepository workRepository;
    @Autowired
    private ClientRepository clientRepository;

    @BeforeEach
    void cleanDatabase() {
        workRepository.deleteAll();
        clientRepository.deleteAll();
    }

    private long createClient(String name, String email) throws Exception {
        String body = """
                {"name":"%s","email":"%s","phone":"600 123 123","address":"C/ Mayor 1"}
                """.formatted(name, email);
        String json = mvc.perform(post("/api/clients").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(json, "$.id")).longValue();
    }

    private long createWork(long clientId, String title, String status) throws Exception {
        String body = """
                {"title":"%s","clientId":%d,"status":"%s","startDate":"2026-12-01"}
                """.formatted(title, clientId, status);
        String json = mvc.perform(post("/api/works").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(json, "$.id")).longValue();
    }

    @Test
    void creaListaYModificaClientes() throws Exception {
        long id = createClient("Ana López", "ANA@Correo.es");

        mvc.perform(get("/api/clients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Ana López"))
                .andExpect(jsonPath("$[0].email").value("ana@correo.es"));

        mvc.perform(put("/api/clients/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Ana López García\",\"email\":\"ana@correo.es\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ana López García"))
                .andExpect(jsonPath("$.phone").doesNotExist());
    }

    @Test
    void rechazaClienteConDatosNoValidos() throws Exception {
        mvc.perform(post("/api/clients").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"email\":\"no-es-un-email\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").value("El nombre es obligatorio."))
                .andExpect(jsonPath("$.fieldErrors.email").value("El email no tiene un formato válido."));
    }

    @Test
    void rechazaEmailDuplicado() throws Exception {
        createClient("Ana", "ana@correo.es");
        mvc.perform(post("/api/clients").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Otra Ana\",\"email\":\"Ana@correo.es\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Ya existe un cliente con ese email."));
    }

    @Test
    void noBorraClienteConObrasPeroSiSinEllas() throws Exception {
        long clientId = createClient("Pedro", "pedro@correo.es");
        long workId = createWork(clientId, "Reforma de baño", "PENDIENTE");

        mvc.perform(delete("/api/clients/" + clientId))
                .andExpect(status().isConflict());

        mvc.perform(delete("/api/works/" + workId)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/clients/" + clientId)).andExpect(status().isNoContent());
        mvc.perform(get("/api/clients/" + clientId)).andExpect(status().isNotFound());
    }

    @Test
    void creaModificaYFiltraObrasPorEstado() throws Exception {
        long clientId = createClient("Lucía", "lucia@correo.es");
        long workId = createWork(clientId, "Pintar fachada", "PENDIENTE");
        createWork(clientId, "Cambiar ventanas", "FINALIZADA");

        mvc.perform(get("/api/works").param("status", "PENDIENTE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].clientName").value("Lucía"));

        mvc.perform(put("/api/works/" + workId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Pintar fachada\",\"clientId\":" + clientId + ",\"status\":\"EN_CURSO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("EN_CURSO"));

        mvc.perform(get("/api/works").param("status", "EN_CURSO"))
                .andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/works")).andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void rechazaObraSinClienteValidoOEstadoIncorrecto() throws Exception {
        mvc.perform(post("/api/works").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Obra\",\"clientId\":9999}"))
                .andExpect(status().isNotFound());

        mvc.perform(post("/api/works").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Obra\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.clientId").value("Selecciona un cliente."));

        mvc.perform(get("/api/works").param("status", "INVENTADO"))
                .andExpect(status().isBadRequest());
    }
}
