/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ufmt.br.com.gerenciamentobar.comanda;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import ufmt.br.com.gerenciamentobar.comanda.dto.CriarComandaDTO;
import ufmt.br.com.gerenciamentobar.comanda.dto.EditarComandaDTO;
import ufmt.br.com.gerenciamentobar.comanda.dto.ResumoComandaDTO;
import ufmt.br.com.gerenciamentobar.comanda.dto.ResumoItemComandaDTO;
import ufmt.br.com.gerenciamentobar.exception.NotFoundException;
import ufmt.br.com.gerenciamentobar.funcionario.Funcionario;
import ufmt.br.com.gerenciamentobar.funcionario.FuncionarioRepository;
import ufmt.br.com.gerenciamentobar.produto.Produto;
import ufmt.br.com.gerenciamentobar.produto.ProdutoRepository;

/**
 *
 * @author HenzouGT
 */
public class ComandaServiceImpl implements ComandaService {
    private final ComandaRepository comandaRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final ProdutoRepository produtoRepository;
    
    public ComandaServiceImpl(
        ComandaRepository comandaRepository,
        FuncionarioRepository funcionarioRepository,
        ProdutoRepository produtoRepository
            
    ) {
        this.comandaRepository = comandaRepository;
        this.funcionarioRepository = funcionarioRepository;
        this.produtoRepository = produtoRepository;
    }
    
    @Override
    public void iniciarComanda(CriarComandaDTO dados) {
        if (dados == null) {
            throw new IllegalArgumentException(
                "Os dados da comanda são obrigatórios."
            );
        }
        
        validarFuncionarioId(dados.funcionarioResponsavelId());
        
        Funcionario funcionario = funcionarioRepository
            .buscarPorId(dados.funcionarioResponsavelId())
            .orElseThrow(() ->
                new NotFoundException(
                    "Funcionário não encontrado: "
                    + dados.funcionarioResponsavelId()
                )
            );
        
        if (!funcionario.isAtivo()) {
            throw new IllegalArgumentException(
                "O funcionário responsável está inativo."
            );
        }
        
        Comanda comanda = new Comanda();
        comanda.iniciarComanda(LocalDateTime.now(), dados.nomeCliente());
        comanda.setFuncionarioResponsavel(funcionario);
        
        comandaRepository.criar(comanda);
    }
    
    @Override
    public List<ResumoComandaDTO> buscarTodos() {
        List<Comanda> comandas = comandaRepository.buscarTodos();
        List<ResumoComandaDTO> resumos = new ArrayList<>();
        
        for (Comanda comanda : comandas) {
            resumos.add(converterParaResumo(comanda));
        }
        
        return resumos;
    }
    
    @Override
    public Optional<ResumoComandaDTO> buscarPorId(Long id) {
        validarId(id);
        Optional<Comanda> resultado = comandaRepository.buscarPorId(id);
        
        if (resultado.isEmpty()) {
            return Optional.empty();
        }
        
        Comanda comanda = resultado.get();
        ResumoComandaDTO dto = converterParaResumo(comanda);
        
        return Optional.of(dto);
    }
    
    @Override
    public void adicionarProduto(
        Long comandaId,
        Long produtoId,
        int quantidade
    ) {
        validarId(comandaId);
        validarProdutoId(produtoId);
        
        if (quantidade <= 0) {
            throw new IllegalArgumentException(
                "A quantidade deve ser maior que zero."
            );
        }
        
        Comanda comanda = comandaRepository.buscarPorId(comandaId)
            .orElseThrow(() ->
                new NotFoundException("Comanda não encontrada: " + comandaId)
            );
        
        if (comanda.getStatus() != StatusComanda.ABERTA) {
            throw new IllegalArgumentException(
                "Só é possível adicionar produtos em comandas abertas."
            );
        }
        
        Produto produto = produtoRepository.buscarPorId(produtoId)
            .orElseThrow(() ->
                new NotFoundException("Produto não encontrado: " + produtoId)
            );
        
        if (!produto.isAtivo()) {
            throw new IllegalArgumentException("O produto está inativo.");
        }
        
        comanda.adicionarItem(produto, quantidade);
        
        ItemComanda item = comanda.getItens()
            .stream()
            .filter(i -> i.getProduto().equals(produto))
            .findFirst()
            .orElseThrow();
        
        comandaRepository.adicionarProduto(comandaId, item, produto);
    }
    
