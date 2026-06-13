package lexer;

import java.util.HashSet;
import java.util.Set;

public final class ScannerCore {
    private final String[] src;
    private final Set<Integer> commentLines = new HashSet<>();
    private int line = 0;
    private int col = 0;

    private int startLine = 0;
    private int startCol = 0;

    public ScannerCore(String[] src) {
        this.src = src;
        markCommentLines(src);
    }

    // Linija je kod samo ako je (posle trim-a) uokvirena znakom '|';
    // svaka druga neprazna linija je komentar i preskače se u celosti
    private void markCommentLines(String[] lines) {
        for (int i = 0; i < lines.length; i++) {
            String t = lines[i].trim();
            if (!t.isEmpty() && !(t.startsWith("|") && t.endsWith("|"))) {
                commentLines.add(i);
            }
        }
    }

    public boolean isAtEnd() {
        return line >= src.length || (line == src.length - 1 && col >= src[line].length());
    }

    public char peek() {
        if (isAtEnd()) return '\0';
        if (col >= src[line].length()) return '\n'; // prelazak na novu liniju
        return src[line].charAt(col);
    }

    public char advance() {
        if (isAtEnd()) return '\0';
        if (col >= src[line].length()) {
            // prelazak u novu liniju
            line++;
            col = 0;
            return '\n';
        }
        if (commentLines.contains(line)) {
            line++;
            col = 0;
            return ' ';
        }
        return src[line].charAt(col++);
    }

    public void beginToken() {
        startLine = line;
        startCol = col;
    }

    public int getLine() { return line + 1; }
    public int getCol() { return col + 1; }
    public int getStartLine() { return startLine + 1; }
    public int getStartCol() { return startCol + 1; }
}
