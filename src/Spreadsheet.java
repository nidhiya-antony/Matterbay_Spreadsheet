import java.util.*;
import java.util.regex.*;

/**
 * Simple spreadsheet backend.
 *
 * Public API:
 *   void setCellValue(String cellId, Object value)
 *   int getCellValue(String cellId)
 *
 * - Supports integer values and formulas that start with '=' and use only '+'.
 * - Cell IDs are case-insensitive (A1, a1 treated the same).
 * - Detects circular references and unset referenced cells.
 */
public class Spreadsheet {
    // store raw cell contents, it can be either Integer or String (for formula starting with '=')
    private final Map<String, Object> cells = new HashMap<>();

    // cell reference pattern for validation
    private static final Pattern CELL_REF = Pattern.compile("^[A-Z]+\\d+$");

    // setter method for inserting/updating cell values
    public void setCellValue(String cellId, Object value) {
        if (cellId == null || cellId.trim().isEmpty()) {
            throw new IllegalArgumentException("Cell ID cannot be null or empty");
        }
        if (value == null) {
            throw new IllegalArgumentException("Value cannot be null");
        }

        String id = normalize(cellId);

        if (!id.matches("^[A-Z]+[0-9]+$")) {
            throw new IllegalArgumentException("Invalid cell ID format: " + cellId);
        }

        if (!(value instanceof Integer) && !(value instanceof String)) {
            throw new IllegalArgumentException("Unsupported value type: " + value.getClass().getName());
        }

        if (value instanceof String) {
            String s = ((String) value).trim();
            if (!s.startsWith("=")) {
                throw new IllegalArgumentException("String values must be formulas starting with '='");
            }
            if (s.length() == 1) {
                throw new IllegalArgumentException("Empty formula is not allowed");
            }
        }

        cells.put(id, value);
    }

    // getter method for retrieving evaluated cell values
    public int getCellValue(String cellId) {
        if (cellId == null || cellId.trim().isEmpty()) {
            throw new IllegalArgumentException("Cell ID cannot be null or empty");
        }

        String id = normalize(cellId);

        if (!id.matches("^[A-Z]+[0-9]+$")) {
            throw new IllegalArgumentException("Invalid cell ID format: " + cellId);
        }

        if (!cells.containsKey(id)) {
            throw new IllegalArgumentException("Cell " + id + " not set");
        }

        return evaluateCell(id, new HashSet<>());
    }

    // evaluate a cell by id, carrying 'visiting' to detect circular refs
    private int evaluateCell(String cellId, Set<String> visiting) {
        cellId = normalize(cellId);

        if (visiting.contains(cellId)) {
            throw new IllegalArgumentException("Circular reference detected at " + cellId);
        }

        visiting.add(cellId);

        Object raw = cells.get(cellId);
        if (raw == null) {
            visiting.remove(cellId);
            throw new IllegalArgumentException("Cell " + cellId + " not set");
        }

        if (raw instanceof Integer) {
            visiting.remove(cellId);
            return (Integer) raw;
        }

        if (raw instanceof String) {
            String s = ((String) raw).trim();
            if (!s.startsWith("=")) {
                visiting.remove(cellId);
                throw new IllegalArgumentException("Invalid formula in " + cellId);
            }

            String expr = s.substring(1).trim();
            if (expr.isEmpty()) {
                visiting.remove(cellId);
                throw new IllegalArgumentException("Empty formula in " + cellId);
            }

            String[] tokens = expr.split("\\+");
            long sum = 0;

            for (String tok : tokens) {
                String t = tok.trim();
                if (t.isEmpty()) continue;

                if (isCellRef(t)) {
                    String ref = normalize(t);
                    if (!cells.containsKey(ref)) {
                        visiting.remove(cellId);
                        throw new IllegalArgumentException("Referenced cell " + ref + " is not set");
                    }
                    sum += evaluateCell(ref, visiting);
                } else {
                    try {
                        sum += Integer.parseInt(t);
                    } catch (NumberFormatException e) {
                        visiting.remove(cellId);
                        throw new IllegalArgumentException("Invalid token in formula: '" + t + "'");
                    }
                }

                if (sum > Integer.MAX_VALUE || sum < Integer.MIN_VALUE) {
                    visiting.remove(cellId);
                    throw new ArithmeticException("Integer overflow");
                }
            }

            visiting.remove(cellId);
            return (int) sum;
        }

        throw new IllegalStateException("Unexpected value type in " + cellId);
    }

    private boolean isCellRef(String token) {
        return CELL_REF.matcher(token.toUpperCase()).matches();
    }

    private String normalize(String id) {
        return id.trim().toUpperCase();
    }
}
