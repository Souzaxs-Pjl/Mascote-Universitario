package br.com.mascoteuniversitario.controller;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import br.com.mascoteuniversitario.service.CatalogoService;
@RestController
@RequestMapping("/api/modalidades")
public class ModalidadeController {
 private final CatalogoService service;
 public ModalidadeController(CatalogoService service){this.service=service;}
 
 @GetMapping public List<Map<String,Object>> listar(){return service.listarModalidades();}
 @GetMapping("/{id}") public ResponseEntity<Map<String,Object>> buscar(@PathVariable Long id){return service.modalidade(id);}
 @PostMapping public ResponseEntity<Map<String,Object>> criar(@RequestBody Map<String,Object>d){return service.criarModalidade(d);}
 @PutMapping("/{id}") public ResponseEntity<Map<String,Object>> atualizar(@PathVariable Long id,@RequestBody Map<String,Object>d){return service.atualizarModalidade(id,d);}
 @DeleteMapping("/{id}") public ResponseEntity<Void> excluir(@PathVariable Long id){return service.excluirModalidade(id);}

}