package eapli.exemplo.flightplanmanagement.application.antlr;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;
import org.antlr.v4.runtime.misc.ParseCancellationException;

/**
 * ErrorListener customizado que substitui o comportamento por defeito do ANTLR4.
 *
 * Conceito de LPROG (Ficha 1 — Tratamento de Erros):
 * Por defeito, o ANTLR4 imprime erros léxicos e sintáticos na consola (stderr)
 * através do ConsoleErrorListener. Isto é inaceitável numa aplicação real porque:
 * 1. Os erros passam despercebidos na camada de aplicação.
 * 2. Não há controlo programático sobre a reação ao erro.
 *
 * Solução: Removemos os listeners por defeito (removeErrorListeners()) e
 * registamos este ThrowingErrorListener, que lança uma ParseCancellationException
 * com informação detalhada (linha, coluna, mensagem) sempre que o Lexer encontra
 * um caractere não reconhecido ou o Parser encontra uma sequência inválida de tokens.
 *
 * A ParseCancellationException é uma RuntimeException que propaga o erro até
 * ao Controller, onde pode ser tratada de forma elegante.
 */
public class ThrowingErrorListener extends BaseErrorListener {

    /**
     * Instância singleton — segura para uso em threads pois não mantém estado.
     */
    public static final ThrowingErrorListener INSTANCE = new ThrowingErrorListener();

    /**
     * Método invocado pelo ANTLR4 quando é detetado um erro léxico ou sintático.
     *
     * @param recognizer    o Lexer ou Parser que detetou o erro
     * @param offendingSymbol o token problemático (null em erros léxicos)
     * @param line          a linha onde ocorreu o erro (1-indexed)
     * @param charPositionInLine a coluna onde ocorreu o erro (0-indexed)
     * @param msg           a mensagem de erro gerada pelo ANTLR4
     * @param e             a exceção de reconhecimento (pode ser null)
     *
     * @throws ParseCancellationException sempre — aborta o parsing com informação detalhada
     */
    @Override
    public void syntaxError(final Recognizer<?, ?> recognizer,
                            final Object offendingSymbol,
                            final int line,
                            final int charPositionInLine,
                            final String msg,
                            final RecognitionException e) {
        // Formato da mensagem: "Erro na linha X, coluna Y: <descrição do ANTLR>"
        throw new ParseCancellationException(
                String.format("Erro na linha %d, coluna %d: %s", line, charPositionInLine, msg));
    }
}
