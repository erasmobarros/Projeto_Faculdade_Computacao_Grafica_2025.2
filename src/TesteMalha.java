import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Suíte de testes automatizados para validar a estrutura Face-Vértice e o LeitorOFF.
 */
public class TesteMalha {

    @FunctionalInterface
    private interface AcaoComExcecao {
        void executar() throws Exception;
    }

    public static void main(String[] args) throws Exception {
        int executados = 0;

        testarTrianglesOff();
        System.out.println("[PASSOU] 1. Leitura e topologia de triangles.off");
        executados++;

        testarHandHybridOff();
        System.out.println("[PASSOU] 2. Leitura e classificação de hand-hybrid.off");
        executados++;

        testarComentariosELinhasEmBranco();
        System.out.println("[PASSOU] 3. Arquivo OFF com comentários (#), espaços extras e malha quadrilateral");
        executados++;

        testarCabecalhoInvalido();
        System.out.println("[PASSOU] 4. Rejeição de cabeçalho inválido");
        executados++;

        testarPoligonoNaoSuportado();
        System.out.println("[PASSOU] 5. Rejeição de polígono com 5 vértices (pentágono)");
        executados++;

        testarIndiceForaDoIntervalo();
        System.out.println("[PASSOU] 6. Rejeição de índice de vértice inexistente");
        executados++;

        testarArquivoTruncado();
        System.out.println("[PASSOU] 7. Rejeição de arquivo incompleto/truncado");
        executados++;

        testarInvariantesDoModelo();
        System.out.println("[PASSOU] 8. Validação defensiva direta nas classes Face e Malha");
        executados++;

        System.out.println("==========================================");
        System.out.println("SUCESSO: Todos os " + executados + " testes passaram!");
    }

    private static void testarTrianglesOff() throws IOException {
        Malha malha = LeitorOFF.lerArquivo("triangles.off");

        verificarIgual(4, malha.getQuantidadeVertices(), "Quantidade de vértices em triangles.off");
        verificarIgual(2, malha.getQuantidadeFaces(), "Quantidade de faces em triangles.off");
        verificarIgual(2, malha.contarTriangulos(), "Contagem de triângulos em triangles.off");
        verificarIgual(0, malha.contarQuadrilateros(), "Contagem de quadriláteros em triangles.off");
        verificarIgual("Triangular", malha.getTipoMalha(), "Tipo da malha triangles.off");

        List<Vertice> verticesFace0 = malha.getVerticesDaFace(0);
        verificarIgual(3, verticesFace0.size(), "Face 0 deve ter 3 vértices");
        verificarIgual(new Vertice(0.0, 0.0, 0.0), verticesFace0.get(0), "V0 da Face 0");
        verificarIgual(new Vertice(1.0, 0.0, 0.0), verticesFace0.get(1), "V1 da Face 0");
        verificarIgual(new Vertice(0.5, 1.0, 0.0), verticesFace0.get(2), "V2 da Face 0");

        // Vértice 1 é compartilhado pelos dois triângulos; Vértice 0 pertence apenas ao primeiro
        verificarIgual(2, malha.getFacesDoVertice(1).size(), "Vértice 1 deve ter 2 faces incidentes");
        verificarIgual(1, malha.getFacesDoVertice(0).size(), "Vértice 0 deve ter 1 face incidente");
    }

    private static void testarHandHybridOff() throws IOException {
        Malha malha = LeitorOFF.lerArquivo("hand-hybrid.off");

        verificarIgual(6207, malha.getQuantidadeVertices(), "Quantidade de vértices em hand-hybrid.off");
        verificarIgual(4345, malha.getQuantidadeFaces(), "Quantidade de faces em hand-hybrid.off");
        verificarIgual(415, malha.contarTriangulos(), "Contagem de triângulos em hand-hybrid.off");
        verificarIgual(3930, malha.contarQuadrilateros(), "Contagem de quadriláteros em hand-hybrid.off");
        verificarIgual("Mista", malha.getTipoMalha(), "Tipo da malha hand-hybrid.off");
        verificarIgual(
                malha.getQuantidadeFaces(),
                malha.contarTriangulos() + malha.contarQuadrilateros(),
                "Soma de triângulos e quadriláteros deve igualar o total de faces"
        );
    }

