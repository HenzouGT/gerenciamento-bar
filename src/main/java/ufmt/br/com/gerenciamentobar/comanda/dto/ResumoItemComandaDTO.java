/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Record.java to edit this template
 */
package ufmt.br.com.gerenciamentobar.comanda.dto;

import java.math.BigDecimal;

/**
 *
 * @author HenzouGT
 */
public record ResumoItemComandaDTO(
    Long produtoId,
    String nomeProduto,
    int quantidade,
    BigDecimal precoUnitario,
    BigDecimal subtotal
) {
}