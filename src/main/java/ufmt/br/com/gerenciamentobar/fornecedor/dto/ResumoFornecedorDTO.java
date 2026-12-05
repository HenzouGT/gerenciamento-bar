/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Record.java to edit this template
 */
package ufmt.br.com.gerenciamentobar.fornecedor.dto;

/**
 *
 * @author HenzouGT
 */
public record ResumoFornecedorDTO(
    Long id,
    String nome,
    String cnpj,
    String telefone,
    String email,
    boolean ativo
) {
}
