/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ufmt.br.com.gerenciamentobar.comanda;

import ufmt.br.com.gerenciamentobar.produto.Produto;
import ufmt.br.com.gerenciamentobar.funcionario.Funcionario;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.Optional;

/**
 *
 * @author HenzouGT
 */
public class Comanda {
    private Long id;
    private LocalDateTime dataHoraAbertura;
    private LocalDateTime dataHoraFechamento;
    private StatusComanda status;
    private String nomeCliente;
    private Funcionario funcionarioResponsavel;
    private List<ItemComanda> itens = new ArrayList<>();
    
    public Comanda() {
    }
    
    public Comanda(
        LocalDateTime dataHoraAbertura,
        LocalDateTime dataHoraFechamento,
        StatusComanda status,
        String nomeCliente,
        Funcionario funcionarioResponsavel
    ) {
        this.dataHoraAbertura = dataHoraAbertura;
        this.dataHoraFechamento = dataHoraFechamento;
        this.status = status;
        this.nomeCliente = nomeCliente;
        this.funcionarioResponsavel = funcionarioResponsavel;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getId() {
        return id;
    }
    
    public void setNomeCliente(String nomeCliente) {
        this.nomeCliente = validarNomeCliente(nomeCliente);
    }
    
    public String getNomeCliente() {
        return nomeCliente;
    }
    
    public LocalDateTime getDataHoraAbertura() {
        return dataHoraAbertura;
    }
    
    public LocalDateTime getDataHoraFechamento() {
        return dataHoraFechamento;
    }
    
    public StatusComanda getStatus() {
        return status;
    }
    
    public void iniciarComanda(LocalDateTime dataHoraAbertura, String nomeCliente) {
        this.dataHoraAbertura = dataHoraAbertura;
        this.status = StatusComanda.ABERTA;
        this.nomeCliente = validarNomeCliente(nomeCliente);
    }
    
    public BigDecimal fecharComanda(LocalDateTime dataHoraFechamento) {
        if (status != StatusComanda.ABERTA) {
            throw new IllegalArgumentException(
                "Só é possível fechar comandas abertas."
            );
        }
        
        BigDecimal total = calcularTotal();
        this.dataHoraFechamento = dataHoraFechamento;
        this.status = StatusComanda.FECHADA;
        
        return total;
    }
    
    public void cancelarComanda(LocalDateTime dataHoraCancelamento) {
        if (status != StatusComanda.ABERTA) {
            throw new IllegalArgumentException(
                "Só é possível cancelar comandas abertas."
            );
        }
        
        for (ItemComanda item : itens) {
            item.getProduto().adicionarEstoque(item.getQuantidade());
        }
        
        this.dataHoraFechamento = dataHoraCancelamento;
        this.status = StatusComanda.CANCELADA;
    }

    public void setFuncionarioResponsavel(Funcionario funcionarioResponsavel) {
        this.funcionarioResponsavel = funcionarioResponsavel;
    }
    
    
    public Funcionario getFuncionarioResponsavel() {
        return funcionarioResponsavel;
    }

    public void adicionarItem(Produto produto, int quantidade) {
        if (status != StatusComanda.ABERTA) {
            throw new IllegalArgumentException(
                "Só é possível adicionar um item à comandas abertas."
            );
        }
        
        Optional<ItemComanda> itemExistente = itens
                .stream()
                .filter(i -> i.getProduto().equals(produto))
                .findFirst();
        
        produto.removerEstoque(quantidade);
        
        if (itemExistente.isPresent()) {
            itemExistente.get().adicionarQuantidade(quantidade);
            return;
        }        
        
        ItemComanda novoItem = new ItemComanda(produto, quantidade, this);
        itens.add(novoItem);        
    }
    
    public void removerItem(Produto produto, int quantidade) {
        if (status != StatusComanda.ABERTA) {
            throw new IllegalArgumentException(
                "Só é possível remover um item de comandas abertas."
            );
        }
        
        if (quantidade <= 0) {
            throw new IllegalArgumentException(
                "A quantidade deve ser maior que zero."
            );
        }
        
        ItemComanda item = itens
                .stream()
                .filter(i -> i.getProduto().equals(produto))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado na comanda."));
        
        if (quantidade >= item.getQuantidade()) {
            produto.adicionarEstoque(item.getQuantidade());
            itens.remove(item);
            return;
        }
        
        produto.adicionarEstoque(quantidade);
        item.removerQuantidade(quantidade);
    }
    
    public BigDecimal calcularTotal() {
        return itens.stream()
                .map(ItemComanda::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add); 
    }
    
    public List<ItemComanda> getItens() {
        return List.copyOf(itens);
    }
    
    void carregarItem(ItemComanda item) {
        itens.add(item);
    }
    
    private String validarNomeCliente(String nomeCliente) {
        if (nomeCliente == null || nomeCliente.isBlank()) {
            throw new IllegalArgumentException(
                "O nome do cliente é obrigatório."
            );
        }
        
        String nomeNormalizado = nomeCliente.trim();
        
        if (nomeNormalizado.length() > 150) {
            throw new IllegalArgumentException(
                "O nome do cliente deve possuir no máximo 150 caracteres."
            );
        }
        
        return nomeNormalizado;
    }
}