    @Override
    public void removerProduto(Long comandaId, Long produtoId, int quantidade) {
        validarId(comandaId);
        validarProdutoId(produtoId);
        
        if (quantidade <= 0) {
            throw new IllegalArgumentException(
                "A quantidade deve ser maior que zero."
            );
        }
        
        Comanda comanda = comandaRepository.buscarPorId(comandaId)
            .orElseThrow(() ->
                new NotFoundException("Comanda não encontrada: " + comandaId)
            );
        
        if (comanda.getStatus() != StatusComanda.ABERTA) {
            throw new IllegalArgumentException(
                "Só é possível remover produtos em comandas abertas."
            );
        }
                
        Produto produto = produtoRepository.buscarPorId(produtoId)
            .orElseThrow(() ->
                new NotFoundException("Produto não encontrado: " + produtoId)
            );       
        
        comanda.removerItem(produto, quantidade);
        
        ItemComanda item = comanda.getItens()
            .stream()
            .filter(i -> i.getProduto().equals(produto))
            .findFirst()
            .orElse(null);
        
        comandaRepository.removerProduto(comandaId, item, produto);
    }
    
    @Override
    public void editarComanda(Long id, EditarComandaDTO dados) {
        validarId(id);
        
        if (dados == null) {
            throw new IllegalArgumentException("Os dados da comanda são obrigatórios.");
        }
        
        validarFuncionarioId(dados.funcionarioResponsavelId());
        
        Funcionario funcionario = funcionarioRepository
            .buscarPorId(dados.funcionarioResponsavelId())
            .orElseThrow(() ->
                new NotFoundException(
                    "Funcionário não encontrado: "
                    + dados.funcionarioResponsavelId()
                )
            );
        
        if (!funcionario.isAtivo()) {
            throw new IllegalArgumentException(
                "O funcionário responsável está inativo."
            );
        }
        
        Comanda comanda = comandaRepository.buscarPorId(id)
            .orElseThrow(() ->
                new NotFoundException("Comanda não encontrada: " + id)
            );                
        
        if (comanda.getStatus() != StatusComanda.ABERTA) {
            throw new IllegalArgumentException(
                "Só é possível editar comandas abertas."
            );
        }
        
        comanda.setNomeCliente(dados.nomeCliente());
        comanda.setFuncionarioResponsavel(funcionario);
        
        comandaRepository.editar(id, comanda);
    }
    
    @Override
    public void cancelarComanda(Long id) {
        validarId(id);
        
        Comanda comanda = comandaRepository.buscarPorId(id)
            .orElseThrow(() ->
                new NotFoundException("Comanda não encontrada: " + id)
            );
        
        comanda.cancelarComanda(LocalDateTime.now());
        comandaRepository.cancelar(id, comanda);
    }
    
    @Override
    public BigDecimal fecharComanda(Long id) {
        validarId(id);
        
        Comanda comanda = comandaRepository.buscarPorId(id)
            .orElseThrow(() ->
                new NotFoundException("Comanda não encontrada: " + id)
            );
        
        BigDecimal total = comanda.fecharComanda(LocalDateTime.now());
        comandaRepository.fechar(id, comanda);
        
        return total;
    }
    
    private void validarId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                "O ID da comanda é inválido."
            );
        }
    }
    
    private void validarFuncionarioId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                "O ID do funcionário é inválido."
            );
        }
    }
    
    private void validarProdutoId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                "O ID do produto é inválido."
            );
        }
    }
    
    private ResumoComandaDTO converterParaResumo(Comanda comanda) {
        List<ResumoItemComandaDTO> itens = new ArrayList<>();
        
        for (ItemComanda item : comanda.getItens()) {
            itens.add(new ResumoItemComandaDTO(
                item.getProduto().getId(),
                item.getProduto().getNome(),
                item.getQuantidade(),
                item.getPrecoUnitario(),
                item.getSubtotal()
            ));
        }
        
        Long funcionarioId = null;
        String funcionarioNome = null;
        
        if (comanda.getFuncionarioResponsavel() != null) {
            funcionarioId = comanda.getFuncionarioResponsavel().getId();
            funcionarioNome = comanda.getFuncionarioResponsavel().getNome();
        }
        
        return new ResumoComandaDTO(
            comanda.getId(),
            comanda.getDataHoraAbertura(),
            comanda.getDataHoraFechamento(),
            comanda.getStatus(),
            comanda.getNomeCliente(),
            funcionarioId,
            funcionarioNome,
            itens,
            comanda.calcularTotal()
        );
    }
}
