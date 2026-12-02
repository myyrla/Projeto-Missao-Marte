package br.edu.unifor.missaomarte.application.campanha;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.unifor.missaomarte.application.Acao;
import br.edu.unifor.missaomarte.application.EstadoPartida;
import br.edu.unifor.missaomarte.application.GameSession;
import br.edu.unifor.missaomarte.application.MissaoFactory;
import br.edu.unifor.missaomarte.domain.Asteroide;
import br.edu.unifor.missaomarte.domain.EstacaoNami;
import br.edu.unifor.missaomarte.domain.Inimigo;
import br.edu.unifor.missaomarte.domain.Missao;
import br.edu.unifor.missaomarte.domain.Passageiro;
import br.edu.unifor.missaomarte.domain.Posicao;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Predicate;
import org.junit.jupiter.api.Test;

/**
 * Reproduz o relato da etapa 3 (Valles Marineris): a nave recolhe todos os passageiros, entrega na base
 * com vidas sobrando e a partida precisa terminar em VITORIA. A nave é conduzida pelo modo dinâmico,
 * com pressionar/avancar, como a GameScreen faz a cada quadro.
 */
class VitoriaDaEtapaTresTest {
    private static final int MIN = -5;
    private static final int MAX = 5;
    private static final float QUADRO = 0.05f;
    private static final int LIMITE_DE_QUADROS = 20_000;
    private static final long SEMENTE = 3L;

    private final PreparadorDaPartidaDaCampanha preparador =
            new PreparadorDaPartidaDaCampanha(new MissaoFactory());

    @Test
    void entregarTodosOsPassageirosNaBaseDaVitoriaNaEtapaTres() {
        GameSession sessao = prepararEtapaTres(SEMENTE);
        int total = sessao.getTotalPassageiros();

        recolherTodos(sessao);
        irPara(sessao, new Posicao(0, 0));

        assertEquals(total, sessao.getResgatados(), "todos os passageiros deveriam ter sido entregues");
        assertTrue(sessao.getMissao().getNave().getVidas() > 0);
        assertEquals(EstadoPartida.VITORIA, sessao.getEstado());
    }

    @Test
    void entregaFinalDuranteATempestadeTambemDaVitoria() {
        GameSession sessao = prepararEtapaTres(SEMENTE);

        recolherTodos(sessao);
        Posicao vizinhaDaBase = vizinhaLivreDaBase(sessao);
        irPara(sessao, vizinhaDaBase);
        esperarAte(sessao, s -> !s.estaVisivel(new Posicao(MAX, MAX)) || s.getEstado() != EstadoPartida.EM_ANDAMENTO);
        assertFalse(sessao.estaVisivel(new Posicao(MAX, MAX)), "a tempestade deveria estar ativa");

        irPara(sessao, new Posicao(0, 0));

        assertFalse(sessao.estaVisivel(new Posicao(MAX, MAX)), "a entrega deveria acontecer com a tempestade ativa");
        assertEquals(sessao.getTotalPassageiros(), sessao.getResgatados());
        assertEquals(EstadoPartida.VITORIA, sessao.getEstado());
    }

    @Test
    void passarPelaNamiNoCaminhoDeVoltaNaoImpedeAVitoria() {
        GameSession sessao = prepararEtapaTres(SEMENTE);
        EstacaoNami nami = sessao.getMissao().getEstacoesNami().get(0);

        recolherTodos(sessao);
        irPara(sessao, nami.getPosicao());
        assertTrue(nami.isUsada(), "a NAMI deveria ser usada ao passar por ela");
        irPara(sessao, new Posicao(0, 0));

        assertEquals(sessao.getTotalPassageiros(), sessao.getResgatados());
        assertEquals(EstadoPartida.VITORIA, sessao.getEstado());
    }

    private GameSession prepararEtapaTres(long semente) {
        GameSession sessao = preparador.preparar(CatalogoDaCampanha.etapa(3), "Piloto", MIN, MAX,
                new Random(semente));
        assertEquals("Valles Marineris", CatalogoDaCampanha.etapa(3).local());
        assertEquals(1, sessao.getMissao().getEstacoesNami().size());
        return sessao;
    }

    private static void recolherTodos(GameSession sessao) {
        while (!sessao.getMissao().getPassageiros().isEmpty()) {
            assertEquals(EstadoPartida.EM_ANDAMENTO, sessao.getEstado(), "a partida terminou antes do resgate");
            Passageiro proximo = maisProximo(sessao);
            irPara(sessao, proximo.getPosicao());
        }
        assertEquals(sessao.getTotalPassageiros(),
                sessao.getResgatados() + sessao.getMissao().getNave().getPassageiros().size());
    }

