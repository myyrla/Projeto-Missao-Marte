package br.edu.unifor.missaomarte.gdx.visual;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import java.lang.reflect.Proxy;
import org.junit.jupiter.api.Test;

class AparenciaDoPassageiroTest {
    @Test
    void passageiroFicaOpacoEBrancoMesmoDepoisDoPulsoDoAlvo() {
        Color cor = new Color(Color.WHITE);
        Batch batch = batchQueGuarda(cor);
        // Mesma chamada que o pulso do alvo faz: cor do fundador com alpha parcial.
        batch.setColor(0.30f, 0.79f, 0.94f, 0.35f);

        AparenciaDoPassageiro.aplicar(batch);

        assertEquals(Color.WHITE, cor);
        assertEquals(1f, cor.a, 0.0001f);
    }

    @Test
    void opacidadeDoPassageiroEhSempreTotal() {
        assertEquals(1f, AparenciaDoPassageiro.OPACIDADE, 0.0001f);
    }

    /** Batch falso: só registra setColor/getColor, sem precisar de contexto OpenGL. */
    private static Batch batchQueGuarda(Color cor) {
        return (Batch) Proxy.newProxyInstance(Batch.class.getClassLoader(), new Class<?>[] {Batch.class},
                (proxy, metodo, args) -> {
                    if (metodo.getName().equals("setColor") && args.length == 4) {
                        cor.set((float) args[0], (float) args[1], (float) args[2], (float) args[3]);
                    } else if (metodo.getName().equals("setColor") && args.length == 1) {
                        cor.set((Color) args[0]);
                    } else if (metodo.getName().equals("getColor")) {
                        return cor;
                    }
                    return null;
                });
    }
}
