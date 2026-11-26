import java.io.IOException;
import java.util.List;

/**
 * Classe principal para carregar os arquivos de teste e exibir o resumo
 * das malhas processadas.
 */
public class Main {

    public static void main(String[] args) {
        String[] arquivos = (args.length > 0)
                ? args
                : new String[]{"triangles.off", "hand-hybrid.off"};

        for (String caminho : arquivos) {
            processarArquivo(caminho);
        }
    }

    private static void processarArquivo(String caminho) {
        System.out.println("==========================================");
        System.out.println("Arquivo: " + caminho);
        try {
            Malha malha = LeitorOFF.lerArquivo(caminho);

            System.out.println("Número de vértices     : " + malha.getQuantidadeVertices());
            System.out.println("Número de faces        : " + malha.getQuantidadeFaces());
            System.out.println("Número de triângulos   : " + malha.contarTriangulos());
            System.out.println("Número de quadriláteros: " + malha.contarQuadrilateros());
            System.out.println("Tipo da malha          : " + malha.getTipoMalha());

            // Demonstração das consultas topológicas na malha menor
            if (malha.getQuantidadeFaces() > 0 && malha.getQuantidadeVertices() > 1) {
                List<Vertice> verticesFace0 = malha.getVerticesDaFace(0);
                List<Face> facesVertice1 = malha.getFacesDoVertice(1);
                System.out.println("Vértices da Face 0     : " + verticesFace0);
                System.out.println("Faces incidentes ao V1 : " + facesVertice1);
            }
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Erro ao processar '" + caminho + "': " + e.getMessage());
        }
    }
}