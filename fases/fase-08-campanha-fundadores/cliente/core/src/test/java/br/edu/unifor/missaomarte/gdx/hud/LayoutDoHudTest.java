package br.edu.unifor.missaomarte.gdx.hud;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.unifor.missaomarte.gdx.layout.MargensSeguras;
import br.edu.unifor.missaomarte.gdx.layout.RetanguloDeTela;
import java.util.List;
import org.junit.jupiter.api.Test;

class LayoutDoHudTest {
    private static final int CELULAS = 11;

    @Test
    void reproduzAsMedidasDaReferenciaEm1280x720() {
        LayoutDoHud layout = LayoutDoHud.calcular(1280f, 720f, CELULAS, false, MargensSeguras.NENHUMA);

        assertEquals(1f, layout.escala(), 0.001f);
        assertRetangulo(layout.piloto(), 24f, 580f, 250f, 116f);
        assertRetangulo(layout.objetivo(), 360f, 588f, 560f, 108f);
        assertRetangulo(layout.fichaDoObjetivo(0), 376f, 600f, 170f, 52f);
        assertRetangulo(layout.fichaDoObjetivo(1), 554f, 600f, 170f, 52f);
        assertRetangulo(layout.fichaDoObjetivo(2), 732f, 600f, 170f, 52f);
        assertFalse(layout.checkDoFundador(0).sobrepoe(layout.textoDaFichaDoObjetivo(0)));
        assertRetangulo(layout.radar(), 1036f, 546f, 220f, 150f);
        assertRetangulo(layout.seloDaTempestade(), 520f, 546f, 240f, 34f);
        assertFalse(layout.seloDaTempestade().sobrepoe(layout.objetivo()));
        assertFalse(layout.seloDaTempestade().sobrepoe(layout.aviso()));
        assertRetangulo(layout.mapa(), 395f, 80f, 490f, 490f);
        assertRetangulo(layout.painelDoFim(), 400f, 210f, 480f, 300f);
        assertRetangulo(layout.botaoDoFim(0), 450f, 240f, 180f, 50f);
        assertRetangulo(layout.botaoDoFim(1), 650f, 240f, 180f, 50f);
        assertTrue(layout.exibeRadar());
        assertTrue(layout.exibeAtalhos());
    }

    @Test
    void rodapeEsquerdoSomaTrintaEDoisDeMargemALarguraMedidaDoTexto() {
        LayoutDoHud layout = LayoutDoHud.calcular(1280f, 720f, CELULAS, false, MargensSeguras.NENHUMA);

        assertRetangulo(layout.rodapeEsquerdo(400f), 24f, 24f, 432f, 44f);
    }

    @Test
    void escalaAReferenciaParaOMundoDoViewportDe1280x720() {
        LayoutDoHud layout = LayoutDoHud.calcular(1066.6666f, 600f, CELULAS, false, MargensSeguras.NENHUMA);

        assertEquals(5f / 6f, layout.escala(), 0.001f);
        assertEquals(490f * 5f / 6f, layout.mapa().largura(), 0.001f);
        assertEquals(layout.mapa().largura() / CELULAS, layout.celula(), 0.001f);
        assertEquals(layout.mapa().x(), layout.origemX(), 0.001f);
        assertEquals(layout.mapa().y(), layout.origemY(), 0.001f);
    }

