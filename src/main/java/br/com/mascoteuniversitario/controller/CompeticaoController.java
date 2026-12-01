package br.com.mascoteuniversitario.controller;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import br.com.mascoteuniversitario.service.CatalogoService;
@RestController
@RequestMapping("/api/competicoes")
public class CompeticaoController {
 private final CatalogoService service;
 public CompeticaoController(CatalogoService service){this.service=service;}
 
 @GetMapping public List<Map<String,Object>> listar(){return service.listarCompeticoes();}
 @GetMapping("/{id}") public ResponseEntity<Map<String,Object>> buscar(@PathVariable Long id){return service.competicao(id);}
 @GetMapping("/organizacao/{organizacaoId}") public ResponseEntity<List<Map<String,Object>>> porOrganizacao(@PathVariable Long organizacaoId){return service.competicoesOrganizacao(organizacaoId);}
 @GetMapping("/buscar") public List<Map<String,Object>> buscarNome(@RequestParam(required=false) String nome){return service.buscarCompeticoes(nome);}
 @GetMapping("/periodo") public ResponseEntity<List<Map<String,Object>>> periodo(@RequestParam String inicio,@RequestParam String fim){return service.competicoesPeriodo(inicio,fim);}
 @PostMapping public ResponseEntity<Map<String,Object>> criar(@RequestBody Map<String,Object>d){return service.criarCompeticao(d);}
 @PutMapping("/{id}") public ResponseEntity<Map<String,Object>> atualizar(@PathVariable Long id,@RequestBody Map<String,Object>d){return service.atualizarCompeticao(id,d);}
 @DeleteMapping("/{id}") public ResponseEntity<Void> excluir(@PathVariable Long id){return service.excluirCompeticao(id);}

}