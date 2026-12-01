package br.com.mascoteuniversitario.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.mascoteuniversitario.service.PartidaService;

@RestController
@RequestMapping("/api/partidas")
public class PartidaController {

    private final PartidaService partidaService;

    public PartidaController(PartidaService partidaService) {
        this.partidaService = partidaService;
    }

    @GetMapping
    public List<Map<String, Object>> listar() {
        return partidaService.listar();
    }

    @GetMapping("/competicao-modalidade/{competicaoModalidadeId}")
    public List<Map<String, Object>> listarPorCompeticaoModalidade(
            @PathVariable Long competicaoModalidadeId) {
        return partidaService.listarPorCompeticaoModalidade(competicaoModalidadeId);
    }

    @GetMapping("/classificacao/{competicaoModalidadeId}")
    public List<Map<String, Object>> classificacao(
            @PathVariable Long competicaoModalidadeId) {
        return partidaService.classificacao(competicaoModalidadeId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> buscarPorId(@PathVariable Long id) {
        return partidaService.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> cadastrar(
            @RequestBody Map<String, Object> dados) {
        return partidaService.cadastrar(dados);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> atualizar(
            @PathVariable Long id,
            @RequestBody Map<String, Object> dados) {
        return partidaService.atualizar(id, dados);
    }

    @PutMapping("/{id}/resultado")
    public ResponseEntity<Map<String, Object>> finalizar(
            @PathVariable Long id,
            @RequestBody Map<String, Object> dados) {
        return partidaService.finalizar(id, dados);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        return partidaService.excluir(id);
    }
}
