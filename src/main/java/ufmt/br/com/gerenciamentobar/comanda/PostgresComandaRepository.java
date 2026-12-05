/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ufmt.br.com.gerenciamentobar.comanda;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import ufmt.br.com.gerenciamentobar.config.DatabaseConnection;
import ufmt.br.com.gerenciamentobar.exception.NotFoundException;
import ufmt.br.com.gerenciamentobar.funcionario.Cargo;
import ufmt.br.com.gerenciamentobar.funcionario.Funcionario;
import ufmt.br.com.gerenciamentobar.produto.Produto;

/**
 *
 * @author HenzouGT
 */
public class PostgresComandaRepository implements ComandaRepository {
    @Override
    public Comanda criar(Comanda comanda) {
        String sql = """
            INSERT INTO comanda
                (data_hora_abertura, status, nome_cliente, funcionario_responsavel_id)
            VALUES (?, ?, ?, ?)
        """;
        
        try (
            Connection connection = DatabaseConnection.open();
            PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
        ) {
            statement.setTimestamp(1, Timestamp.valueOf(comanda.getDataHoraAbertura()));
            statement.setObject(2, comanda.getStatus().name(), Types.OTHER);
            statement.setString(3, comanda.getNomeCliente());
            statement.setLong(4, comanda.getFuncionarioResponsavel().getId());
            
            statement.executeUpdate();
            
            try (var keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    comanda.setId(keys.getLong(1));
                }
            }
            return comanda;
            
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao salvar comanda.", e);
        }
    }
    
    @Override
    public Comanda editar(Long id, Comanda comanda) {
        String sql = """
            UPDATE comanda
            SET nome_cliente = ?, funcionario_responsavel_id = ?
            WHERE id = ?
        """;
        
        try (
            Connection connection = DatabaseConnection.open();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setString(1, comanda.getNomeCliente());
            statement.setLong(2, comanda.getFuncionarioResponsavel().getId());
            statement.setLong(3, id);
            
            int linhasAfetadas = statement.executeUpdate();
            
            if (linhasAfetadas == 0) {
                throw new NotFoundException(
                    "Comanda não encontrada: " + id
                );
            }
            
            comanda.setId(id);
            return comanda;
            
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao editar comanda.", e);
        }
    }
    
    @Override
    public void cancelar(Long id, Comanda comanda) {
        String sqlComanda = """
            UPDATE comanda
            SET data_hora_fechamento = ?, status = ?
            WHERE id = ?
        """;
        
        String sqlEstoque = """
            UPDATE produto SET quantidade_estoque = ? WHERE id = ?
        """;
        
        try (Connection connection = DatabaseConnection.open()) {
            connection.setAutoCommit(false);
            
            try (
                PreparedStatement comandaStatement = connection.prepareStatement(sqlComanda);
                PreparedStatement estoqueStatement = connection.prepareStatement(sqlEstoque)
            ) {
                comandaStatement.setTimestamp(1, Timestamp.valueOf(comanda.getDataHoraFechamento()));
                comandaStatement.setObject(2, comanda.getStatus().name(), Types.OTHER);
                comandaStatement.setLong(3, id);
                
                int linhasAfetadas = comandaStatement.executeUpdate();
                
                if (linhasAfetadas == 0) {
                    throw new NotFoundException(
                        "Comanda não encontrada: " + id
                    );
                }
                
                for (ItemComanda item : comanda.getItens()) {
                    Produto produto = item.getProduto();
                    
                    estoqueStatement.setInt(1, produto.getQuantidadeEstoque());
                    estoqueStatement.setLong(2, produto.getId());
                    estoqueStatement.executeUpdate();
                }
                
                connection.commit();
                
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
            
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao cancelar comanda.", e);
        }
    }
    
    @Override
    public void fechar(Long id, Comanda comanda) {
        String sql = """
            UPDATE comanda
            SET data_hora_fechamento = ?, status = ?
            WHERE id = ?
        """;
        
        try (
            Connection connection = DatabaseConnection.open();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setTimestamp(1, Timestamp.valueOf(comanda.getDataHoraFechamento()));
            statement.setObject(2, comanda.getStatus().name(), Types.OTHER);
            statement.setLong(3, id);
            
            int linhasAfetadas = statement.executeUpdate();
            
            if (linhasAfetadas == 0) {
                throw new NotFoundException(
                    "Comanda não encontrada: " + id
                );
            }
            
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao fechar comanda.", e);
        }
    }
    
    @Override
    public List<Comanda> buscarTodos() {
        String sql = """
            SELECT
                c.id,
                c.data_hora_abertura,
                c.data_hora_fechamento,
                c.status,
                c.nome_cliente,
                f.id AS funcionario_id,
                f.nome AS funcionario_nome,
                f.cpf AS funcionario_cpf,
                f.telefone AS funcionario_telefone,
                f.cargo AS funcionario_cargo,
                f.senha_hash AS funcionario_senha_hash,
                f.ativo AS funcionario_ativo
            FROM comanda c
            LEFT JOIN funcionario f
                ON f.id = c.funcionario_responsavel_id
            ORDER BY c.data_hora_abertura DESC
        """;
        
        List<Comanda> comandas = new ArrayList<>();
        
        try (
            Connection connection = DatabaseConnection.open();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery()
        ) {
            while (resultSet.next()) {
                Comanda comanda = criarComanda(resultSet);
                carregarItens(connection, comanda);
                comandas.add(comanda);
            }
            return comandas;
            
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao buscar comandas.", e);
        }
    }
    
    @Override
    public Optional<Comanda> buscarPorId(Long id) {
        String sql = """
            SELECT
                c.id,
                c.data_hora_abertura,
                c.data_hora_fechamento,
                c.status,
                c.nome_cliente,
                f.id AS funcionario_id,
                f.nome AS funcionario_nome,
                f.cpf AS funcionario_cpf,
                f.telefone AS funcionario_telefone,
                f.cargo AS funcionario_cargo,
                f.senha_hash AS funcionario_senha_hash,
                f.ativo AS funcionario_ativo
            FROM comanda c
            LEFT JOIN funcionario f
                ON f.id = c.funcionario_responsavel_id
            WHERE c.id = ?
        """;
        
        try (
            Connection connection = DatabaseConnection.open();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setLong(1, id);
            
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Comanda comanda = criarComanda(resultSet);
                    carregarItens(connection, comanda);
                    return Optional.of(comanda);
                }
                return Optional.empty();
            }
            
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao buscar comanda.", e);
        }
    }
    
    @Override
    public void adicionarProduto(
        Long comandaId,
        ItemComanda item,
        Produto produto
    ) {
        String sqlInserirItem = """
            INSERT INTO item_comanda
                (produto_id, quantidade, preco_unitario, subtotal, comanda_id)
            VALUES (?, ?, ?, ?, ?)
        """;
        
        String sqlAtualizarItem = """
            UPDATE item_comanda
            SET quantidade = ?, preco_unitario = ?, subtotal = ?
            WHERE comanda_id = ? AND produto_id = ?
        """;
        
        String sqlEstoque = """
            UPDATE produto SET quantidade_estoque = ? WHERE id = ?
        """;
        
        try (Connection connection = DatabaseConnection.open()) {
            connection.setAutoCommit(false);
            
            try (
                PreparedStatement inserirItemStatement = connection.prepareStatement(sqlInserirItem);
                PreparedStatement atualizarItemStatement = connection.prepareStatement(sqlAtualizarItem);
                PreparedStatement estoqueStatement = connection.prepareStatement(sqlEstoque)
            ) {
                atualizarItemStatement.setInt(1, item.getQuantidade());
                atualizarItemStatement.setBigDecimal(2, item.getPrecoUnitario());
                atualizarItemStatement.setBigDecimal(3, item.getSubtotal());
                atualizarItemStatement.setLong(4, comandaId);
                atualizarItemStatement.setLong(5, produto.getId());
                
                int linhasAfetadas = atualizarItemStatement.executeUpdate();
                
                if (linhasAfetadas == 0) {
                    inserirItemStatement.setLong(1, produto.getId());
                    inserirItemStatement.setInt(2, item.getQuantidade());
                    inserirItemStatement.setBigDecimal(3, item.getPrecoUnitario());
                    inserirItemStatement.setBigDecimal(4, item.getSubtotal());
                    inserirItemStatement.setLong(5, comandaId);
                    inserirItemStatement.executeUpdate();
                }
                
                estoqueStatement.setInt(1, produto.getQuantidadeEstoque());
                estoqueStatement.setLong(2, produto.getId());
                estoqueStatement.executeUpdate();
                
                connection.commit();
                
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
            
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao adicionar produto na comanda.", e);
        }
    }
    
    @Override
    public void removerProduto(
        Long comandaId,
        ItemComanda item,
        Produto produto
    ) {
        String sqlAtualizarItem = """
            UPDATE item_comanda
            SET quantidade = ?, subtotal = ?
            WHERE comanda_id = ? AND produto_id = ?
        """;
        
        String sqlExcluirItem = """
            DELETE FROM item_comanda
            WHERE comanda_id = ? AND produto_id = ?
        """;
        
        String sqlEstoque = """
            UPDATE produto SET quantidade_estoque = ? WHERE id = ?
        """;
        
        try (Connection connection = DatabaseConnection.open()) {
            connection.setAutoCommit(false);
            
            try (
                PreparedStatement atualizarItemStatement = connection.prepareStatement(sqlAtualizarItem);
                PreparedStatement excluirItemStatement = connection.prepareStatement(sqlExcluirItem);
                PreparedStatement estoqueStatement = connection.prepareStatement(sqlEstoque)
            ) {
                if (item == null) {
                    excluirItemStatement.setLong(1, comandaId);
                    excluirItemStatement.setLong(2, produto.getId());
                    excluirItemStatement.executeUpdate();
                } else {
                    atualizarItemStatement.setInt(1, item.getQuantidade());
                    atualizarItemStatement.setBigDecimal(2, item.getSubtotal());
                    atualizarItemStatement.setLong(3, comandaId);
                    atualizarItemStatement.setLong(4, produto.getId());
                    atualizarItemStatement.executeUpdate();
                }
                
                estoqueStatement.setInt(1, produto.getQuantidadeEstoque());
                estoqueStatement.setLong(2, produto.getId());
                estoqueStatement.executeUpdate();
                
                connection.commit();
                
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
            
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao remover produto da comanda.", e);
        }
    }
    
    private Comanda criarComanda(ResultSet resultSet) throws SQLException {
        Funcionario funcionario = criarFuncionario(resultSet);
        Timestamp dataHoraFechamento = resultSet.getTimestamp(
            "data_hora_fechamento"
        );
        
        Comanda comanda = new Comanda(
            resultSet.getTimestamp("data_hora_abertura").toLocalDateTime(),
            dataHoraFechamento == null
                ? null
                : dataHoraFechamento.toLocalDateTime(),
            StatusComanda.valueOf(resultSet.getString("status")),
            resultSet.getString("nome_cliente"),
            funcionario
        );
        
        comanda.setId(resultSet.getLong("id"));
        return comanda;
    }
    
    private Funcionario criarFuncionario(ResultSet resultSet) throws SQLException {
        long funcionarioId = resultSet.getLong("funcionario_id");
        
        if (resultSet.wasNull()) {
            return null;
        }
        
        Funcionario funcionario = new Funcionario(
            resultSet.getString("funcionario_nome"),
            resultSet.getString("funcionario_cpf"),
            resultSet.getString("funcionario_telefone"),
            Cargo.valueOf(resultSet.getString("funcionario_cargo")),
            resultSet.getString("funcionario_senha_hash")
        );
        
        funcionario.setId(funcionarioId);
        
        if (!resultSet.getBoolean("funcionario_ativo")) {
            funcionario.desativar();
        }
        
        return funcionario;
    }
    
    private void carregarItens(Connection connection, Comanda comanda)
            throws SQLException {
        String sql = """
            SELECT
                i.id,
                i.quantidade,
                i.preco_unitario,
                i.subtotal,
                p.id AS produto_id,
                p.nome AS produto_nome,
                p.preco AS produto_preco,
                p.quantidade_estoque AS produto_estoque,
                p.ativo AS produto_ativo
            FROM item_comanda i
            INNER JOIN produto p ON p.id = i.produto_id
            WHERE i.comanda_id = ?
            ORDER BY p.nome ASC
        """;
        
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, comanda.getId());
            
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Produto produto = new Produto(
                        resultSet.getString("produto_nome"),
                        resultSet.getBigDecimal("produto_preco"),
                        resultSet.getInt("produto_estoque"),
                        resultSet.getBoolean("produto_ativo")
                    );
                    produto.setId(resultSet.getLong("produto_id"));
                    
                    ItemComanda item = new ItemComanda(
                        resultSet.getLong("id"),
                        produto,
                        resultSet.getInt("quantidade"),
                        resultSet.getBigDecimal("preco_unitario"),
                        resultSet.getBigDecimal("subtotal"),
                        comanda
                    );
                    
                    comanda.carregarItem(item);
                }
            }
        }
    }
    
}
