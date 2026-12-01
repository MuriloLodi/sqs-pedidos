package br.edu.utfpr.pedidos.portal;

import br.edu.utfpr.pedidos.comum.Pedido;
import br.edu.utfpr.pedidos.comum.StatusPedido;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.Scanner;

public class LeitorPedidoConsole {

    private static final Logger LOG = LoggerFactory.getLogger(LeitorPedidoConsole.class);

    private final Scanner scanner;

    public LeitorPedidoConsole(Scanner scanner) {
        this.scanner = scanner;
    }

    public Optional<Pedido> lerProximo() {
        System.out.println();
        String codigo = perguntar("Código do pedido (ENTER vazio para sair): ");
        if (codigo.isEmpty()) {
            return Optional.empty();
        }
        String produto = perguntar("Produto: ");
        int quantidade = lerQuantidade();
        BigDecimal valor = lerValor();
        return Optional.of(new Pedido(codigo, produto, quantidade, valor, StatusPedido.CRIADO));
    }

    private int lerQuantidade() {
        while (true) {
            String texto = perguntar("Quantidade: ");
            try {
                int quantidade = Integer.parseInt(texto);
                if (quantidade > 0) {
                    return quantidade;
                }
                LOG.warn("Quantidade precisa ser maior que zero, recebido: {}", quantidade);
            } catch (NumberFormatException e) {
                LOG.warn("Quantidade inválida: '{}'", texto);
            }
        }
    }

    private BigDecimal lerValor() {
        while (true) {
            String texto = perguntar("Valor unitário (ex: 199,90): ").replace(",", ".");
            try {
                BigDecimal valor = new BigDecimal(texto);
                if (valor.signum() > 0) {
                    return valor;
                }
                LOG.warn("Valor precisa ser positivo, recebido: {}", valor);
            } catch (NumberFormatException e) {
                LOG.warn("Valor inválido: '{}'", texto);
            }
        }
    }

    private String perguntar(String rotulo) {
        System.out.print(rotulo);
        return scanner.hasNextLine() ? scanner.nextLine().trim() : "";
    }
}