    @Test
    void noToqueEmRetratoEmpilhaCabecalhoMapaRodapeEControles() {
        LayoutDoHud layout = LayoutDoHud.calcular(800f, 1422f, CELULAS, true,
                new MargensSeguras(12f, 8f, 24f, 16f));
        RetanguloDeTela mundo = new RetanguloDeTela(0f, 0f, 800f, 1422f);

        assertTrue(layout.emRetrato());
        assertFalse(layout.exibeRadar());
        assertFalse(layout.exibeAtalhos());
        assertTrue(layout.piloto().estaDentroDe(mundo));
        assertTrue(layout.objetivo().estaDentroDe(mundo));
        assertTrue(layout.mapa().estaDentroDe(mundo));
        assertTrue(layout.rodapeEsquerdo().estaDentroDe(mundo));
        assertTrue(layout.controles().estaDentroDe(mundo));
        assertFalse(layout.piloto().sobrepoe(layout.objetivo()));
        assertFalse(layout.objetivo().sobrepoe(layout.mapa()));
        assertFalse(layout.mapa().sobrepoe(layout.rodapeEsquerdo()));
        assertFalse(layout.rodapeEsquerdo().sobrepoe(layout.controles()));
    }

    @Test
    void modoToqueNaoExibeAtalhosMesmoEmPaisagem() {
        LayoutDoHud layout = calcular(1280f, 720f,
                new RetanguloDeTela(280f, 0f, 720f, 720f), true);

        assertFalse(layout.exibeAtalhos());
    }

    @Test
    void toqueHorizontalUsaColunasSemAlterarOMapaEmTablets() {
        CenarioHorizontal[] cenarios = {
            new CenarioHorizontal(960f, 600f, new RetanguloDeTela(183f, 3f, 594f, 594f), 36f),
            new CenarioHorizontal(960f, 600f, new RetanguloDeTela(282f, 102f, 396f, 396f), 24f)
        };
        for (CenarioHorizontal cenario : cenarios) {
            for (float fator : new float[] {1f, 1.3f, 1.6f}) {
                LayoutDoHud layout = calcular(cenario.largura(), cenario.altura(), cenario.mapa(), true,
                        medidasDoToqueHorizontal(fator, cenario.alvoMinimo()));

                assertFalse(layout.emRetrato());
                assertFalse(layout.usaReserva(), "reserva no fator " + fator);
                assertFalse(layout.exibeAtalhos());
                assertRetangulo(layout.mapa(), cenario.mapa().x(), cenario.mapa().y(),
                        cenario.mapa().largura(), cenario.mapa().altura());
                assertTrue(layout.controles().direita() <= layout.mapa().x());
                assertTrue(layout.acoes().x() >= layout.mapa().direita());
                assertSemSobreposicaoComMapa(layout);
                assertAreasDoHudNaoSeSobrepoem(layout);
            }
        }
    }

    @Test
    void jogadorNoToqueHorizontalQuebraOTituloEReduzAsBarrasDentroDaMargem() {
        CenarioHorizontal[] cenarios = {
            new CenarioHorizontal(960f, 600f, new RetanguloDeTela(183f, 3f, 594f, 594f), 36f),
            new CenarioHorizontal(960f, 600f, new RetanguloDeTela(282f, 102f, 396f, 396f), 24f)
        };
        for (CenarioHorizontal cenario : cenarios) {
            for (float fator : new float[] {1f, 1.3f, 1.6f}) {
                float linha = 13.5f * fator;
                MedidasDoJogador jogador = new MedidasDoJogador(
                        2f * linha, linha, 44f * fator);
                MedidasDoHud medidas = medidasDoToqueHorizontal(
                        fator, cenario.alvoMinimo()).comJogador(jogador);
                LayoutDoHud layout = calcular(cenario.largura(), cenario.altura(),
                        cenario.mapa(), true, medidas);

                assertFalse(layout.usaReserva(), "reserva no fator " + fator
                        + " para mapa " + cenario.mapa());
                assertTrue(layout.tituloDoJogador().estaDentroDe(layout.jogador()));
                assertTrue(layout.tituloDoJogador().altura() >= jogador.alturaDoTitulo());
                assertTrue(layout.linhaDoCasco().estaDentroDe(layout.jogador()));
                assertTrue(layout.linhaDosPontos().estaDentroDe(layout.jogador()));
                assertFalse(layout.tituloDoJogador().sobrepoe(layout.linhaDoCasco()));
                assertFalse(layout.linhaDoCasco().sobrepoe(layout.linhaDosPontos()));
                assertEquals(4f * layout.escala(),
                        layout.jogador().y() - layout.rodapeEsquerdo().topo(), 0.001f);
                RetanguloDeTela anterior = null;
                for (int i = 0; i < 3; i++) {
                    RetanguloDeTela barra = layout.segmentoDoCasco(i, 3);
                    assertTrue(barra.estaDentroDe(layout.areaDasBarrasDoCasco()));
                    assertTrue(barra.direita() <= layout.jogador().direita()
                            - 16f * layout.escala() + 0.001f);
                    if (anterior != null) {
                        assertFalse(anterior.sobrepoe(barra));
                    }
                    anterior = barra;
                }
            }
        }
    }

