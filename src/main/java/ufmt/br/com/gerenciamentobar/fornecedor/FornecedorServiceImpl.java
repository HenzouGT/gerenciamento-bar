/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ufmt.br.com.gerenciamentobar.fornecedor;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import ufmt.br.com.gerenciamentobar.exception.NotFoundException;
import ufmt.br.com.gerenciamentobar.fornecedor.dto.CriarFornecedorDTO;
import ufmt.br.com.gerenciamentobar.fornecedor.dto.EditarFornecedorDTO;
import ufmt.br.com.gerenciamentobar.fornecedor.dto.ResumoFornecedorDTO;

/**
 *
 * @author HenzouGT
 */
public class FornecedorServiceImpl implements FornecedorService {
    private final FornecedorRepository fornecedorRepository;

    public FornecedorServiceImpl(
        FornecedorRepository fornecedorRepository
    ) {
        this.fornecedorRepository = fornecedorRepository;
    }

    @Override
    public void criar(CriarFornecedorDTO dados) {
        if (dados == null) {
            throw new IllegalArgumentException(
                "Os dados do fornecedor são obrigatórios."
            );
        }

        Fornecedor fornecedor = new Fornecedor(
            dados.nome(),
            dados.cnpj(),
            dados.telefone(),
            dados.email()
        );

        if (fornecedorRepository.existePorCnpj(fornecedor.getCnpj())) {
            throw new IllegalArgumentException(
                "Já existe um fornecedor cadastrado com esse CNPJ."
            );
        }

        fornecedorRepository.salvar(fornecedor);
    }

    @Override
    public List<ResumoFornecedorDTO> buscarTodos() {
        List<Fornecedor> fornecedores = fornecedorRepository.buscarTodos();
        List<ResumoFornecedorDTO> resumos = new ArrayList<>();

        for (Fornecedor fornecedor : fornecedores) {
            resumos.add(converterParaResumo(fornecedor));
        }

        return resumos;
    }

    @Override
    public Optional<ResumoFornecedorDTO> buscarPorId(Long id) {
        validarId(id);
        Optional<Fornecedor> resultado = fornecedorRepository.buscarPorId(id);

        if (resultado.isEmpty()) {
            return Optional.empty();
        }

        Fornecedor fornecedor = resultado.get();
        ResumoFornecedorDTO dto = converterParaResumo(fornecedor);

        return Optional.of(dto);
    }

    @Override
    public void editar(Long id, EditarFornecedorDTO dados) {
        validarId(id);

        if (dados == null) {
            throw new IllegalArgumentException(
                "Os dados do fornecedor são obrigatórios."
            );
        }

        Fornecedor fornecedorAtual = fornecedorRepository.buscarPorId(id)
            .orElseThrow(() ->
                new NotFoundException("Fornecedor não encontrado: " + id)
            );

        String cnpjAnterior = fornecedorAtual.getCnpj();

        fornecedorAtual.setNome(dados.nome());
        fornecedorAtual.setCnpj(dados.cnpj());
        fornecedorAtual.setTelefone(dados.telefone());
        fornecedorAtual.setEmail(dados.email());

        String cnpjNovo = fornecedorAtual.getCnpj();
        boolean cnpjFoiAlterado = !cnpjAnterior.equals(cnpjNovo);

        if (
            cnpjFoiAlterado
            && fornecedorRepository.existePorCnpj(cnpjNovo)
        ) {
            throw new IllegalArgumentException(
                "Já existe um fornecedor cadastrado com esse CNPJ."
            );
        }

        fornecedorRepository.editar(id, fornecedorAtual);
    }

    @Override
    public void excluir(Long id) {
        validarId(id);
        fornecedorRepository.excluir(id);
    }

    @Override
    public void desativar(Long id) {
        validarId(id);
        fornecedorRepository.desativar(id);
    }

    @Override
    public void ativar(Long id) {
        validarId(id);
        fornecedorRepository.ativar(id);
    }

    private void validarId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                "O ID do fornecedor é inválido."
            );
        }
    }

    private ResumoFornecedorDTO converterParaResumo(
        Fornecedor fornecedor
    ) {
        return new ResumoFornecedorDTO(
            fornecedor.getId(),
            fornecedor.getNome(),
            fornecedor.getCnpj(),
            fornecedor.getTelefone(),
            fornecedor.getEmail(),
            fornecedor.isAtivo()
        );
    }
}
