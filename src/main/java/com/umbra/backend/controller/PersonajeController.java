
package com.umbra.backend.controller;

import com.umbra.backend.dto.PersonajeRequest;
import com.umbra.backend.dto.PersonajeResponse;
import com.umbra.backend.service.PersonajeService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/personajes")
public class PersonajeController {

    private final PersonajeService personajeService;

    public PersonajeController(PersonajeService personajeService) {
        this.personajeService = personajeService;
    }

    @GetMapping("/publicos")
    public List<PersonajeResponse> obtenerPublicos() {
        return personajeService.obtenerPublicosDTO();
    }
    @GetMapping("/mios")
    public List<PersonajeResponse> obtenerMisPersonajes(
            Authentication authentication) {

        return personajeService.obtenerMisPersonajes(
                authentication.getName()
        );
    }


    @PostMapping
    public ResponseEntity<PersonajeResponse> crearPersonaje(
            @Valid @RequestBody PersonajeRequest request,
            Authentication authentication) {

        PersonajeResponse personaje = personajeService.crearPersonaje(
                request,
                authentication.getName()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(personaje);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PersonajeResponse> actualizarPersonaje(
            @PathVariable Integer id,
            @Valid @RequestBody PersonajeRequest request,
            Authentication authentication) {

        PersonajeResponse personaje = personajeService.actualizarPersonaje(
                id,
                request,
                authentication.getName()
        );

        return ResponseEntity.ok(personaje);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarPersonaje(
            @PathVariable Integer id,
            Authentication authentication) {

        personajeService.eliminarPersonaje(
                id,
                authentication.getName()
        );

        return ResponseEntity.noContent().build();
    }


    @GetMapping("/{id}")
    public PersonajeResponse obtenerPorId(
            @PathVariable Integer id,
            Authentication authentication) {

        String email = authentication != null
                ? authentication.getName()
                : null;

        return personajeService.obtenerVisiblePorId(
                id,
                email
        );
    }

}