    @Test
    void textosComFatorUmPontoSeisNaoSobrepoemOMapaVertical() {
        RetanguloDeTela mapa = new RetanguloDeTela(0f, 204f, 540f, 792f);
        MedidasDoHud medidas = new MedidasDoHud(
                16f, 32f, 45f, 0, 0f, false, true);
        LayoutDoHud layout = calcular(540f, 1200f, mapa, true, medidas);

        assertFalse(layout.usaReserva());
        assertFalse(layout.exibeAtalhos());
        assertTrue(layout.textosCabemSemTruncar());
        assertFalse(layout.piloto().sobrepoe(layout.objetivo()));
        assertFalse(layout.piloto().sobrepoe(layout.areaUtilDoMapa()));
        assertFalse(layout.objetivo().sobrepoe(layout.areaUtilDoMapa()));
        assertFalse(layout.areaUtilDoMapa().sobrepoe(layout.controles()));
    }

    @Test
    void toqueVerticalReservaAlturaRealParaDuasLinhasChipsEAlvosEm540x1200() {
        MedidasDoHud medidas = medidasDoToqueComFatorUmPontoSeis(72f);
        LayoutDoHud layout = calcular(540f, 1200f,
                new RetanguloDeTela(0f, 320f, 540f, 540f), true, medidas);

        assertFalse(layout.usaReserva());
        assertTrue(layout.jogador().altura() >= 2f * medidas.alturaDoRotulo());
        assertTrue(layout.fichaDoObjetivo(0).altura()
                >= medidas.alturaDaLinhaDoTexto() + medidas.alturaDaLinhaPequena());
        assertTrue(layout.controles().altura() >= 3f * medidas.alvoMinimo());
        float folgaDosControles = Math.max(8f * layout.escala(), medidas.alvoMinimo() / 6f);
        assertTrue(layout.controles().altura() >= 3f * Math.max(76f, medidas.alvoMinimo())
                + 2f * folgaDosControles + 32f * layout.escala());
        assertFalse(layout.linhaPrincipalDoJogador().sobrepoe(layout.linhaSecundariaDoJogador()));
        assertFalse(layout.inicioDaLinhaPrincipalDoJogador()
                .sobrepoe(layout.fimDaLinhaPrincipalDoJogador()));
        assertFalse(layout.inicioDaLinhaSecundariaDoJogador()
                .sobrepoe(layout.fimDaLinhaSecundariaDoJogador()));
        assertTrue(layout.linhaPrincipalDoJogador().estaDentroDe(layout.jogador()));
        assertTrue(layout.linhaSecundariaDoJogador().estaDentroDe(layout.jogador()));
        assertFalse(layout.jogador().sobrepoe(layout.objetivo()));
        assertFalse(layout.objetivo().sobrepoe(layout.areaUtilDoMapa()));
        assertFalse(layout.areaUtilDoMapa().sobrepoe(layout.controles()));
    }

