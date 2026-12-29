
package com.sanjidasfarm;

import android.app.Activity;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import java.util.Locale;

public class MainActivity extends Activity {

    FarmView game;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        game = new FarmView();
        setContentView(game);
    }

    @Override
    protected void onPause() {
        super.onPause();
        game.save();
    }

    class FarmView extends View {

        Paint p = new Paint(3);
        SharedPreferences prefs;

        int coins = 100;
        int seeds = 5;
        int selected = -1;
        int level = 1;
        int[] crops = new int[9];
        long[] planted = new long[9];

        String message = "Welcome to Sanjida's Farm!";

        FarmView() {
            super(MainActivity.this);

            prefs = getSharedPreferences(
                "sanjida_farm", MODE_PRIVATE
            );

            coins = prefs.getInt("coins", 100);
            seeds = prefs.getInt("seeds", 5);
            level = prefs.getInt("level", 1);

            for (int i = 0; i < 9; i++) {
                crops[i] = prefs.getInt("crop" + i, 0);
                planted[i] = prefs.getLong("time" + i, 0);
            }
        }

        void save() {
            SharedPreferences.Editor e = prefs.edit();

            e.putInt("coins", coins);
            e.putInt("seeds", seeds);
            e.putInt("level", level);

            for (int i = 0; i < 9; i++) {
                e.putInt("crop" + i, crops[i]);
                e.putLong("time" + i, planted[i]);
            }

            e.apply();
        }

        void text(Canvas c, String s, float x, float y,
                  int size, int color) {
            p.setColor(color);
            p.setTextSize(size);
            p.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            c.drawText(s, x, y, p);
        }

        void box(Canvas c, float l, float t, float r, float b,
                 int color) {
            p.setColor(color);
            c.drawRoundRect(
                new RectF(l, t, r, b), 22, 22, p
            );
        }

        @Override
        protected void onDraw(Canvas c) {
            super.onDraw(c);

            float w = getWidth();
            float h = getHeight();

            c.drawColor(Color.rgb(225, 244, 214));

            box(c, 0, 0, w, 170,
                Color.rgb(49, 119, 57));

            text(c, "SANJIDA'S FARM",
                30, 65, 32, Color.WHITE);

            text(c, "My Happy Farming Life",
                30, 110, 19, Color.WHITE);

            text(c, "COINS: " + coins,
                25, 215, 23, Color.rgb(130, 85, 15));

            text(c, "SEEDS: " + seeds,
                w / 2, 215, 23, Color.rgb(43, 112, 43));

            text(c, "MY FARM",
                25, 275, 25, Color.rgb(42, 93, 41));

            float gap = 12;
            float cell = (w - 50 - gap * 2) / 3;
            float startX = 25;
            float startY = 300;

            for (int i = 0; i < 9; i++) {
                int row = i / 3;
                int col = i % 3;

                float x = startX + col * (cell + gap);
                float y = startY + row * (cell + gap);

                int color = crops[i] == 0
                    ? Color.rgb(145, 96, 54)
                    : Color.rgb(100, 150, 66);

                box(c, x, y, x + cell, y + cell, color);

                if (selected == i) {
                    p.setColor(Color.YELLOW);
                    p.setStyle(Paint.Style.STROKE);
                    p.setStrokeWidth(5);
                    c.drawRoundRect(
                        new RectF(x, y, x + cell, y + cell),
                        22, 22, p
                    );
                    p.setStyle(Paint.Style.FILL);
                }

                String icon = crops[i] == 0 ? "🟫" :
                    isReady(i) ? "🌾" : "🌱";

                text(c, icon, x + cell / 2 - 22,
                    y + cell / 2 + 5, 32, Color.WHITE);

                String label = crops[i] == 0 ? "Empty" :
                    isReady(i) ? "Harvest" : "Growing";

                text(c, label, x + 12,
                    y + cell - 15, 14, Color.WHITE);
            }

            float buttonY = startY + 3 * (cell + gap) + 20;

            box(c, 20, buttonY, w - 20,
                buttonY + 65, Color.rgb(50, 130, 55));

            text(c, "PLANT SEED",
                45, buttonY + 42, 22, Color.WHITE);

            box(c, 20, buttonY + 80, w - 20,
                buttonY + 145, Color.rgb(55, 145, 90));

            text(c, "WATER / HARVEST",
                45, buttonY + 122, 22, Color.WHITE);

            box(c, 20, buttonY + 160, w - 20,
                buttonY + 225, Color.rgb(215, 165, 55));

            text(c, "BUY 5 SEEDS - 20 COINS",
                45, buttonY + 202, 21, Color.WHITE);

            text(c, message, 25,
                buttonY + 270, 17, Color.rgb(40, 90, 40));

            text(c, "Sanjida's Farm",
                w / 2 - 80, h - 25, 18,
                Color.rgb(70, 110, 70));

            postInvalidateDelayed(1000);
        }

        boolean isReady(int i) {
            return crops[i] == 1 &&
                System.currentTimeMillis() - planted[i]
                    >= 15000;
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            if (e.getAction() != MotionEvent.ACTION_UP)
                return true;

            float x = e.getX();
            float y = e.getY();
            float w = getWidth();

            float cell = (w - 50 - 24) / 3;
            float farmY = 300;

            if (y >= farmY &&
                y < farmY + 3 * (cell + 12)) {

                int col = (int)((x - 25) / (cell + 12));
                int row = (int)((y - farmY) / (cell + 12));

                if (col >= 0 && col < 3 &&
                    row >= 0 && row < 3) {
                    selected = row * 3 + col;
                    message = "Plot " + (selected + 1)
                        + " selected!";
                }

            } else {
                float buttonY = farmY + 3 * (cell + 12) + 20;

                if (y >= buttonY && y < buttonY + 65) {
                    plant();
                } else if (y >= buttonY + 80 &&
                           y < buttonY + 145) {
                    waterHarvest();
                } else if (y >= buttonY + 160 &&
                           y < buttonY + 225) {
                    buySeeds();
                }
            }

            save();
            invalidate();
            return true;
        }

        void plant() {
            if (selected < 0) {
                message = "Select a plot first!";
                return;
            }

            if (crops[selected] != 0) {
                message = "Plot already planted!";
                return;
            }

            if (seeds <= 0) {
                message = "No seeds! Buy some!";
                return;
            }

            seeds--;
            crops[selected] = 1;
            planted[selected] = System.currentTimeMillis();

            message = "Seed planted! 🌱";
        }

        void waterHarvest() {
            if (selected < 0) {
                message = "Select a plot first!";
                return;
            }

            if (crops[selected] == 0) {
                message = "Plant a seed first!";
                return;
            }

            if (isReady(selected)) {
                crops[selected] = 0;
                coins += 25;
                level = coins / 200 + 1;

                message = "Harvest! +25 Coins 🌾";
            } else {
                planted[selected] -= 3000;
                message = "Watered! Growing faster 💧";
            }
        }

        void buySeeds() {
            if (coins < 20) {
                message = "Not enough coins!";
                return;
            }

            coins -= 20;
            seeds += 5;

            message = "5 seeds purchased!";
        }
    }
}
