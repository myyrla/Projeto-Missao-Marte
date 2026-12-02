package br.edu.unifor.missaomarte.gdx;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.unifor.missaomarte.application.EstadoPartida;
import org.junit.jupiter.api.Test;

class GameScreenMensagensTest {
    @Test
    void avisosDaPartidaEmAndamentoExpiramPeloTempo() {
        assertTrue(GameScreen.deveLimparMensagens(0f, EstadoPartida.EM_ANDAMENTO));
        assertFalse(GameScreen.deveLimparMensagens(0.5f, EstadoPartida.EM_ANDAMENTO));
    }

    @Test
    void motivoDoFimDaPartidaNaoEApagadoPeloTempo() {
        assertFalse(GameScreen.deveLimparMensagens(0f, EstadoPartida.DERROTA));
        assertFalse(GameScreen.deveLimparMensagens(-1f, EstadoPartida.VITORIA));
        assertFalse(GameScreen.deveLimparMensagens(0f, EstadoPartida.ABORTADA));
    }
}
