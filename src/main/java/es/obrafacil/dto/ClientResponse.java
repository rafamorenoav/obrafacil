package es.obrafacil.dto;

import es.obrafacil.model.Client;

/** Datos de un cliente que devuelve la API. */
public record ClientResponse(Long id, String name, String email, String phone, String address) {

    public static ClientResponse from(Client client) {
        return new ClientResponse(client.getId(), client.getName(), client.getEmail(),
                client.getPhone(), client.getAddress());
    }
}
