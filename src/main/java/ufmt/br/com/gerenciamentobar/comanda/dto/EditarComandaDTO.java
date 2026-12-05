/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Record.java to edit this template
 */
package ufmt.br.com.gerenciamentobar.comanda.dto;

/**
 *
 * @author HenzouGT
 */
public record EditarComandaDTO(
    String nomeCliente,
    Long funcionarioResponsavelId
) {
}