    private static void testarComentariosELinhasEmBranco() throws IOException {
        String offQuadComComentarios = """
            # Comentário antes do cabeçalho
            OFF # comentário na linha do cabeçalho

            # 4 vértices e 1 quadrilátero
            4   1   0

            0.0 0.0 0.0   # v0
            1.0 0.0 0.0   # v1
            1.0 1.0 0.0   # v2
            0.0 1.0 0.0   # v3

            # Face quadrilateral
            4 0 1 2 3
            """;

        Malha malha = lerOffTemporario(offQuadComComentarios);
        verificarIgual(4, malha.getQuantidadeVertices(), "Vértices lidos com comentários");
        verificarIgual(1, malha.getQuantidadeFaces(), "Faces lidas com comentários");
        verificarIgual(1, malha.contarQuadrilateros(), "Deve identificar 1 quadrilátero");
        verificarIgual("Quadrilateral", malha.getTipoMalha(), "Tipo deve ser Quadrilateral");
    }

    private static void testarCabecalhoInvalido() {
        String offInvalido = """
            PLY
            3 1 0
            0 0 0
            1 0 0
            0 1 0
            3 0 1 2
            """;

        esperarExcecao(IOException.class, () -> lerOffTemporario(offInvalido), "Cabeçalho PLY");
    }

    private static void testarPoligonoNaoSuportado() {
        String offPentagono = """
            OFF
            5 1 0
            0 0 0
            1 0 0
            2 1 0
            1 2 0
            0 1 0
            5 0 1 2 3 4
            """;

        esperarExcecao(IOException.class, () -> lerOffTemporario(offPentagono), "Face com 5 vértices");
    }

    private static void testarIndiceForaDoIntervalo() {
        String offIndiceInvalido = """
            OFF
            3 1 0
            0 0 0
            1 0 0
            0 1 0
            3 0 1 3
            """;

        esperarExcecao(IOException.class, () -> lerOffTemporario(offIndiceInvalido), "Índice 3 em malha de 3 vértices");
    }

    private static void testarArquivoTruncado() {
        String offIncompleto = """
            OFF
            4 1 0
            0 0 0
            1 0 0
            """;

        esperarExcecao(IOException.class, () -> lerOffTemporario(offIncompleto), "Arquivo com vértices faltando");
    }

    private static void testarInvariantesDoModelo() {
        // Face com apenas 2 vértices
        esperarExcecao(IllegalArgumentException.class, () -> new Face(0, 1), "Face com 2 vértices");

        // Malha construída diretamente com índice negativo
        List<Vertice> vertices = List.of(new Vertice(0, 0, 0), new Vertice(1, 0, 0), new Vertice(0, 1, 0));
        List<Face> facesInvalidas = List.of(new Face(0, -1, 2));
        esperarExcecao(IllegalArgumentException.class, () -> new Malha(vertices, facesInvalidas), "Malha com índice -1");
    }

    // --- Métodos auxiliares ---

    private static Malha lerOffTemporario(String conteudo) throws IOException {
        Path arquivoTemp = Files.createTempFile("teste-malha-", ".off");
        try {
            Files.writeString(arquivoTemp, conteudo, StandardCharsets.UTF_8);
            return LeitorOFF.lerArquivo(arquivoTemp.toString());
        } finally {
            Files.deleteIfExists(arquivoTemp);
        }
    }

    private static void verificarIgual(Object esperado, Object atual, String mensagem) {
        if (!esperado.equals(atual)) {
            throw new AssertionError(
                    String.format("%s -> Esperado: <%s>, mas foi: <%s>", mensagem, esperado, atual)
            );
        }
    }

    private static void esperarExcecao(Class<? extends Exception> tipoEsperado, AcaoComExcecao acao, String caso) {
        try {
            acao.executar();
            throw new AssertionError(
                    "Falha no caso '" + caso + "': esperava " + tipoEsperado.getSimpleName() + ", mas nenhuma exceção ocorreu."
            );
        } catch (Exception e) {
            if (!tipoEsperado.isInstance(e)) {
                throw new AssertionError(
                        "Falha no caso '" + caso + "': esperava " + tipoEsperado.getSimpleName()
                                + ", mas lançou " + e.getClass().getSimpleName() + " (" + e.getMessage() + ")"
                );
            }
        }
    }
}