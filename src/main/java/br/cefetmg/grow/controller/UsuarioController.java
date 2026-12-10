
package br.cefetmg.grow.controller;

import br.cefetmg.grow.dto.UsuarioRequestDTO;
import br.cefetmg.grow.dto.UsuarioResponseDTO;
import br.cefetmg.grow.service.UsuarioService;
import br.cefetmg.grow.service.EmailService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final EmailService emailService;

    @GetMapping
    public ResponseEntity<List<UsuarioResponseDTO>> listar() {
        return ResponseEntity.ok(usuarioService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> buscarPorId(
            @PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.buscarPorId(id));
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<UsuarioResponseDTO> buscarPorEmail(
            @PathVariable String email) {
        return ResponseEntity.ok(usuarioService.buscarPorEmail(email));
    }

    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> inserir(
            @Valid @RequestBody UsuarioRequestDTO dto) {

        UsuarioResponseDTO criado = usuarioService.inserir(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioRequestDTO dto) {

        return ResponseEntity.ok(usuarioService.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        usuarioService.excluir(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/fcm-token")
    public ResponseEntity<Void> atualizarFcmToken(
            @PathVariable Long id,
            @RequestParam String token) {

        usuarioService.atualizarFcmToken(id, token);

        return ResponseEntity.ok().build();
    }

    // Endpoint temporário para testar o envio de e-mail
    @PostMapping("/teste-email")
    public ResponseEntity<String> testarEmail(
            @RequestParam String email) {

        emailService.testarEmail(email);

        return ResponseEntity.ok(
                "Solicitação de teste realizada. Confira os logs do Render."
        );
    }
}
