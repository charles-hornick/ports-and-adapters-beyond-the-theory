package be.charleshornick.supra.facade.rest.create;

import be.charleshornick.supra.lib.cqs.core.Bus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.MvcUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/characters")
final class CreateCharacterController {

    private final Bus bus;

    CreateCharacterController(final Bus bus) {
        this.bus = bus;
    }

    @PostMapping
    ResponseEntity<String> createCharacter(@RequestBody final CreateCharacterCommand command) {
        this.bus.executeCommand(command);

        return ResponseEntity.created(buildUri("/{name}", command.characterName())).build();
    }

    private static URI buildUri(final String path, final String characterName) {
        return MvcUriComponentsBuilder.fromController(CreateCharacterController.class)
                .path(path)
                .buildAndExpand(characterName)
                .toUri();
    }
}