    @Test
    void toqueVerticalReservaAlturaRealSemSobreporEm540x895() {
        MedidasDoHud medidas = medidasDoToqueComFatorUmPontoSeis(72f);
        LayoutDoHud layout = calcular(540f, 895f,
                new RetanguloDeTela(0f, 230f, 540f, 540f), true, medidas);

        assertFalse(layout.usaReserva());
        assertTrue(layout.fichaDoObjetivo(1).altura()
                >= medidas.alturaDaLinhaDoTexto() + medidas.alturaDaLinhaPequena());
        assertFalse(layout.piloto().sobrepoe(layout.areaUtilDoMapa()));
        assertFalse(layout.areaUtilDoMapa().sobrepoe(layout.controles()));
    }

    @Test
    void usaColunasLivresSemCobrirMapaEm1280x720E1920x1080() {
        LayoutDoHud hd = calcular(1280f, 720f, new RetanguloDeTela(280f, 0f, 720f, 720f), false);
        LayoutDoHud fullHd = calcular(1920f, 1080f, new RetanguloDeTela(564f, 144f, 792f, 792f), false);

        assertEquals(220f, LayoutDoHud.LARGURA_MINIMA_DA_COLUNA, 0.001f);
        assertEquals(244f, hd.larguraDaColuna(), 0.001f);
        assertEquals(510f, fullHd.larguraDaColuna(), 0.001f);
        assertFalse(hd.usaReserva());
        assertFalse(fullHd.usaReserva());
        assertSemSobreposicaoComMapa(hd);
        assertSemSobreposicaoComMapa(fullHd);
        assertTrue(hd.textosCabemSemTruncar());
        assertTrue(fullHd.textosCabemSemTruncar());
        assertTrue(hd.fichasDoObjetivoSaoVerticais());
    }

    @Test
    void usaFaixasLivresSemCobrirMapaNemControlesEm540x1200() {
        LayoutDoHud layout = calcular(540f, 1200f, new RetanguloDeTela(0f, 204f, 540f, 792f), true);

        assertFalse(layout.usaReserva());
        assertSemSobreposicaoComMapa(layout);
        assertTrue(layout.textosCabemSemTruncar());
        for (RetanguloDeTela painel : layout.areasDoHud(true, true)) {
            if (painel != layout.controles()) {
                assertFalse(painel.sobrepoe(layout.controles()));
            }
        }
    }

    @Test
    void acionaReservaQuandoAsColunasSaoEstreitasDemais() {
        LayoutDoHud layout = calcular(1000f, 720f, new RetanguloDeTela(180f, 0f, 640f, 720f), false);

        assertTrue(layout.usaReserva());
    }

    @Test
    void posicionaOsChipsAbaixoDoTextoDoObjetivoComUmaEDuasLinhas() {
        RetanguloDeTela mapa = new RetanguloDeTela(280f, 0f, 720f, 720f);
        LayoutDoHud umaLinha = calcular(1280f, 720f, mapa, false,
                new MedidasDoHud(14f, 12f, 28f, 5, 18f));
        LayoutDoHud duasLinhas = calcular(1280f, 720f, mapa, false,
                new MedidasDoHud(14f, 24f, 28f, 5, 18f));

        assertFalse(umaLinha.textoDoObjetivo().sobrepoe(umaLinha.fichaDoObjetivo(0)));
        assertFalse(duasLinhas.textoDoObjetivo().sobrepoe(duasLinhas.fichaDoObjetivo(0)));
        assertTrue(umaLinha.fichaDoObjetivo(0).topo() < umaLinha.textoDoObjetivo().y());
        assertTrue(duasLinhas.fichaDoObjetivo(0).topo() < duasLinhas.textoDoObjetivo().y());
        assertEquals(12f, duasLinhas.objetivo().altura() - umaLinha.objetivo().altura(), 0.001f);
    }

