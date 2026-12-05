/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ufmt.br.com.gerenciamentobar.fornecedor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import ufmt.br.com.gerenciamentobar.config.DatabaseConnection;
import ufmt.br.com.gerenciamentobar.exception.NotFoundException;

/**
 *
 * @author HenzouGT
 */
public class PostgresFornecedorRepository implements FornecedorRepository {
    @Override
    public Fornecedor salvar(Fornecedor fornecedor) {
        String sql = """
            INSERT INTO fornecedor (nome, cnpj, telefone, email, ativo) VALUES (?, ?, ?, ?, ?)
        """;

        try (
            Connection connection = DatabaseConnection.open();
            PreparedStatement statement = connection.prepareStatement(
                sql,
                Statement.RETURN_GENERATED_KEYS
            )
        ) {
            statement.setString(1, fornecedor.getNome());
            statement.setString(2, fornecedor.getCnpj());
            statement.setString(3, fornecedor.getTelefone());
            statement.setString(4, fornecedor.getEmail());
            statement.setBoolean(5, fornecedor.isAtivo());

            statement.executeUpdate();

            try (var keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    fornecedor.setId(keys.getLong(1));
                }
            }

            return fornecedor;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar fornecedor.", e);
        }
    }

    @Override
    public boolean existePorCnpj(String cnpj) {
        String sql = """
            SELECT EXISTS ( SELECT 1 FROM fornecedor WHERE cnpj = ? ) AS cnpj_existe
        """;

        try (
            Connection connection = DatabaseConnection.open();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setString(1, cnpj);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next()
                    && resultSet.getBoolean("cnpj_existe");
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao verificar CNPJ do fornecedor.", e);
        }
    }

    @Override
    public List<Fornecedor> buscarTodos() {
        String sql = """
            SELECT id, nome, cnpj, telefone, email, ativo FROM fornecedor ORDER BY nome ASC
        """;

        List<Fornecedor> fornecedores = new ArrayList<>();

        try (
            Connection connection = DatabaseConnection.open();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery()
        ) {
            while (resultSet.next()) {
                fornecedores.add(criarFornecedor(resultSet));
            }

            return fornecedores;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar fornecedores.", e);
        }
    }

    @Override
    public Optional<Fornecedor> buscarPorId(Long id) {
        String sql = """
            SELECT id, nome, cnpj, telefone, email, ativo FROM fornecedor WHERE id = ?
        """;

        try (
            Connection connection = DatabaseConnection.open();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(criarFornecedor(resultSet));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar fornecedor.", e);
        }
    }

    @Override
    public Fornecedor editar(Long id, Fornecedor fornecedor) {
        String sql = """
            UPDATE fornecedor SET nome = ?, cnpj = ?, telefone = ?, email = ? WHERE id = ?
        """;

        try (
            Connection connection = DatabaseConnection.open();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setString(1, fornecedor.getNome());
            statement.setString(2, fornecedor.getCnpj());
            statement.setString(3, fornecedor.getTelefone());
            statement.setString(4, fornecedor.getEmail());
            statement.setLong(5, id);

            int linhasAfetadas = statement.executeUpdate();

            if (linhasAfetadas == 0) {
                throw new NotFoundException("Fornecedor não encontrado: " + id);
            }

            fornecedor.setId(id);
            return fornecedor;

        } catch (SQLException e) {
            throw new RuntimeException("Falha ao editar fornecedor.", e);
        }
    }

    @Override
    public void excluir(Long id) {
        String sql = """
            DELETE FROM fornecedor WHERE id = ?
        """;

        try (
            Connection connection = DatabaseConnection.open();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setLong(1, id);

            int linhasAfetadas = statement.executeUpdate();

            if (linhasAfetadas == 0) {
                throw new NotFoundException("Fornecedor não encontrado: " + id);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Falha ao excluir fornecedor.", e);
        }
    }

    @Override
    public void desativar(Long id) {
        String sql = """
            UPDATE fornecedor SET ativo = false WHERE id = ?
        """;

        try (
            Connection connection = DatabaseConnection.open();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setLong(1, id);

            int linhasAfetadas = statement.executeUpdate();

            if (linhasAfetadas == 0) {
                throw new NotFoundException("Fornecedor não encontrado: " + id);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Falha ao desativar fornecedor.", e);
        }
    }

    @Override
    public void ativar(Long id) {
        String sql = """
            UPDATE fornecedor SET ativo = true WHERE id = ?
        """;

        try (
            Connection connection = DatabaseConnection.open();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setLong(1, id);

            int linhasAfetadas = statement.executeUpdate();

            if (linhasAfetadas == 0) {
                throw new NotFoundException("Fornecedor não encontrado: " + id);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Falha ao ativar fornecedor.", e);
        }
    }

    private Fornecedor criarFornecedor(ResultSet resultSet) throws SQLException {
        Fornecedor fornecedor = new Fornecedor(
            resultSet.getString("nome"),
            resultSet.getString("cnpj"),
            resultSet.getString("telefone"),
            resultSet.getString("email")
        );

        fornecedor.setId(resultSet.getLong("id"));

        if (!resultSet.getBoolean("ativo")) {
            fornecedor.desativar();
        }

        return fornecedor;
    }
}
