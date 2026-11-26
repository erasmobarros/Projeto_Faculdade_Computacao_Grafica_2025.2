import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Responsável por ler arquivos no formato Object File Format (.off)
 * e construir uma instância validada de Malha.
 */
public class LeitorOFF {

    /**
     * Lê um arquivo OFF a partir do caminho informado.
     *
     * @param caminhoArquivo caminho para o arquivo .off
     * @return objeto Malha populado
     * @throws IOException se houver falha de leitura ou erro de sintaxe/validação no formato OFF
     */
    public static Malha lerArquivo(String caminhoArquivo) throws IOException {
        Path path = Path.of(caminhoArquivo);

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            // 1. Validar assinatura "OFF"
            String cabecalho = proximaLinhaValida(reader);
            if (cabecalho == null || !cabecalho.equals("OFF")) {
                throw new IOException("Cabeçalho inválido: esperado 'OFF', encontrado '" + cabecalho + "'.");
            }

            // 2. Ler contagens: NumeroPontos NumeroFaces NumeroArestas
            String linhaContagens = proximaLinhaValida(reader);
            if (linhaContagens == null) {
                throw new IOException("Arquivo OFF incompleto: linha de contagens ausente.");
            }

            String[] partesContagem = linhaContagens.split("\\s+");
            if (partesContagem.length != 3) {
                throw new IOException("Linha de contagens inválida: esperado 3 valores, encontrado '" + linhaContagens + "'.");
            }

            int numVertices;
            int numFaces;
            try {
                numVertices = Integer.parseInt(partesContagem[0]);
                numFaces = Integer.parseInt(partesContagem[1]);
                Integer.parseInt(partesContagem[2]); // valida o terceiro inteiro (geralmente 0)
            } catch (NumberFormatException e) {
                throw new IOException("Contagens inválidas no cabeçalho: '" + linhaContagens + "'.", e);
            }

            if (numVertices < 0 || numFaces < 0) {
                throw new IOException("Número de vértices e faces não pode ser negativo.");
            }

            // 3. Ler coordenadas dos vértices (x y z)
            List<Vertice> vertices = new ArrayList<>(numVertices);
            for (int i = 0; i < numVertices; i++) {
                String linhaVertice = proximaLinhaValida(reader);
                if (linhaVertice == null) {
                    throw new IOException(
                            String.format("Fim de arquivo inesperado: esperado %d vértices, mas lidos apenas %d.", numVertices, i)
                    );
                }

                String[] coords = linhaVertice.split("\\s+");
                if (coords.length != 3) {
                    throw new IOException("Coordenadas inválidas no vértice " + i + ": '" + linhaVertice + "'.");
                }

                try {
                    double x = Double.parseDouble(coords[0]);
                    double y = Double.parseDouble(coords[1]);
                    double z = Double.parseDouble(coords[2]);
                    vertices.add(new Vertice(x, y, z));
                } catch (NumberFormatException e) {
                    throw new IOException("Valor decimal inválido no vértice " + i + ": '" + linhaVertice + "'.", e);
                }
            }

            // 4. Ler definições das faces (n i1 i2 ... in)
            List<Face> faces = new ArrayList<>(numFaces);
            for (int i = 0; i < numFaces; i++) {
                String linhaFace = proximaLinhaValida(reader);
                if (linhaFace == null) {
                    throw new IOException(
                            String.format("Fim de arquivo inesperado: esperado %d faces, mas lidas apenas %d.", numFaces, i)
                    );
                }

                String[] tokens = linhaFace.split("\\s+");
                int qtdVerticesFace;
                try {
                    qtdVerticesFace = Integer.parseInt(tokens[0]);
                } catch (NumberFormatException e) {
                    throw new IOException("Quantidade de vértices inválida na face " + i + ": '" + linhaFace + "'.", e);
                }

                if (qtdVerticesFace != 3 && qtdVerticesFace != 4) {
                    throw new IOException(
                            String.format("Face %d possui %d vértices (suportado apenas 3 ou 4).", i, qtdVerticesFace)
                    );
                }

                if (tokens.length != qtdVerticesFace + 1) {
                    throw new IOException(
                            String.format("Face %d declara %d vértices, mas informou %d índices.", i, qtdVerticesFace, tokens.length - 1)
                    );
                }

                int[] indices = new int[qtdVerticesFace];
                for (int j = 0; j < qtdVerticesFace; j++) {
                    int idx;
                    try {
                        idx = Integer.parseInt(tokens[j + 1]);
                    } catch (NumberFormatException e) {
                        throw new IOException("Índice não numérico na face " + i + ": '" + linhaFace + "'.", e);
                    }

                    if (idx < 0 || idx >= numVertices) {
                        throw new IOException(
                                String.format("Índice fora do intervalo na face %d: %d (deve estar entre 0 e %d).",
                                        i, idx, numVertices - 1)
                        );
                    }
                    indices[j] = idx;
                }

                faces.add(new Face(indices));
            }

            return new Malha(vertices, faces);
        }
    }

    /**
     * Lê a próxima linha útil do arquivo, ignorando linhas em branco e comentários (#).
     */
    private static String proximaLinhaValida(BufferedReader reader) throws IOException {
        String linha;
        while ((linha = reader.readLine()) != null) {
            int posComentario = linha.indexOf('#');
            if (posComentario != -1) {
                linha = linha.substring(0, posComentario);
            }
            linha = linha.trim();
            if (!linha.isEmpty()) {
                return linha;
            }
        }
        return null;
    }
}