    @Test
    void ajustaAAlturaDosCartoesAoConteudoEUsaOMesmoEspacamento() {
        RetanguloDeTela mapa = new RetanguloDeTela(280f, 0f, 720f, 720f);
        LayoutDoHud curto = calcular(1280f, 720f, mapa, false,
                new MedidasDoHud(14f, 12f, 28f, 4, 18f));
        LayoutDoHud longo = calcular(1280f, 720f, mapa, false,
                new MedidasDoHud(14f, 12f, 70f, 5, 36f));

        assertEquals(42f, longo.piloto().altura() - curto.piloto().altura(), 0.001f);
        assertTrue(longo.rodapeDireito().altura() > curto.rodapeDireito().altura());
        assertEquals(curto.piloto().y() - curto.objetivo().topo(),
                curto.radar().y() - curto.rodapeDireito().topo(), 0.001f);
        assertTrue(curto.rodapeEsquerdo().estaDentroDe(curto.piloto()));
    }

    @Test
    void preservaORetanguloDoMapaHorizontalAntesEDepoisDoLayoutMedido() {
        RetanguloDeTela mapaAtual = new RetanguloDeTela(280f, 0f, 720f, 720f);
        LayoutDoHud antes = calcular(1280f, 720f, mapaAtual, false);
        LayoutDoHud depois = calcular(1280f, 720f, mapaAtual, false,
                new MedidasDoHud(14f, 24f, 56f, 5, 28f));

        assertRetangulo(depois.mapa(), antes.mapa().x(), antes.mapa().y(),
                antes.mapa().largura(), antes.mapa().altura());
    }

    @Test
    void modoToqueExpoeAreaUtilEntreFaixaSuperiorEControles() {
        LayoutDoHud layout = calcular(540f, 1200f,
                new RetanguloDeTela(0f, 204f, 540f, 792f), true,
                new MedidasDoHud(10f, 10f, 24f, 0, 16f));

        assertEquals(layout.controles().topo(), layout.areaUtilDoMapa().y(), 0.001f);
        assertEquals(layout.objetivo().y(), layout.areaUtilDoMapa().topo(), 0.001f);
        assertFalse(layout.areaUtilDoMapa().sobrepoe(layout.controles()));
        assertFalse(layout.areaUtilDoMapa().sobrepoe(layout.objetivo()));
    }

    @Test
    void modoToqueUsaFaixasForaDaAreaUtilELevaOAvisoParaOTopoDoMapa() {
        LayoutDoHud layout = calcular(540f, 1200f,
                new RetanguloDeTela(0f, 204f, 540f, 792f), true,
                new MedidasDoHud(10f, 10f, 24f, 0, 22f, true, true));
        RetanguloDeTela tela = new RetanguloDeTela(0f, 0f, 540f, 1200f);

        assertTrue(layout.faixaSuperior().estaDentroDe(tela));
        assertTrue(layout.faixaInferior().estaDentroDe(tela));
        assertEquals(layout.areaUtilDoMapa().topo(), layout.faixaSuperior().y(), 0.001f);
        assertEquals(layout.areaUtilDoMapa().y(), layout.faixaInferior().topo(), 0.001f);
        assertTrue(layout.aviso().estaDentroDe(layout.areaUtilDoMapa()));
        assertEquals(layout.areaUtilDoMapa().topo() - 8f * layout.escala(),
                layout.aviso().topo(), 0.001f);
        assertFalse(layout.aviso().sobrepoe(layout.objetivo()));
        assertFalse(layout.aviso().sobrepoe(layout.controles()));
    }

