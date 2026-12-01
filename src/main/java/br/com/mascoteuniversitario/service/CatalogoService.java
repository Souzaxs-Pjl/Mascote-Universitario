package br.com.mascoteuniversitario.service;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import br.com.mascoteuniversitario.model.*;
import br.com.mascoteuniversitario.repository.*;

@Service
public class CatalogoService {
 private final UniversidadeRepository universidades;
 private final ModalidadeRepository modalidades;
 private final CompeticaoRepository competicoes;
 private final OrganizacaoEsportivaRepository organizacoes;
 public CatalogoService(UniversidadeRepository universidades, ModalidadeRepository modalidades,
   CompeticaoRepository competicoes, OrganizacaoEsportivaRepository organizacoes) {
  this.universidades=universidades; this.modalidades=modalidades; this.competicoes=competicoes; this.organizacoes=organizacoes;
 }

 @Transactional(readOnly=true) public List<Map<String,Object>> listarUniversidades(){return universidades.findAll().stream().map(this::mapUni).toList();}
 @Transactional(readOnly=true) public List<Map<String,Object>> buscarUniversidades(String termo){return universidades.buscarPorNome(termo==null?\"\":termo.trim()).stream().map(this::mapUni).toList();}\n @Transactional(readOnly=true) public ResponseEntity<Map<String,Object>> universidade(Long id){return universidades.findById(id).map(x->ResponseEntity.ok(mapUni(x))).orElseGet(()->erro("Universidade não encontrada.",404));}
 @Transactional public ResponseEntity<Map<String,Object>> criarUniversidade(Map<String,Object>d){
  String nome=texto(d.get("nome"),150); if(nome==null)return erro("Nome obrigatório (máximo 150).",400);
  if(universidades.existsByNomeIgnoreCase(nome))return erro("Universidade já cadastrada.",409);
  Universidade u=new Universidade(); preencherUni(u,d,nome); return ResponseEntity.status(201).body(mapUni(universidades.save(u)));
 }
 @Transactional public ResponseEntity<Map<String,Object>> atualizarUniversidade(Long id,Map<String,Object>d){
  Optional<Universidade> op=universidades.findById(id); if(op.isEmpty())return erro("Universidade não encontrada.",404);
  String nome=texto(d.get("nome"),150); if(nome==null)return erro("Nome obrigatório (máximo 150).",400);
  if(!op.get().getNome().equalsIgnoreCase(nome)&&universidades.existsByNomeIgnoreCase(nome))return erro("Universidade já cadastrada.",409);
  preencherUni(op.get(),d,nome); return ResponseEntity.ok(mapUni(universidades.save(op.get())));
 }
 @Transactional public ResponseEntity<Void> excluirUniversidade(Long id){return excluir(universidades,id);}

 @Transactional(readOnly=true) public List<Map<String,Object>> listarModalidades(){return modalidades.findAll().stream().map(this::mapMod).toList();}
 @Transactional(readOnly=true) public ResponseEntity<Map<String,Object>> modalidade(Long id){return modalidades.findById(id).map(x->ResponseEntity.ok(mapMod(x))).orElseGet(()->erro("Modalidade não encontrada.",404));}
 @Transactional public ResponseEntity<Map<String,Object>> criarModalidade(Map<String,Object>d){
  String nome=texto(d.get("nome"),100); if(nome==null)return erro("Nome obrigatório (máximo 100).",400);
  if(modalidades.existsByNomeIgnoreCase(nome))return erro("Modalidade já cadastrada.",409);
  Modalidade m=new Modalidade();m.setNome(nome);m.setDescricao(texto(d.get("descricao"),500));
  return ResponseEntity.status(201).body(mapMod(modalidades.save(m)));
 }
 @Transactional public ResponseEntity<Map<String,Object>> atualizarModalidade(Long id,Map<String,Object>d){
  Optional<Modalidade> op=modalidades.findById(id);if(op.isEmpty())return erro("Modalidade não encontrada.",404);
  String nome=texto(d.get("nome"),100);if(nome==null)return erro("Nome obrigatório (máximo 100).",400);
  Modalidade m=op.get();if(!m.getNome().equalsIgnoreCase(nome)&&modalidades.existsByNomeIgnoreCase(nome))return erro("Modalidade já cadastrada.",409);
  m.setNome(nome);m.setDescricao(texto(d.get("descricao"),500));return ResponseEntity.ok(mapMod(modalidades.save(m)));
 }
 @Transactional public ResponseEntity<Void> excluirModalidade(Long id){return excluir(modalidades,id);}

 @Transactional(readOnly=true) public List<Map<String,Object>> listarCompeticoes(){return competicoes.findAll().stream().map(this::mapComp).toList();}
 @Transactional(readOnly=true) public ResponseEntity<Map<String,Object>> competicao(Long id){return competicoes.findById(id).map(x->ResponseEntity.ok(mapComp(x))).orElseGet(()->erro("Competição não encontrada.",404));}
 @Transactional(readOnly=true) public ResponseEntity<List<Map<String,Object>>> competicoesOrganizacao(Long id){
  if(!organizacoes.existsById(id))return ResponseEntity.notFound().build();
  return ResponseEntity.ok(competicoes.buscarPorOrganizacao(id).stream().map(this::mapComp).toList());
 }
 @Transactional(readOnly=true) public List<Map<String,Object>> buscarCompeticoes(String nome){return competicoes.findByNomeContainingIgnoreCase(nome==null?"":nome.trim()).stream().map(this::mapComp).toList();}
 @Transactional(readOnly=true) public ResponseEntity<List<Map<String,Object>>> competicoesPeriodo(String inicio,String fim){
  try{LocalDate a=LocalDate.parse(inicio),b=LocalDate.parse(fim);if(b.isBefore(a))return ResponseEntity.badRequest().build();
   return ResponseEntity.ok(competicoes.buscarPorPeriodo(a,b).stream().map(this::mapComp).toList());
  }catch(DateTimeParseException e){return ResponseEntity.badRequest().build();}
 }
 @Transactional public ResponseEntity<Map<String,Object>> criarCompeticao(Map<String,Object>d){
  Competicao c=new Competicao();ResponseEntity<Map<String,Object>> e=preencherComp(c,d);if(e!=null)return e;
  return ResponseEntity.status(201).body(mapComp(competicoes.save(c)));
 }
 @Transactional public ResponseEntity<Map<String,Object>> atualizarCompeticao(Long id,Map<String,Object>d){
  Optional<Competicao> op=competicoes.findById(id);if(op.isEmpty())return erro("Competição não encontrada.",404);
  ResponseEntity<Map<String,Object>> e=preencherComp(op.get(),d);if(e!=null)return e;
  return ResponseEntity.ok(mapComp(competicoes.save(op.get())));
 }
 @Transactional public ResponseEntity<Void> excluirCompeticao(Long id){return excluir(competicoes,id);}

 private ResponseEntity<Map<String,Object>> preencherComp(Competicao c,Map<String,Object>d){
  String nome=texto(d.get("nome"),150);if(nome==null)return erro("Nome obrigatório (máximo 150).",400);
  Long orgId;try{orgId=Long.valueOf(String.valueOf(d.get("organizacaoId")));}catch(Exception e){return erro("organizacaoId obrigatório e numérico.",400);}
  Optional<OrganizacaoEsportiva> org=organizacoes.findById(orgId);if(org.isEmpty())return erro("Organização esportiva não encontrada.",404);
  LocalDate ini=fdata(d.get("dataInicio")),fim=fdata(d.get("dataFim"));
  if((d.get("dataInicio")!=null&&ini==null)||(d.get("dataFim")!=null&&fim==null))return erro("Datas devem usar AAAA-MM-DD.",400);
  if(ini!=null&&fim!=null&&fim.isBefore(ini))return erro("Data final anterior à inicial.",400);
  c.setNome(nome);c.setEdicao(texto(d.get("edicao"),50));c.setDescricao(texto(d.get("descricao"),500));
  c.setDataInicio(ini);c.setDataFim(fim);c.setOrganizacao(org.get());return null;
 }
 private LocalDate fdata(Object o){if(o==null||o.toString().isBlank())return null;try{return LocalDate.parse(o.toString());}catch(Exception e){return null;}}
 private void preencherUni(Universidade u,Map<String,Object>d,String nome){u.setNome(nome);u.setSigla(texto(d.get("sigla"),20));u.setCidade(texto(d.get("cidade"),100));String s=texto(d.get("estado"),2);u.setEstado(s==null?null:s.toUpperCase());}
 private String texto(Object o,int max){if(o==null)return null;String s=o.toString().trim();return s.isEmpty()||s.length()>max?null:s;}
 private Map<String,Object> mapUni(Universidade u){Map<String,Object>m=new HashMap<>();m.put("id",u.getId());m.put("nome",u.getNome());m.put("sigla",u.getSigla());m.put("cidade",u.getCidade());m.put("estado",u.getEstado());return m;}
 private Map<String,Object> mapMod(Modalidade x){Map<String,Object>m=new HashMap<>();m.put("id",x.getId());m.put("nome",x.getNome());m.put("descricao",x.getDescricao());return m;}
 private Map<String,Object> mapComp(Competicao c){Map<String,Object>m=new HashMap<>();m.put("id",c.getId());m.put("nome",c.getNome());m.put("edicao",c.getEdicao());m.put("descricao",c.getDescricao());m.put("dataInicio",c.getDataInicio());m.put("dataFim",c.getDataFim());m.put("organizacaoId",c.getOrganizacao().getId());m.put("organizacaoNome",c.getOrganizacao().getNome());return m;}
 private <T> ResponseEntity<Void> excluir(org.springframework.data.jpa.repository.JpaRepository<T,Long> r,Long id){
  if(!r.existsById(id))return ResponseEntity.notFound().build();try{r.deleteById(id);r.flush();return ResponseEntity.noContent().build();}catch(DataIntegrityViolationException e){return ResponseEntity.status(409).build();}
 }
 private ResponseEntity<Map<String,Object>> erro(String msg,int status){return ResponseEntity.status(status).body(Map.of("erro",msg));}
}