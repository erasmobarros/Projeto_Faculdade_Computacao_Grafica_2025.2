import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Implementação da estrutura de dados Face-Vértice.
 * Mantém uma lista global de vértices e uma lista de faces que apontam
 * para esses vértices por meio de seus índices.
 */
public class Malha {

    private final List<Vertice> vertices;
    private final List<Face> faces;

    /**
     * Constrói uma malha validando a integridade topológica dos índices.
     *
     * @param vertices lista de vértices da malha
     * @param faces    lista de faces da malha
     * @throws IllegalArgumentException se alguma face referenciar um índice inexistente
     */
    public Malha(List<Vertice> vertices, List<Face> faces) {
        if (vertices == null || faces == null) {
            throw new IllegalArgumentException("As listas de vértices e faces não podem ser nulas.");
        }

        this.vertices = List.copyOf(vertices);
        this.faces = List.copyOf(faces);

        // Garante que todos os índices apontados pelas faces existem na lista de vértices
        int totalVertices = this.vertices.size();
        for (int i = 0; i < this.faces.size(); i++) {
            Face face = this.faces.get(i);
            for (int indiceVertice : face.getIndicesVertices()) {
                if (indiceVertice < 0 || indiceVertice >= totalVertices) {
                    throw new IllegalArgumentException(
                            String.format("Face %d referencia vértice inválido: %d (intervalo válido: 0 a %d)",
                                    i, indiceVertice, totalVertices - 1)
                    );
                }
            }
        }
    }

    public List<Vertice> getVertices() {
        return vertices;
    }

    public List<Face> getFaces() {
        return faces;
    }

    public int getQuantidadeVertices() {
        return vertices.size();
    }

    public int getQuantidadeFaces() {
        return faces.size();
    }

    /**
     * Retorna os objetos Vertice que compõem uma determinada face.
     * Complexidade: O(1) amortizado (3 ou 4 acessos diretos por índice).
     */
    public List<Vertice> getVerticesDaFace(int indiceFace) {
        if (indiceFace < 0 || indiceFace >= faces.size()) {
            throw new IndexOutOfBoundsException("Índice de face fora do intervalo: " + indiceFace);
        }

        Face face = faces.get(indiceFace);
        List<Vertice> resultado = new ArrayList<>(face.getQuantidadeVertices());
        for (int idx : face.getIndicesVertices()) {
            resultado.add(vertices.get(idx));
        }
        return Collections.unmodifiableList(resultado);
    }

    /**
     * Conta quantas faces da malha são triângulos.
     */
    public int contarTriangulos() {
        int total = 0;
        for (Face face : faces) {
            if (face.isTriangulo()) {
                total++;
            }
        }
        return total;
    }

    /**
     * Conta quantas faces da malha são quadriláteros.
     */
    public int contarQuadrilateros() {
        int total = 0;
        for (Face face : faces) {
            if (face.isQuadrilatero()) {
                total++;
            }
        }
        return total;
    }

    /**
     * Classifica a malha de acordo com os polígonos presentes.
     */
    public String getTipoMalha() {
        if (faces.isEmpty()) {
            return "Vazia";
        }
        int triangulos = contarTriangulos();
        int quadrilateros = contarQuadrilateros();

        if (triangulos > 0 && quadrilateros == 0) {
            return "Triangular";
        } else if (quadrilateros > 0 && triangulos == 0) {
            return "Quadrilateral";
        } else {
            return "Mista";
        }
    }

    /**
     * Lista todas as faces incidentes a um determinado vértice.
     * Na estrutura Face-Vértice pura, essa consulta exige percorrer todas as faces: O(F).
     */
    public List<Face> getFacesDoVertice(int indiceVertice) {
        if (indiceVertice < 0 || indiceVertice >= vertices.size()) {
            throw new IndexOutOfBoundsException("Índice de vértice fora do intervalo: " + indiceVertice);
        }

        List<Face> incidentes = new ArrayList<>();
        for (Face face : faces) {
            for (int idx : face.getIndicesVertices()) {
                if (idx == indiceVertice) {
                    incidentes.add(face);
                    break; // Evita adicionar a mesma face duas vezes
                }
            }
        }
        return Collections.unmodifiableList(incidentes);
    }
}