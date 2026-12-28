package com.example.chesscompanion;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    private BoardView board;
    private TextView status, moves;
    private final List<String> history = new ArrayList<>();
    private int turn = 0;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(16,24,32));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(18), dp(18), dp(14));
        root.setBackgroundColor(Color.rgb(16,24,32));
        setContentView(root);

        TextView brand = new TextView(this);
        brand.setText("♞  CHESS COMPANION"); brand.setTextColor(Color.rgb(235,190,92));
        brand.setTextSize(20); brand.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        root.addView(brand);
        TextView sub = new TextView(this);
        sub.setText("PLAY  ·  STUDY  ·  IMPROVE"); sub.setTextColor(Color.rgb(159,173,184)); sub.setTextSize(11);
        sub.setPadding(0, dp(5), 0, dp(16)); root.addView(sub);

        TextView heading = new TextView(this);
        heading.setText("Practice board"); heading.setTextColor(Color.WHITE); heading.setTextSize(22);
        heading.setTypeface(Typeface.DEFAULT, Typeface.BOLD); root.addView(heading);
        status = new TextView(this); status.setText("White to move · Tap a piece, then a destination");
        status.setTextColor(Color.rgb(185,198,207)); status.setTextSize(13);
        status.setPadding(0, dp(7), 0, dp(12)); root.addView(status);

        board = new BoardView();
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, 0, 1f);
        bp.gravity = Gravity.CENTER; root.addView(board, bp);

        moves = new TextView(this); moves.setText("MOVES\nNo moves yet"); moves.setTextColor(Color.rgb(185,198,207));
        moves.setTextSize(12); moves.setPadding(dp(4), dp(12), dp(4), dp(8)); root.addView(moves);
        LinearLayout actions = new LinearLayout(this); actions.setOrientation(LinearLayout.HORIZONTAL);
        Button undo = button("UNDO"); Button reset = button("NEW GAME");
        actions.addView(undo, new LinearLayout.LayoutParams(0, dp(48), 1));
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(0, dp(48), 1); rp.leftMargin = dp(10); actions.addView(reset, rp);
        root.addView(actions);
        undo.setOnClickListener(v -> { if (!board.undo()) status.setText("No move to undo"); });
        reset.setOnClickListener(v -> { board.reset(); history.clear(); turn = 0; updateMoves(); status.setText("New game · White to move"); });
        TextView note = new TextView(this); note.setText("Offline board prototype · Move legality and engine analysis are not included yet");
        note.setTextColor(Color.rgb(123,139,151)); note.setTextSize(10); note.setGravity(Gravity.CENTER);
        note.setPadding(0, dp(10), 0, 0); root.addView(note);
    }

    private Button button(String label) {
        Button b = new Button(this); b.setText(label); b.setTextSize(12); b.setTextColor(Color.rgb(16,24,32));
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(235,190,92))); return b;
    }
    private int dp(float x) { return (int)(x * getResources().getDisplayMetrics().density + .5f); }
    private void updateMoves() {
        StringBuilder s = new StringBuilder("MOVES\n");
        if (history.isEmpty()) s.append("No moves yet");
        for (int i=0;i<history.size();i++) { if (i%2==0) s.append((i/2+1)).append(". "); s.append(history.get(i)).append(i%2==0?"  ":"\n"); }
        moves.setText(s.toString());
    }

    private class BoardView extends View {
        private final Paint p = new Paint(3);
        private final String[][] start = {
            {"♜","♞","♝","♛","♚","♝","♞","♜"},
            {"♟","♟","♟","♟","♟","♟","♟","♟"},
            {"","","","","","","",""},{"","","","","","","",""},
            {"","","","","","","",""},{"","","","","","","",""},
            {"♙","♙","♙","♙","♙","♙","♙","♙"},
            {"♖","♘","♗","♕","♔","♗","♘","♖"}
        };
        private String[][] cells = new String[8][8];
        private int selectedR=-1, selectedC=-1; private final ArrayList<String[][]> snapshots = new ArrayList<>();
        BoardView() { super(MainActivity.this); reset(); setLayerType(View.LAYER_TYPE_SOFTWARE, null); }
        void reset() { for(int r=0;r<8;r++) for(int c=0;c<8;c++) cells[r][c]=start[r][c]; selectedR=selectedC=-1; snapshots.clear(); invalidate(); }
        boolean undo() {
            if(snapshots.isEmpty()) return false;
            cells=snapshots.remove(snapshots.size()-1); if(!history.isEmpty()) history.remove(history.size()-1);
            turn=Math.max(0,turn-1); selectedR=selectedC=-1; updateMoves(); status.setText(turn%2==0?"White to move":"Black to move"); invalidate(); return true;
        }
        @Override protected void onDraw(Canvas c) {
            super.onDraw(c); float size=Math.min(getWidth(),getHeight()); float cell=size/8f; float left=(getWidth()-size)/2f, top=(getHeight()-size)/2f;
            for(int r=0;r<8;r++) for(int col=0;col<8;col++) {
                boolean light=(r+col)%2==0; p.setColor(light?Color.rgb(232,225,207):Color.rgb(91,125,111));
                c.drawRect(left+col*cell,top+r*cell,left+(col+1)*cell,top+(r+1)*cell,p);
                if(r==selectedR&&col==selectedC){p.setColor(0x6658B7E8);c.drawRect(left+col*cell,top+r*cell,left+(col+1)*cell,top+(r+1)*cell,p);}
                String piece=cells[r][col]; if(!piece.isEmpty()) {
                    boolean white="♙♖♘♗♕♔".contains(piece); p.setTypeface(Typeface.create("serif",Typeface.NORMAL)); p.setTextAlign(Paint.Align.CENTER);
                    p.setTextSize(cell*.76f); p.setColor(white?Color.WHITE:Color.rgb(22,29,31));
                    p.setShadowLayer(1.5f,1,1,white?Color.DKGRAY:Color.LTGRAY);
                    c.drawText(piece,left+(col+.5f)*cell,top+(r+.79f)*cell,p); p.clearShadowLayer();
                }
            }
        }
        @Override public boolean onTouchEvent(MotionEvent e) {
            if(e.getAction()!=MotionEvent.ACTION_UP) return true;
            float size=Math.min(getWidth(),getHeight()), cell=size/8f, left=(getWidth()-size)/2f, top=(getHeight()-size)/2f;
            int col=(int)((e.getX()-left)/cell), row=(int)((e.getY()-top)/cell);
            if(row<0||row>7||col<0||col>7)return true;
            if(selectedR<0) { if(!cells[row][col].isEmpty()) { selectedR=row;selectedC=col; invalidate(); } }
            else if(row==selectedR&&col==selectedC) { selectedR=selectedC=-1; invalidate(); }
            else {
                snapshots.add(copy(cells)); String piece=cells[selectedR][selectedC]; cells[row][col]=piece; cells[selectedR][selectedC]="";
                history.add(""+(char)('a'+selectedC)+(8-selectedR)+"–"+(char)('a'+col)+(8-row)); turn++;
                selectedR=selectedC=-1; updateMoves(); status.setText(turn%2==0?"White to move":"Black to move"); invalidate();
            }
            return true;
        }
        private String[][] copy(String[][] a){String[][] b=new String[8][8];for(int r=0;r<8;r++)System.arraycopy(a[r],0,b[r],0,8);return b;}
    }
}
