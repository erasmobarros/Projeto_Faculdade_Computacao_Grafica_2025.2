# Estrutura de Dados Face-Vértice e Leitor de Arquivos OFF

Implementação em Java da estrutura de dados **Face-Vértice** (*Face-Vertex*) para representação de malhas poligonais tridimensionais (triangulares, quadrilaterais e mistas) e leitura de arquivos no formato **Object File Format (`.off`)**.

## Estrutura do Projeto

```text
Projeto CG 2025.2/
├── src/
│   ├── Vertice.java      # Representação imutável de um ponto 3D (x, y, z)
│   ├── Face.java         # Face poligonal (triângulo ou quadrilátero) via índices de vértices
│   ├── Malha.java        # Estrutura Face-Vértice com consultas topológicas e classificação
│   ├── LeitorOFF.java    # Parser e validador de arquivos no formato .off
│   ├── Main.java         # Ponto de entrada para leitura e resumo das malhas
│   └── TesteMalha.java   # Suíte de testes automatizados (casos válidos e de erro)
├── triangles.off         # Malha triangular de exemplo
├── hand-hybrid.off       # Malha mista (triângulos e quadriláteros)
└── README.md
```

## Decisões de Projeto e Complexidade

* **Separação de responsabilidades:** `LeitorOFF` isola toda a leitura de E/S, remoção de comentários (`#`) e validação sintática, mantendo `Malha`, `Face` e `Vertice` focados apenas na topologia.
* **Integridade e imutabilidade:** `Vertice` é implementado como `record`, `Face` realiza cópia defensiva dos índices e `Malha` valida no construtor se todas as referências de vértices estão dentro dos limites válidos.

| Operação | Método em `Malha` | Complexidade | Observação |
| :--- | :--- | :---: | :--- |
| Vértices de uma face | `getVerticesDaFace(int)` | $O(1)$ | Acesso direto aos 3 ou 4 índices armazenados na face |
| Faces incidentes a um vértice | `getFacesDoVertice(int)` | $O(F)$ | Requer varredura na lista de faces, pois vértices não apontam de volta para faces |
| Contagem de polígonos | `contarTriangulos()` / `contarQuadrilateros()` | $O(F)$ | Percorre todas as faces da malha |

## Como Executar

### Requisitos
* **JDK 17** ou superior.

### Pelo IntelliJ IDEA
1. Certifique-se de que `triangles.off` e `hand-hybrid.off` estejam na pasta raiz do projeto.
2. Abra `src/Main.java` e clique no ícone **Run** (`▶`) ao lado do método `main`.
3. Para rodar a suíte de validação, abra `src/TesteMalha.java` e execute o método `main`.

### Pelo Terminal
Na pasta raiz do projeto, execute:

```bash
javac -d out src/*.java
java -cp out Main
```

Para executar os testes automatizados:

```bash
java -cp out TesteMalha
```

## Resultados Obtidos nas Malhas de Teste

| Arquivo | Vértices | Faces | Triângulos | Quadriláteros | Classificação |
| :--- | :---: | :---: | :---: | :---: | :--- |
| `triangles.off` | 4 | 2 | 2 | 0 | Triangular |
| `hand-hybrid.off` | 6.207 | 4.345 | 415 | 3.930 | Mista |