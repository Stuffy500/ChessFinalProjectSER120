# ChessFinalProjectSER120
♟️ SER120 Chess — Final Project
A fully functional two-player chess game built in Java Swing with an arcade pixel-art aesthetic.

Features

Full chess rule enforcement — legal move validation for all six piece types (Pawn, Rook, Knight, Bishop, Queen, King)
Legal-move highlighting — green dots on empty reachable squares, red rings on capturable enemy pieces
Turn enforcement — clicking the wrong color shows an error message
Illegal-move feedback — red error message on the status bar, auto-clears after 2.5 seconds
Captured pieces sidebar — displays each side's captured pieces using the same pixel-art sprites as the board
Pawn promotion — pawns auto-promote to Queen upon reaching the back rank
Game-over detection — capturing the king ends the game with a winner announcement
New Game button — resets the board at any time without restarting the program
Coordinate labels — a–h file labels and 1–8 rank labels around the board
Retro pixel sprites — 8×8 bitmap sprites rendered in an 80s arcade block style


Project Structure
├── ChessDemo.java           # Entry point — builds and launches the JFrame
├── ChessBoardPanel.java     # 8×8 board rendering, mouse input, move execution
├── ChessRules.java          # Move legality delegate (calls Piece.isValidMove)
├── Piece.java               # Piece model with full per-type move validation
├── CapturedPiecesPanel.java # Sidebar showing captured pieces for each side
├── StatusPanel.java         # Bottom status bar (turn indicator + feedback messages)
└── PixelSpriteRenderer.java # Draws arcade-style 8×8 pixel sprites for each piece

How to Compile and Run
Prerequisites

Java 8 or later (JDK)

Compile
bashjavac *.java
Run
bashjava ChessDemo

How to Play

White moves first. Click any white piece to select it (cyan border appears).
Legal moves highlight — green dots show valid empty squares; red rings show capturable enemy pieces.
Click a highlighted square to move. Click the selected piece again to deselect.
Illegal moves display a red error message on the status bar for 2.5 seconds.
The game ends when a King is captured. Click NEW GAME to reset.


Rules Implemented
PieceMovementPawnForward 1 (or 2 from start); diagonal capture; auto-promotes to QueenRookAny distance horizontally or vertically (no jumping)KnightL-shape (2+1 squares); can jump over piecesBishopAny distance diagonally (no jumping)QueenRook + Bishop combinedKingOne square in any direction

Note: En passant and castling are not implemented in this version.


Class Overview
ChessDemo
Main entry point. Assembles the JFrame with ChessBoardPanel (center), CapturedPiecesPanel (east), and a south bar containing StatusPanel + the New Game button.
ChessBoardPanel
Handles rendering the 8×8 board, processing mouse clicks/hover, executing moves, checking for pawn promotion and king capture, and notifying the status and captured-pieces panels.
ChessRules
Thin wrapper that validates a proposed move: checks the destination isn't the same square, the mover exists, the destination isn't occupied by a friendly piece, and delegates to Piece.isValidMove.
Piece
Core model class. Stores piece type, color, position, and hasMoved flag. Contains all per-type move geometry logic in isValidMove and helpers for path-clear checking.
CapturedPiecesPanel
Sidebar split into two halves — top shows pieces White has captured (Black pieces), bottom shows pieces Black has captured (White pieces). Renders using PixelSpriteRenderer.
StatusPanel
Bottom bar showing whose turn it is (left) and feedback messages (right). Illegal-move errors appear in red and auto-clear after 2.5 seconds via a Swing Timer. Game-over messages appear in green and persist.
PixelSpriteRenderer
Renders each piece as an 8×8 pixel bitmap scaled to the square size. White pieces use a cream/white palette; Black pieces use an arcade red/amber palette. Outlines are computed automatically.

Author

Name: wick
Course: SER120
Project: Final Project — Chess GUI

