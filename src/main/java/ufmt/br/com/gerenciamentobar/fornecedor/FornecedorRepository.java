/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package ufmt.br.com.gerenciamentobar.fornecedor;

import java.util.List;
import java.util.Optional;

/**
 *
 * @author HenzouGT
 */
public interface FornecedorRepository {
    Fornecedor salvar(Fornecedor fornecedor);

    boolean existePorCnpj(String cnpj);

    List<Fornecedor> buscarTodos();

    Optional<Fornecedor> buscarPorId(Long id);

    Fornecedor editar(Long id, Fornecedor fornecedor);

    void excluir(Long id);

    void desativar(Long id);

    void ativar(Long id);
}
