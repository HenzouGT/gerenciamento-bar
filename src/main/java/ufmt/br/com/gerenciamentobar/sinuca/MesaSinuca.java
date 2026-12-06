/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ufmt.br.com.gerenciamentobar.sinuca;

import java.math.BigDecimal;

/**
 *
 * @author HenzouGT
 */
public class MesaSinuca {
    private Long id;
    private int numero;
    private BigDecimal valorHora;
    private StatusMesaSinuca status = StatusMesaSinuca.LIVRE;    
    
    public MesaSinuca(int numero, BigDecimal valorHora, StatusMesaSinuca status) {
        this.numero = validarNumero(numero);
        this.valorHora = validarValorHora(valorHora);
        this.status = validarStatus(status);
    }
    
    public void setId(Long id) {
        this.id = validarId(id);
    }

    public Long getId() {
        return id;
    }
    
    public void setNumero(int numero) {
        this.numero = validarNumero(numero);
    }
    
    public int getNumero() {
        return numero;
    }
    
    public StatusMesaSinuca getStatus() {
        return status;
    }
    
    public void setValorHora(BigDecimal valorHora) {
        this.valorHora = validarValorHora(valorHora);
    }
    
    public BigDecimal getValorHora() {
        return valorHora;
    }
    
    public void ocupar() {
        this.status = StatusMesaSinuca.OCUPADA;
    }
    
    public void liberar() {
        this.status = StatusMesaSinuca.LIVRE;
    }
    
    public void colocarEmManutencao() {
        this.status = StatusMesaSinuca.MANUTENCAO;
    }
    
    public boolean isDisponivel() {
        return status == StatusMesaSinuca.LIVRE;
    }
    
    private Long validarId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                "O ID da mesa de sinuca é inválida."
            );
        }
        
        return id;
    }
    
    private int validarNumero(int numero) {
        if (numero <= 0) {
            throw new IllegalArgumentException(
                "O número da mesa de sinuca é inválido."
            );
        }
        
        return numero;
    }
    
    private BigDecimal validarValorHora(BigDecimal valorHora) {
        if (valorHora == null || valorHora.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "Valor hora deve ser maior que zero."
            );
        }
        
        return valorHora;
    }
    
    private StatusMesaSinuca validarStatus(StatusMesaSinuca status) {
        if (status == null) {
            throw new IllegalArgumentException(
                "O status da mesa de sinuca é inválido."
            );
        }
        
        return status;
    }
}

