import java.util.Arrays;

/**
 * Representa uma face poligonal na estrutura Face-Vértice.
 * Armazena apenas os índices que referenciam a lista de vértices da malha.
 * Suporta triângulos (3 índices) e quadriláteros (4 índices).
 */
public class Face {

    private final int[] indicesVertices;

    /**
     * Constrói uma face a partir de 3 ou 4 índices de vértices.
     *
     * @param indicesVertices índices dos vértices (base 0)
     * @throws IllegalArgumentException se a quantidade de vértices não for 3 nem 4
     */
    public Face(int... indicesVertices) {
        if (indicesVertices == null || (indicesVertices.length != 3 && indicesVertices.length != 4)) {
            int qtd = (indicesVertices == null) ? 0 : indicesVertices.length;
            throw new IllegalArgumentException(
                    "Face inválida: esperado 3 (triângulo) ou 4 (quadrilátero) vértices, recebido " + qtd
            );
        }
        // Cópia defensiva para impedir alterações externas no array interno
        this.indicesVertices = Arrays.copyOf(indicesVertices, indicesVertices.length);
    }

    public int getQuantidadeVertices() {
        return indicesVertices.length;
    }

    public boolean isTriangulo() {
        return indicesVertices.length == 3;
    }

    public boolean isQuadrilatero() {
        return indicesVertices.length == 4;
    }

    public int getIndiceVertice(int posicao) {
        return indicesVertices[posicao];
    }

    public int[] getIndicesVertices() {
        return Arrays.copyOf(indicesVertices, indicesVertices.length);
    }

    @Override
    public String toString() {
        return "Face" + Arrays.toString(indicesVertices);
    }
}