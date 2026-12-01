package br.com.mascoteuniversitario.controller;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import br.com.mascoteuniversitario.service.CatalogoService;
@RestController
@RequestMapping("/api/universidades")
public class UniversidadeController {
 private final CatalogoService service;
 public UniversidadeController(CatalogoService service){this.service=service;}
 
 @GetMapping public List<Map<String,Object>> listar(){return service.listarUniversidades();}
 @GetMapping("/buscar") public List<Map<String,Object>> buscarNome(@RequestParam(required=false) String nome){return service.buscarUniversidades(nome);}
 @GetMapping("/{id}") public ResponseEntity<Map<String,Object>> buscar(@PathVariable Long id){return service.universidade(id);}
 @PostMapping public ResponseEntity<Map<String,Object>> criar(@RequestBody Map<String,Object>d){return service.criarUniversidade(d);}
 @PutMapping("/{id}") public ResponseEntity<Map<String,Object>> atualizar(@PathVariable Long id,@RequestBody Map<String,Object>d){return service.atualizarUniversidade(id,d);}
 @DeleteMapping("/{id}") public ResponseEntity<Void> excluir(@PathVariable Long id){return service.excluirUniversidade(id);}

}