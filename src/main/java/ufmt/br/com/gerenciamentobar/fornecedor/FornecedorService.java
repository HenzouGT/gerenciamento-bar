/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package ufmt.br.com.gerenciamentobar.fornecedor;

import java.util.List;
import java.util.Optional;
import ufmt.br.com.gerenciamentobar.fornecedor.dto.CriarFornecedorDTO;
import ufmt.br.com.gerenciamentobar.fornecedor.dto.EditarFornecedorDTO;
import ufmt.br.com.gerenciamentobar.fornecedor.dto.ResumoFornecedorDTO;

/**
 *
 * @author HenzouGT
 */
public interface FornecedorService {
    public void criar(CriarFornecedorDTO dados);

    public List<ResumoFornecedorDTO> buscarTodos();

    public Optional<ResumoFornecedorDTO> buscarPorId(Long id);

    public void editar(Long id, EditarFornecedorDTO dados);

    public void excluir(Long id);

    public void desativar(Long id);

    public void ativar(Long id);
}