    @Test
    void toqueHorizontalDoTabletComCelulaGrandeNaoSobrepoeHudNemControles() {
        // Tablet 2560x1600, densidade 2.0: mundo 960x600, celula 144px, mapa 1584px.
        // Em unidades do mundo: 1584 / (2560/960) = 594; centrado: x = (960-594)/2 = 183, y = 3.
        RetanguloDeTela mapa = new RetanguloDeTela(183f, 3f, 594f, 594f);
        // alvoMinimo para tablet: 48dp * 2.0 / (2560/960) = 36
        for (float fator : new float[] {1f, 1.3f, 1.6f}) {
            MedidasDoHud medidas = medidasDoToqueHorizontal(fator, 36f);
            LayoutDoHud layout = calcular(960f, 600f, mapa, true, medidas);

            assertFalse(layout.emRetrato());
            assertFalse(layout.usaReserva(), "reserva no fator " + fator);
            assertTrue(layout.controles().direita() <= layout.mapa().x(),
                    "controles cobrem o mapa no fator " + fator);
            assertTrue(layout.acoes().x() >= layout.mapa().direita(),
                    "acoes cobrem o mapa no fator " + fator);
            assertSemSobreposicaoComMapa(layout);
            assertAreasDoHudNaoSeSobrepoem(layout);
        }
    }

    @Test
    void contadorDaCampanhaCabeNaLinhaDoRotuloNoCelularNotebookETablet() {
        // Larguras reais da fonte de rótulo (Chakra Petch 30 px, escala de uso 0,5):
        // "OBJETIVO" = 70,5 e "Faltam 00" = 69 unidades, multiplicadas pela escala do HUD e pelo fator de texto.
        assertContadorNaLinhaDoRotulo(calcular(540f, 1200f,
                new RetanguloDeTela(0f, 320f, 540f, 540f), true,
                medidasDoToqueComFatorUmPontoSeis(72f)), 1.6f, "celular 540x1200");
        assertContadorNaLinhaDoRotulo(calcular(540f, 895f,
                new RetanguloDeTela(0f, 230f, 540f, 540f), true,
                medidasDoToqueComFatorUmPontoSeis(72f)), 1.6f, "celular 540x895");
        assertContadorNaLinhaDoRotulo(calcular(1280f, 720f,
                new RetanguloDeTela(280f, 0f, 720f, 720f), false), 1f, "notebook 1280x720");
        assertContadorNaLinhaDoRotulo(calcular(1920f, 1080f,
                new RetanguloDeTela(564f, 144f, 792f, 792f), false), 1f, "notebook 1920x1080");
        assertContadorNaLinhaDoRotulo(calcular(960f, 600f,
                new RetanguloDeTela(183f, 3f, 594f, 594f), true,
                medidasDoToqueHorizontal(1f, 36f)), 1f, "tablet com fator 1");
    }

    @Test
    void contadorVaiParaAFraseQuandoNaoCabeAoLadoDoRotulo() {
        for (float fator : new float[] {1.3f, 1.6f}) {
            LayoutDoHud tablet = calcular(960f, 600f, new RetanguloDeTela(183f, 3f, 594f, 594f), true,
                    medidasDoToqueHorizontal(fator, 36f));
            float fonte = tablet.escala() * fator;

            assertFalse(tablet.usaReserva());
            assertFalse(tablet.contadorCabeNaLinhaDoRotulo(70.5f * fonte, 69f * fonte),
                    "fator " + fator);
        }

        LayoutDoHud reserva = calcular(1000f, 720f, new RetanguloDeTela(180f, 0f, 640f, 720f), false);
        assertTrue(reserva.usaReserva());
        assertFalse(reserva.contadorCabeNaLinhaDoRotulo(1f, 1f));
    }

    @Test
    void fraseComContadorNoTabletRealContinuaNoLayoutDeColunas() {
        // Tablet 2560x1600 usa fator de texto 1,3 (piso de tablet). Com o contador no fim,
        // a frase da campanha ocupa até 4 linhas na coluna de 156 unidades.
        float fator = 1.3f;
        float texto = 14.2f * fator;
        MedidasDoHud quatroLinhas = new MedidasDoHud(13.5f * fator, 4f * texto, 6f * 13.5f * fator,
                0, texto, true, true, texto, 11.1f * fator, 36f);
        LayoutDoHud layout = calcular(960f, 600f, new RetanguloDeTela(183f, 3f, 594f, 594f), true,
                quatroLinhas);

        assertFalse(layout.usaReserva());
        assertTrue(layout.textoDoObjetivo().estaDentroDe(layout.objetivo()));
        for (int i = 0; i < 3; i++) {
            assertFalse(layout.textoDoObjetivo().sobrepoe(layout.fichaDoObjetivo(i)));
        }
        assertSemSobreposicaoComMapa(layout);
        assertAreasDoHudNaoSeSobrepoem(layout);
    }

