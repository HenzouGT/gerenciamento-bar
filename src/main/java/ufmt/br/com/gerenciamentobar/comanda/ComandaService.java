/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package ufmt.br.com.gerenciamentobar.comanda;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import ufmt.br.com.gerenciamentobar.comanda.dto.CriarComandaDTO;
import ufmt.br.com.gerenciamentobar.comanda.dto.EditarComandaDTO;
import ufmt.br.com.gerenciamentobar.comanda.dto.ResumoComandaDTO;

/**
 *
 * @author HenzouGT
 */
public interface ComandaService {
    public void iniciarComanda(CriarComandaDTO dados);
    
    public void editarComanda(Long id, EditarComandaDTO dados);
    
    public void cancelarComanda(Long id);
    
    public BigDecimal fecharComanda(Long id);
    
    public List<ResumoComandaDTO> buscarTodos();
    
    public Optional<ResumoComandaDTO> buscarPorId(Long id);
    
    public void adicionarProduto(
        Long comandaId,
        Long produtoId,
        int quantidade
    );
    
    public void removerProduto(
        Long comandaId,
        Long produtoId,
        int quantidade
    );        
}
