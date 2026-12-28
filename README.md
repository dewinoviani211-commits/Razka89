# Chess Companion (Android starter project)

A clean-room Android starter app with an interactive chessboard, move list, undo, and new-game controls.

## Build
1. Open this folder in Android Studio (Giraffe or newer).
2. Install Android SDK Platform 35 and a compatible Android Gradle Plugin toolchain.
3. Sync Gradle, then choose Build > Build Bundle(s) / APK(s) > Build APK(s).

## Important scope note
This first prototype is an independent chessboard UI. It currently allows free piece relocation for board interaction; it does **not** enforce chess rules, calculate legal moves, connect to a host game, or include a Stockfish/MAIA engine. Those capabilities need a separately licensed engine integration and additional implementation. It does not contain or bypass the original app's activation system.
