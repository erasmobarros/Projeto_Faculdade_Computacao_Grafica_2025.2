import java.util.Locale;

/**
 * Representa um vértice no espaço tridimensional (x, y, z).
 * O uso de 'record' (Java 17+) garante imutabilidade e gera automaticamente
 * construtor, getters (x(), y(), z()), equals() e hashCode().
 */
public record Vertice(double x, double y, double z) {

    @Override
    public String toString() {
        return String.format(Locale.US, "(%.4f, %.4f, %.4f)", x, y, z);
    }
}