    private static Passageiro maisProximo(GameSession sessao) {
        Posicao nave = sessao.getMissao().getNave().getPosicao();
        return sessao.getMissao().getPassageiros().stream()
                .min((a, b) -> Integer.compare(distancia(nave, a.getPosicao()), distancia(nave, b.getPosicao())))
                .orElseThrow();
    }

    /** Anda uma casa por vez até o destino, recalculando o caminho a cada passo (os inimigos se movem). */
    private static void irPara(GameSession sessao, Posicao destino) {
        int quadros = 0;
        while (!sessao.getMissao().getNave().getPosicao().equals(destino)
                && sessao.getEstado() == EstadoPartida.EM_ANDAMENTO) {
            assertTrue(quadros++ < LIMITE_DE_QUADROS, "a nave não chegou a " + destino);
            Acao direcao = primeiroPasso(sessao, destino);
            if (direcao == null) {
                sessao.avancar(QUADRO);
                continue;
            }
            Posicao antes = sessao.getMissao().getNave().getPosicao();
            sessao.pressionar(direcao);
            while (sessao.getMissao().getNave().getPosicao().equals(antes)
                    && sessao.getEstado() == EstadoPartida.EM_ANDAMENTO) {
                assertTrue(quadros++ < LIMITE_DE_QUADROS, "a nave não saiu de " + antes);
                sessao.avancar(QUADRO);
            }
            sessao.soltarTudo();
        }
    }

    private static void esperarAte(GameSession sessao, Predicate<GameSession> condicao) {
        for (int i = 0; i < LIMITE_DE_QUADROS && !condicao.test(sessao); i++) {
            sessao.avancar(QUADRO);
        }
    }

    private static Posicao vizinhaLivreDaBase(GameSession sessao) {
        Set<Posicao> perigos = perigos(sessao.getMissao());
        for (Posicao candidata : List.of(new Posicao(1, 0), new Posicao(0, 1), new Posicao(-1, 0), new Posicao(0, -1))) {
            if (!perigos.contains(candidata)) {
                return candidata;
            }
        }
        throw new AssertionError("Nenhuma casa livre ao lado da base.");
    }

    /** BFS desviando de asteroides, inimigos e das casas vizinhas aos inimigos. */
    private static Acao primeiroPasso(GameSession sessao, Posicao destino) {
        Missao missao = sessao.getMissao();
        Posicao origem = missao.getNave().getPosicao();
        Set<Posicao> evitadas = new HashSet<>();
        for (Asteroide asteroide : missao.getAsteroides()) {
            evitadas.add(asteroide.getPosicao());
        }
        for (Inimigo inimigo : missao.getInimigos()) {
            Posicao p = inimigo.getPosicao();
            evitadas.add(p);
            for (Acao acao : DIRECOES) {
                evitadas.add(mover(p, acao));
            }
        }
        evitadas.remove(destino);
        Map<Posicao, Acao> primeiro = new HashMap<>();
        Deque<Posicao> fila = new ArrayDeque<>();
        fila.add(origem);
        primeiro.put(origem, null);
        while (!fila.isEmpty()) {
            Posicao atual = fila.removeFirst();
            if (atual.equals(destino)) {
                return primeiro.get(atual);
            }
            for (Acao acao : DIRECOES) {
                Posicao proxima = mover(atual, acao);
                if (!primeiro.containsKey(proxima) && !evitadas.contains(proxima)) {
                    primeiro.put(proxima, atual.equals(origem) ? acao : primeiro.get(atual));
                    fila.addLast(proxima);
                }
            }
        }
        return null;
    }

    private static Set<Posicao> perigos(Missao missao) {
        Set<Posicao> perigos = new HashSet<>();
        missao.getAsteroides().forEach(a -> perigos.add(a.getPosicao()));
        missao.getInimigos().forEach(i -> perigos.add(i.getPosicao()));
        return perigos;
    }

    private static final Acao[] DIRECOES = {Acao.DIREITA, Acao.ESQUERDA, Acao.BAIXO, Acao.CIMA};

    private static Posicao mover(Posicao posicao, Acao acao) {
        int dx = acao == Acao.DIREITA ? 1 : acao == Acao.ESQUERDA ? -1 : 0;
        int dy = acao == Acao.BAIXO ? 1 : acao == Acao.CIMA ? -1 : 0;
        return posicao.mover(dx, dy, MIN, MAX);
    }

    private static int distancia(Posicao a, Posicao b) {
        return Math.abs(a.getX() - b.getX()) + Math.abs(a.getY() - b.getY());
    }
}
