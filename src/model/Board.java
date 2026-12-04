package model;

import exceptions.InvalidMoveException;
import exceptions.InvalidPositionException;
import java.util.ArrayList;
import java.util.List;

/**
 * Representa o tabuleiro bidimensional de forma genérica e encapsulada.
 * Mantém o estado das peças na matriz (board), valida limites e executa
 * operações atômicas de posicionamento, movimentação e captura.
 */
public class Board {
    private final int rows;
    private final int columns;
    private final Piece[][] board;
    private int moveCount;
    private int pieceCount;

    public Board(int rows, int columns) {
        this.rows = rows;
        this.columns = columns;
        this.board = new Piece[rows][columns];
        this.moveCount = 0;
        this.pieceCount = 0;
    }

    public int getRows() {
        return this.rows;
    }

    public int getColumns() {
        return this.columns;
    }

    public int getMoveCount() {
        return this.moveCount;
    }

    public int getPieceCount() {
        return this.pieceCount;
    }

    public boolean isValidPosition(int row, int column) {
        return row >= 0 && row < rows && column >= 0 && column < columns;
    }

    public boolean isValidPosition(Position position) {
        return position != null && isValidPosition(position.getRow(), position.getColumn());
    }

    public void validatePosition(Position position) throws InvalidPositionException {
        if (position == null) {
            throw new InvalidPositionException("Posição não pode ser nula.");
        }
        if (!isValidPosition(position)) {
            throw new InvalidPositionException(
                    String.format("Posição (%d, %d) fora dos limites do tabuleiro (%dx%d).",
                            position.getRow() + 1, position.getColumn() + 1, rows, columns)
            );
        }
    }

    public void validateColumn(int column) throws InvalidPositionException {
        if (column < 0 || column >= columns) {
            throw new InvalidPositionException(
                    String.format("Coluna %d fora dos limites permitidos (1 a %d).", column + 1, columns)
            );
        }
    }

    public boolean isEmpty(Position position) throws InvalidPositionException {
        validatePosition(position);
        return board[position.getRow()][position.getColumn()] == null;
    }

    public boolean isEmpty(int row, int column) throws InvalidPositionException {
        return isEmpty(new Position(row, column));
    }

    public Piece getPiece(Position position) throws InvalidPositionException {
        validatePosition(position);
        return board[position.getRow()][position.getColumn()];
    }

    public Piece getPiece(int row, int column) throws InvalidPositionException {
        return getPiece(new Position(row, column));
    }

    /**
     * Posiciona uma peça da configuração inicial (sem incrementar moveCount).
     */
    public void setInitialPiece(Position position, Piece piece) throws InvalidPositionException {
        validatePosition(position);
        int r = position.getRow();
        int c = position.getColumn();
        if (board[r][c] == null && piece != null) {
            this.pieceCount++;
        } else if (board[r][c] != null && piece == null) {
            this.pieceCount--;
        }
        board[r][c] = piece;
    }

    public boolean makeMove(Move move) throws InvalidPositionException, InvalidMoveException {
        if (move == null) {
            throw new InvalidMoveException("Jogada inválida.");
        }
        placePiece(move.getTarget(), move.createPiece());
        return true;
    }

    public void placePiece(Position position, Piece piece) throws InvalidPositionException, InvalidMoveException {
        validatePosition(position);
        if (piece == null) {
            throw new InvalidMoveException("Peça inválida para posicionamento.");
        }
        int r = position.getRow();
        int c = position.getColumn();
        if (board[r][c] != null) {
            throw new InvalidMoveException(
                    String.format("A posição (%d, %d) já está ocupada.", r + 1, c + 1)
            );
        }
        board[r][c] = piece;
        this.pieceCount++;
        this.moveCount++;
    }

    /**
     * Move uma peça da posição de origem para a posição de destino (substituindo peça capturada, se houver).
     */
    public Piece movePiece(Position origin, Position target) throws InvalidPositionException, InvalidMoveException {
        validatePosition(origin);
        validatePosition(target);
        Piece movingPiece = board[origin.getRow()][origin.getColumn()];
        if (movingPiece == null) {
            throw new InvalidMoveException(
                    String.format("Não há peça na posição de origem (%d, %d).", origin.getRow() + 1, origin.getColumn() + 1)
            );
        }
        Piece captured = board[target.getRow()][target.getColumn()];
        if (captured != null) {
            this.pieceCount--;
        }
        board[origin.getRow()][origin.getColumn()] = null;
        board[target.getRow()][target.getColumn()] = movingPiece;
        movingPiece.markMoved();
        this.moveCount++;
        return captured;
    }

    /**
     * Remove a peça em uma posição (ex.: captura por salto nas Damas).
     */
    public Piece removePiece(Position position) throws InvalidPositionException {
        validatePosition(position);
        int r = position.getRow();
        int c = position.getColumn();
        Piece removed = board[r][c];
        if (removed != null) {
            board[r][c] = null;
            this.pieceCount--;
        }
        return removed;
    }

    /**
     * Substitui uma peça já existente na posição (ex.: conversão de peças flanqueadas no Othello).
     */
    public void replacePiece(Position position, Piece newPiece) throws InvalidPositionException {
        validatePosition(position);
        int r = position.getRow();
        int c = position.getColumn();
        if (board[r][c] == null && newPiece != null) {
            this.pieceCount++;
        } else if (board[r][c] != null && newPiece == null) {
            this.pieceCount--;
        }
        board[r][c] = newPiece;
    }

    public int countPieces(Player player) {
        if (player == null) {
            return 0;
        }
        int count = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                if (board[r][c] != null && player.equals(board[r][c].getOwner())) {
                    count++;
                }
            }
        }
        return count;
    }

    public List<Position> getPositionsByPlayer(Player player) {
        List<Position> positions = new ArrayList<>();
        if (player == null) {
            return positions;
        }
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                if (board[r][c] != null && player.equals(board[r][c].getOwner())) {
                    positions.add(new Position(r, c));
                }
            }
        }
        return positions;
    }

    public boolean hasPieceOfType(Player player, String typeCode) {
        if (player == null || typeCode == null) {
            return false;
        }
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                Piece p = board[r][c];
                if (p != null && player.equals(p.getOwner()) && typeCode.equalsIgnoreCase(p.getTypeCode())) {
                    return true;
                }
            }
        }
        return false;
    }

    public int getMaxSymbolLength() {
        int maxLen = 1;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                Piece p = board[r][c];
                if (p != null && p.getSymbol() != null && p.getSymbol().length() > maxLen) {
                    maxLen = p.getSymbol().length();
                }
            }
        }
        return maxLen;
    }

    public boolean isFull() {
        return this.pieceCount >= (this.rows * this.columns);
    }
}
