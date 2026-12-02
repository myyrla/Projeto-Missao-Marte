package br.edu.unifor.missaomarte.gdx.visual;

import com.badlogic.gdx.graphics.g2d.Batch;

/**
 * Passageiros sempre aparecem 100% opacos e sem tingimento. O destaque do alvo fica só no pulso e
 * na etiqueta, então a cor do batch precisa ser redefinida depois do pulso, que usa alpha parcial.
 */
public final class AparenciaDoPassageiro {
    public static final float OPACIDADE = 1f;

    private AparenciaDoPassageiro() {
    }

    public static void aplicar(Batch batch) {
        batch.setColor(1f, 1f, 1f, OPACIDADE);
    }
}
