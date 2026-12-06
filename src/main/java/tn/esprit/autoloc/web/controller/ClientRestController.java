package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.service.IClientService;
import tn.esprit.autoloc.web.dto.AutoLocMapper;
import tn.esprit.autoloc.web.dto.ClientRequestDTO;
import tn.esprit.autoloc.web.dto.ClientResponseDTO;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/client")
@Tag(name = "Clients", description = "Gestion des clients")
public class ClientRestController {

    private final IClientService clientService;
    private final AutoLocMapper mapper;

    @GetMapping("/retrieve-all-clients")
    @Operation(summary = "Lister tous les clients")
    public List<ClientResponseDTO> getClients() {
        return clientService.retrieveAllClients().stream()
                .map(mapper::toDto)
                .toList();
    }

    @GetMapping("/retrieve-client/{client-id}")
    @Operation(summary = "Consulter un client par son identifiant")
    public ClientResponseDTO retrieveClient(@PathVariable("client-id") Long clientId) {
        return mapper.toDto(clientService.retrieveClient(clientId));
    }

    @PostMapping("/add-client")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Inscrire un nouveau client")
    public ClientResponseDTO addClient(@Valid @RequestBody ClientRequestDTO dto) {
        return mapper.toDto(clientService.addClient(mapper.toEntity(dto)));
    }

    @DeleteMapping("/remove-client/{client-id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un client")
    public void removeClient(@PathVariable("client-id") Long clientId) {
        clientService.removeClient(clientId);
    }

    @PutMapping("/modify-client/{client-id}")
    @Operation(summary = "Modifier le profil d'un client")
    public ClientResponseDTO modifyClient(@PathVariable("client-id") Long clientId,
                                          @Valid @RequestBody ClientRequestDTO dto) {
        Client client = mapper.toEntity(dto);
        client.setIdClient(clientId);
        return mapper.toDto(clientService.modifyClient(client));
    }
}
