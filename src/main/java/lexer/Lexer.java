package lexer;

import lexer.token.Token;
import lexer.token.TokenType;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Lexer {
    private final ScannerCore sc;
    private final List<Token> tokens = new ArrayList<>();

    private static final Map<String, TokenType> KEYWORDS = Map.ofEntries(
            Map.entry("Dunk", TokenType.INT),
            Map.entry("Lay-up", TokenType.FLOAT),
            Map.entry("Jelly", TokenType.DOUBLE),
            Map.entry("Middie", TokenType.BOOL),
            Map.entry("Three", TokenType.CHAR),
            Map.entry("Block", TokenType.STRING),
            Map.entry("Brick", TokenType.NEG),

            Map.entry("LePrint", TokenType.PRINT),
            Map.entry("LeScan", TokenType.SCAN),

            Map.entry("Cleveland", TokenType.MAIN),
            Map.entry("Ohio", TokenType.RETURN),
            Map.entry("Glaze", TokenType.DEFINE),

            Map.entry("from", TokenType.ASSIGN),
            Map.entry("blocked-by", TokenType.DIVIDE),
            Map.entry("alley-oop-to", TokenType.MULTIPLY),
            Map.entry("passes-to", TokenType.ADD),
            Map.entry("fouled-by", TokenType.SUBTRACT),
            Map.entry("dunks-on", TokenType.POW),

            Map.entry("good", TokenType.LT),
            Map.entry("not-bad", TokenType.LE),
            Map.entry("bad", TokenType.GT),
            Map.entry("not-good", TokenType.GE),
            Map.entry("coast-to-coast", TokenType.EQ),
            Map.entry("chase-down", TokenType.NEQ),

            Map.entry("and", TokenType.AND),
            Map.entry("or", TokenType.OR),

            Map.entry("LBJ", TokenType.IF),
            Map.entry("Chosen-one", TokenType.ELSE),
            Map.entry("Bron-Bron", TokenType.ELSE_IF),
            Map.entry("L-train", TokenType.FOR),
            Map.entry("LeGoat", TokenType.WHILE)
    );

    // Cifre se pišu imenima; '_' spaja cifre u višecifren broj, '.' je decimalna tačka
    private static final Map<String, Integer> NUMBER_WORDS = Map.ofEntries(
            Map.entry("Bronny", 0),
            Map.entry("Zhuri", 1),
            Map.entry("LeBron", 2),
            Map.entry("James", 3),
            Map.entry("Savannah", 4),
            Map.entry("Gloria", 5),
            Map.entry("Bryce", 6),
            Map.entry("King", 7),
            Map.entry("Goat", 8),
            Map.entry("Sunshine", 9)
    );

    public Lexer(String[] source) {
        this.sc = new ScannerCore(source);
    }

    public List<Token> scanTokens() {
        while (!sc.isAtEnd()) {
            sc.beginToken();
            scanToken();
        }
        tokens.add(new Token(TokenType.EOF, "\0", null, sc.getLine(), sc.getCol(), sc.getCol()));
        return tokens;
    }

    private void scanToken() {
        char c = sc.advance();

        switch (c) {
            case '(' -> add(TokenType.LPAREN, "(");
            case ')' -> add(TokenType.RPAREN, ")");
            case '[' -> add(TokenType.LBRACKET, "[");
            case ']' -> add(TokenType.RBRACKET, "]");
            case '{' -> add(TokenType.LUGLASTA, "{");
            case '}' -> add(TokenType.RUGLASTA, "}");
            case ',' -> add(TokenType.SEPARATOR_COMMA, ",");
            case ':' -> add(TokenType.TYPE_COLON, ":");
            case '%' -> add(TokenType.PERCENT, "%");
            case '\n' -> tokens.add(new Token(TokenType.NEWLINE, "\n", null,
                    sc.getStartLine(), sc.getStartCol(), sc.getStartCol()));
            case ' ', '\r', '\t', '|' -> {}
            default -> {
                if (isIdentStart(c)) identifier(c);
                else throw error("Unexpected character");
            }
        }
    }

    private void identifier(char first) {
        StringBuilder sb = new StringBuilder().append(first);
        while (isIdentPart(sc.peek())) {
            char next = sc.peek();
            if ((next == '_' || next == '.') && NUMBER_WORDS.containsKey(sb.toString())) {
                number(sb.toString(), sc.advance());
                return;
            }
            if (next == '.') throw error("Error: Character '.' is only allowed inside numbers");
            sb.append(sc.advance());
        }

        String text = sb.toString();
        Integer digit = NUMBER_WORDS.get(text);
        if (digit != null) {
            addLiteralInt(digit.toString());
            return;
        }

        TokenType type = KEYWORDS.get(text);
        if (type == null) {
            if (!text.startsWith("Le")) throw error("Identifier name incorrect");
            type = TokenType.IDENT;
        }
        add(type, text);
    }

    // 'start' je već pročitana prva cifra-reč, 'sign' je separator koji je prekinuo identifier ('_' ili '.')
    private void number(String start, char sign) {
        StringBuilder word = new StringBuilder();
        StringBuilder floatText = new StringBuilder();
        int value = NUMBER_WORDS.get(start);
        boolean isFloat = sign == '.';

        if (value == 0 && !isFloat) throw error("Error: Multi-digit number starting with 0");

        if (isFloat) {
            // value=1 je sentinel-cifra: čuva vodeće nule razlomka, skida se na kraju (substring(1))
            floatText.append(value).append('.');
            value = 1;
        }

        while (isIdentPart(sc.peek())) {
            char next = sc.peek();
            if (next == '_') {
                value = value * 10 + digitOf(word.toString());
                word.setLength(0);
                sc.advance();
            } else if (next == '.') {
                if (isFloat) throw error("Error: Second '.' in float number");
                value = value * 10 + digitOf(word.toString());
                floatText.append(value).append('.');
                value = 1;
                isFloat = true;
                word.setLength(0);
                sc.advance();
            } else {
                word.append(sc.advance());
            }
        }

        if (!word.isEmpty()) {
            value = value * 10 + digitOf(word.toString());
        }

        if (Character.isDigit(sc.peek())) {
            throw error("Error: Number in string of numbers");
        }

        if (isFloat) {
            floatText.append(Integer.toString(value).substring(1));
            addLiteralFloat(floatText.toString());
        } else {
            addLiteralInt(Integer.toString(value));
        }
    }

    private int digitOf(String word) {
        Integer digit = NUMBER_WORDS.get(word);
        if (digit == null) throw error("Error: Number written incorrectly");
        return digit;
    }

    private boolean isIdentStart(char c) {
        return Character.isLetter(c) || c == '_' || c == '-';
    }

    private boolean isIdentPart(char c) {
        return isIdentStart(c) || Character.isDigit(c) || c == '.';
    }

    private void add(TokenType type, String lexeme) {
        tokens.add(new Token(type, lexeme, null,
                sc.getStartLine(), sc.getStartCol(), sc.getCol() - 1));
    }

    private void addLiteralInt(String literal) {
        tokens.add(new Token(TokenType.INT_LIT, literal, Integer.valueOf(literal),
                sc.getStartLine(), sc.getStartCol(), sc.getCol() - 1));
    }

    private void addLiteralFloat(String literal) {
        tokens.add(new Token(TokenType.FLOAT_LIT, literal, Double.valueOf(literal),
                sc.getStartLine(), sc.getStartCol(), sc.getCol() - 1));
    }

    private RuntimeException error(String msg) {
        return new RuntimeException("LEXER > " + msg + " at line " + sc.getStartLine() + ", col " + sc.getStartCol());
    }
}
