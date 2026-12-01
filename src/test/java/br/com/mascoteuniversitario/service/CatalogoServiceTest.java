package br.com.mascoteuniversitario.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import br.com.mascoteuniversitario.model.OrganizacaoEsportiva;
import br.com.mascoteuniversitario.repository.*;

class CatalogoServiceTest {
 private final UniversidadeRepository universidades=mock(UniversidadeRepository.class);
 private final ModalidadeRepository modalidades=mock(ModalidadeRepository.class);
 private final CompeticaoRepository competicoes=mock(CompeticaoRepository.class);
 private final OrganizacaoEsportivaRepository organizacoes=mock(OrganizacaoEsportivaRepository.class);
 private final CatalogoService service=new CatalogoService(universidades,modalidades,competicoes,organizacoes);

 @Test void impedeUniversidadeDuplicada(){
  when(universidades.existsByNomeIgnoreCase("IFSP")).thenReturn(true);
  var resposta=service.criarUniversidade(Map.of("nome","IFSP"));
  assertEquals(HttpStatus.CONFLICT,resposta.getStatusCode());
  verify(universidades,never()).save(any());
 }

 @Test void impedeModalidadeDuplicada(){
  when(modalidades.existsByNomeIgnoreCase("Futsal")).thenReturn(true);
  var resposta=service.criarModalidade(Map.of("nome","Futsal"));
  assertEquals(HttpStatus.CONFLICT,resposta.getStatusCode());
  verify(modalidades,never()).save(any());
 }

 @Test void exigeOrganizacaoExistenteAoCriarCompeticao(){
  when(organizacoes.findById(999L)).thenReturn(Optional.empty());
  var resposta=service.criarCompeticao(Map.of("nome","Copa","organizacaoId",999));
  assertEquals(HttpStatus.NOT_FOUND,resposta.getStatusCode());
  verify(competicoes,never()).save(any());
 }

 @Test void impedeDataFinalAnteriorAInicial(){
  when(organizacoes.findById(1L)).thenReturn(Optional.of(new OrganizacaoEsportiva()));
  var resposta=service.criarCompeticao(Map.of("nome","Copa","organizacaoId",1,
    "dataInicio","2027-11-30","dataFim","2027-03-01"));
  assertEquals(HttpStatus.BAD_REQUEST,resposta.getStatusCode());
  verify(competicoes,never()).save(any());
 }
}
