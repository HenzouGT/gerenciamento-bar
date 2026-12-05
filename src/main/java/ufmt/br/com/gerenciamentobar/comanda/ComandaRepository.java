/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package ufmt.br.com.gerenciamentobar.comanda;

import java.util.List;
import java.util.Optional;
import ufmt.br.com.gerenciamentobar.produto.Produto;

/**
 *
 * @author HenzouGT
 */
public interface ComandaRepository {
    Comanda criar(Comanda comanda);
    
    Comanda editar(Long id, Comanda comanda);
    
    void cancelar(Long id, Comanda comanda);
    
    void fechar(Long id, Comanda comanda);
    
    public List<Comanda> buscarTodos();
    
    public Optional<Comanda> buscarPorId(Long id);
    
    public void adicionarProduto(
        Long comandaId,
        ItemComanda item,
        Produto produto
    );
    
    public void removerProduto(
        Long comandaId,
        ItemComanda item,
        Produto produto
    );
    
}