    private static void assertContadorNaLinhaDoRotulo(LayoutDoHud layout, float fator, String cenario) {
        float fonte = layout.escala() * fator;
        float rotulo = 70.5f * fonte;
        float largura = 69f * fonte;
        assertFalse(layout.usaReserva(), "reserva em " + cenario);
        assertTrue(layout.contadorCabeNaLinhaDoRotulo(rotulo, largura), "não cabe em " + cenario);
        RetanguloDeTela contador = layout.contadorDoObjetivo(largura);
        assertTrue(contador.estaDentroDe(layout.objetivo()), "fora do painel em " + cenario);
        assertTrue(contador.x() >= layout.objetivo().x() + 16f * layout.escala() + rotulo,
                "cobre o rótulo em " + cenario);
        assertFalse(contador.sobrepoe(layout.textoDoObjetivo()), "cobre a frase em " + cenario);
        for (int i = 0; i < 3; i++) {
            assertFalse(contador.sobrepoe(layout.fichaDoObjetivo(i)),
                    "cobre a ficha " + i + " em " + cenario);
        }
    }

    private static LayoutDoHud calcular(float largura, float altura, RetanguloDeTela mapa, boolean toque) {
        return LayoutDoHud.calcular(largura, altura, CELULAS, toque, MargensSeguras.NENHUMA, mapa);
    }

    private static LayoutDoHud calcular(float largura, float altura, RetanguloDeTela mapa, boolean toque,
            MedidasDoHud medidas) {
        return LayoutDoHud.calcular(largura, altura, CELULAS, toque, MargensSeguras.NENHUMA, mapa, medidas);
    }

    private static MedidasDoHud medidasDoToqueComFatorUmPontoSeis(float alvoMinimo) {
        return new MedidasDoHud(21.6f, 22.7f, 0f, 0, 0f, false, true,
                22.7f, 17.8f, alvoMinimo);
    }

    private static MedidasDoHud medidasDoToqueHorizontal(float fator, float alvoMinimo) {
        float rotulo = 13.5f * fator;
        float texto = 14.2f * fator;
        return new MedidasDoHud(rotulo, 2f * texto, 6f * rotulo,
                0, texto, true, true, texto, 11.1f * fator, alvoMinimo);
    }

    private static void assertSemSobreposicaoComMapa(LayoutDoHud layout) {
        List<RetanguloDeTela> areas = layout.areasDoHud(true, true);
        for (RetanguloDeTela painel : areas) {
            assertFalse(painel.sobrepoe(layout.mapa()), painel + " cobre o mapa");
        }
    }

    private static void assertAreasDoHudNaoSeSobrepoem(LayoutDoHud layout) {
        List<RetanguloDeTela> areas = layout.areasDoHud(true, true);
        for (int i = 0; i < areas.size(); i++) {
            for (int j = i + 1; j < areas.size(); j++) {
                assertFalse(areas.get(i).sobrepoe(areas.get(j)),
                        areas.get(i) + " sobrepoe " + areas.get(j));
            }
        }
    }

    private static void assertRetangulo(RetanguloDeTela atual, float x, float y, float largura, float altura) {
        assertEquals(x, atual.x(), 0.001f);
        assertEquals(y, atual.y(), 0.001f);
        assertEquals(largura, atual.largura(), 0.001f);
        assertEquals(altura, atual.altura(), 0.001f);
    }

    private record CenarioHorizontal(float largura, float altura, RetanguloDeTela mapa, float alvoMinimo) {
    }
}
