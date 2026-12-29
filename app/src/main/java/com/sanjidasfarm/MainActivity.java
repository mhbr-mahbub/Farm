
package com.sanjidasfarm;

import android.app.Activity;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.graphics.*;
import android.view.MotionEvent;
import android.view.View;
import java.util.Locale;

public class MainActivity extends Activity {

    FarmWorld world;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setNavigationBarColor(Color.rgb(35,70,40));
        getWindow().setStatusBarColor(Color.rgb(35,100,48));
        world = new FarmWorld();
        setContentView(world);
    }

    @Override
    protected void onPause() {
        super.onPause();
        world.save();
    }

    class FarmWorld extends View {

        Paint p = new Paint(3);
        SharedPreferences prefs;

        float playerX = 500;
        float playerY = 500;
        float cameraX, cameraY;

        float joyX, joyY;
        float joyDX, joyDY;
        boolean moving = false;
        int joyPointer = -1;

        int coins = 100;
        int seeds = 10;
        int level = 1;

        long[] cropTime = new long[6];
        boolean[] planted = new boolean[6];

        long lastFrame = System.currentTimeMillis();
        String message = "Welcome to your farm, Sanjida!";

        final float WORLD_W = 1800;
        final float WORLD_H = 1800;

        FarmWorld() {
            super(MainActivity.this);

            prefs = getSharedPreferences(
                "sanjida_world", MODE_PRIVATE
            );

            playerX = prefs.getFloat("px", 500);
            playerY = prefs.getFloat("py", 500);
            coins = prefs.getInt("coins", 100);
            seeds = prefs.getInt("seeds", 10);
            level = prefs.getInt("level", 1);

            for(int i=0;i<6;i++) {
                planted[i] = prefs.getBoolean("crop"+i,false);
                cropTime[i] = prefs.getLong("time"+i,0);
            }

            joyX = 90;
            joyY = 90;
        }

        void save() {
            SharedPreferences.Editor e = prefs.edit();

            e.putFloat("px",playerX);
            e.putFloat("py",playerY);
            e.putInt("coins",coins);
            e.putInt("seeds",seeds);
            e.putInt("level",level);

            for(int i=0;i<6;i++) {
                e.putBoolean("crop"+i,planted[i]);
                e.putLong("time"+i,cropTime[i]);
            }

            e.apply();
        }

        void color(Canvas c,int color,
                   float x,float y,float w,float h) {
            p.setColor(color);
            p.setStyle(Paint.Style.FILL);
            c.drawRect(x,y,x+w,y+h,p);
        }

        void round(Canvas c,int color,
                   float x,float y,float w,float h,
                   float radius) {
            p.setColor(color);
            p.setStyle(Paint.Style.FILL);
            c.drawRoundRect(
                x,y,x+w,y+h,radius,radius,p
            );
        }

        void emoji(Canvas c,String s,float x,float y,
                   float size) {
            p.setColor(Color.WHITE);
            p.setTextSize(size);
            p.setTypeface(Typeface.DEFAULT);
            c.drawText(s,x,y,p);
        }

        void label(Canvas c,String s,float x,float y,
                   int size,int color) {
            p.setColor(color);
            p.setTextSize(size);
            p.setTypeface(Typeface.DEFAULT_BOLD);
            c.drawText(s,x,y,p);
        }

        @Override
        protected void onDraw(Canvas c) {
            super.onDraw(c);

            long now = System.currentTimeMillis();
            float dt = Math.min((now-lastFrame)/1000f,0.05f);
            lastFrame = now;

            // Player movement
            if(moving) {
                float speed = 190f;
                float nx = joyDX;
                float ny = joyDY;
                float length = (float)Math.sqrt(nx*nx+ny*ny);

                if(length>0) {
                    nx/=length;
                    ny/=length;

                    playerX += nx*speed*dt;
                    playerY += ny*speed*dt;
                }
            }

            playerX = Math.max(50,
                Math.min(WORLD_W-50,playerX));
            playerY = Math.max(50,
                Math.min(WORLD_H-50,playerY));

            float w=getWidth();
            float h=getHeight();

            cameraX = playerX-w/2;
            cameraY = playerY-h/2;

            cameraX=Math.max(0,
                Math.min(WORLD_W-w,cameraX));
            cameraY=Math.max(0,
                Math.min(WORLD_H-h,cameraY));

            c.drawColor(Color.rgb(105,175,91));

            c.save();
            c.translate(-cameraX,-cameraY);

            drawGround(c);
            drawPaths(c);
            drawFarmHouse(c);
            drawBarn(c);
            drawTrees(c);
            drawPond(c);
            drawFarmPlots(c);
            drawAnimals(c);
            drawPlayer(c);

            c.restore();

            drawHUD(c);
            drawControls(c);

            postInvalidateDelayed(30);
        }

        void drawGround(Canvas c) {
            color(c,Color.rgb(112,180,95),
                0,0,WORLD_W,WORLD_H);

            // Grass details
            p.setColor(Color.rgb(93,158,79));
            for(int x=0;x<WORLD_W;x+=80) {
                for(int y=0;y<WORLD_H;y+=80) {
                    c.drawCircle(x+20,y+25,3,p);
                    c.drawCircle(x+55,y+55,2,p);
                }
            }

            // Farm boundaries
            p.setColor(Color.rgb(80,110,55));
            p.setStrokeWidth(12);
            p.setStyle(Paint.Style.STROKE);
            c.drawRect(20,20,WORLD_W-20,WORLD_H-20,p);
            p.setStyle(Paint.Style.FILL);
        }

        void drawPaths(Canvas c) {
            color(c,Color.rgb(193,164,112),
                300,100,180,1500);

            color(c,Color.rgb(193,164,112),
                300,650,1200,150);

            color(c,Color.rgb(193,164,112),
                900,650,150,900);
        }

        void drawFarmHouse(Canvas c) {
            round(c,Color.rgb(120,76,47),
                370,180,400,300,15);

            // Roof
            Path roof=new Path();
            roof.moveTo(340,220);
            roof.lineTo(570,70);
            roof.lineTo(800,220);
            roof.close();

            p.setColor(Color.rgb(155,62,47));
            c.drawPath(roof,p);

            // House body
            round(c,Color.rgb(238,205,153),
                390,210,360,260,8);

            // Door
            round(c,Color.rgb(104,65,38),
                525,325,85,145,5);

            // Windows
            round(c,Color.rgb(113,194,220),
                420,270,75,65,5);
            round(c,Color.rgb(113,194,220),
                650,270,75,65,5);

            label(c,"SANJIDA'S HOME",
                435,500,25,Color.WHITE);

            emoji(c,"🏡",480,210,85);
        }

        void drawBarn(Canvas c) {
            round(c,Color.rgb(143,73,49),
                1100,200,300,280,15);

            color(c,Color.rgb(111,50,42),
                1100,200,300,65);

            emoji(c,"🏚️",1190,390,100);
            label(c,"ANIMAL BARN",
                1140,515,23,Color.WHITE);
        }

        void drawTrees(Canvas c) {
            float[][] trees = {
                {130,180},{170,400},{150,800},
                {150,1150},{220,1500},
                {850,140},{980,160},
                {1450,150},{1550,350},
                {1500,900},{1600,1200},
                {1350,1500},{1000,1500}
            };

            for(float[] t:trees) {
                float x=t[0], y=t[1];

                p.setColor(Color.rgb(105,70,40));
                c.drawRect(x-10,y-5,x+10,y+55,p);

                p.setColor(Color.rgb(35,115,52));
                c.drawCircle(x,y-25,47,p);

                p.setColor(Color.rgb(55,145,60));
                c.drawCircle(x-24,y-42,30,p);
                c.drawCircle(x+24,y-43,30,p);

                emoji(c,"🍎",x-18,y-20,20);
            }
        }

        void drawPond(Canvas c) {
            p.setColor(Color.rgb(64,164,209));
            c.drawOval(1200,900,1530,1160,p);

            p.setColor(Color.rgb(139,208,220));
            c.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(5);
            c.drawOval(1210,910,1520,1150,p);
            c.setStyle(Paint.Style.FILL);

            emoji(c,"🐟",1300,1040,45);
            emoji(c,"🌿",1190,940,35);
            emoji(c,"🌿",1480,1100,35);
        }

        void drawFarmPlots(Canvas c) {
            for(int i=0;i<6;i++) {
                float x=450+(i%3)*125;
                float y=850+(i/3)*130;

                round(c,Color.rgb(118,77,42),
                    x,y,110,105,12);

                if(planted[i]) {
                    boolean ready =
                        System.currentTimeMillis()-cropTime[i]
                        >=20000;

                    if(ready) {
                        emoji(c,"🌾",x+25,y+70,45);
                        emoji(c,"🌾",x+65,y+70,45);
                    } else {
                        emoji(c,"🌱",x+30,y+70,40);
                    }
                } else {
                    emoji(c,"🟫",x+28,y+70,35);
                }
            }

            label(c,"CROP FIELD",480,1120,
                23,Color.WHITE);
        }

        void drawAnimals(Canvas c) {
            emoji(c,"🐄",1130,650,65);
            emoji(c,"🐓",1230,630,48);
            emoji(c,"🐔",1320,680,45);
            emoji(c,"🐐",1420,650,55);
            emoji(c,"🦆",1360,820,45);
        }

        void drawPlayer(Canvas c) {
            // Character shadow
            p.setColor(0x55000000);
            c.drawOval(playerX-23,playerY+18,
                playerX+23,playerY+30,p);

            // Character
            emoji(c,"👩🏻‍🌾",
                playerX-28,playerY+15,55);
        }

        void drawHUD(Canvas c) {
            float w=getWidth();

            round(c,0xEEFFFFFF,
                12,12,w-24,80,20);

            label(c,"🌻 SANJIDA'S FARM",
                27,44,20,Color.rgb(45,110,52));

            label(c,"🪙 "+coins+"   🌱 "+seeds+
                "   ⭐ "+level,
                27,76,18,Color.rgb(110,80,30));

            round(c,0xDDFFFFFF,
                15,105,w-30,48,14);

            label(c,message,27,136,15,
                Color.rgb(50,95,55));
        }

        void drawControls(Canvas c) {
            float w=getWidth();
            float h=getHeight();

            // Joystick
            float jx=90;
            float jy=h-125;

            p.setColor(0x55999999);
            c.drawCircle(jx,jy,70,p);

            p.setColor(0xAAFFFFFF);
            c.drawCircle(jx+joyDX*35,
                jy+joyDY*35,28,p);

            // Action button
            p.setColor(Color.rgb(52,139,65));
            c.drawCircle(w-85,h-125,65,p);

            label(c,"ACTION",
                w-119,h-120,17,Color.WHITE);

            label(c,"Move",
                55,h-35,15,Color.WHITE);
        }

        void interact() {
            // Nearest crop plot
            int nearest=-1;
            float best=Float.MAX_VALUE;

            for(int i=0;i<6;i++) {
                float x=450+(i%3)*125+55;
                float y=850+(i/3)*130+50;

                float d=(float)Math.hypot(
                    playerX-x,playerY-y
                );

                if(d<best) {
                    best=d;
                    nearest=i;
                }
            }

            if(best<125 && nearest>=0) {
                int i=nearest;

                if(!planted[i]) {
                    if(seeds<=0) {
                        message="No seeds! Visit the shop.";
                    } else {
                        seeds--;
                        planted[i]=true;
                        cropTime[i]=System.currentTimeMillis();
                        message="Seed planted! 🌱";
                    }
                } else if(System.currentTimeMillis()
                    -cropTime[i]>=20000) {

                    planted[i]=false;
                    coins+=25;
                    level=coins/200+1;
                    message="Harvest successful! +25 coins!";
                } else {
                    cropTime[i]-=5000;
                    message="Crop watered! 💧";
                }

                save();
                return;
            }

            // Animal interaction
            if(Math.hypot(playerX-1130,playerY-650)<150) {
                message="Hello cow! 🐄";
                return;
            }

            if(Math.hypot(playerX-1230,playerY-630)<150) {
                message="Chicken says cluck! 🐓";
                return;
            }

            if(Math.hypot(playerX-560,playerY-330)<180) {
                message="Welcome home, Sanjida! 🏡";
                return;
            }

            if(Math.hypot(playerX-1360,playerY-1000)<170) {
                message="Beautiful fishing pond! 🎣";
                return;
            }

            message="Explore your beautiful farm!";
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            int action=e.getActionMasked();
            int index=e.getActionIndex();

            if(action==MotionEvent.ACTION_DOWN ||
               action==MotionEvent.ACTION_POINTER_DOWN) {

                float x=e.getX(index);
                float y=e.getY(index);

                if(x<getWidth()*0.48f &&
                   y>getHeight()*0.55f) {

                    joyPointer=e.getPointerId(index);
                    moving=true;
                    updateJoy(x,y);

                } else if(x>getWidth()*0.65f &&
                          y>getHeight()*0.65f) {
                    interact();
                }

                return true;
            }

            if(action==MotionEvent.ACTION_MOVE) {
                if(joyPointer!=-1) {
                    int i=e.findPointerIndex(joyPointer);
                    if(i>=0) updateJoy(e.getX(i),e.getY(i));
                }
                return true;
            }

            if(action==MotionEvent.ACTION_UP ||
               action==MotionEvent.ACTION_POINTER_UP ||
               action==MotionEvent.ACTION_CANCEL) {

                if(action==MotionEvent.ACTION_CANCEL ||
                   e.getPointerId(index)==joyPointer) {
                    moving=false;
                    joyDX=0;
                    joyDY=0;
                    joyPointer=-1;
                    save();
                }

                return true;
            }

            return true;
        }

        void updateJoy(float x,float y) {
            float dx=x-90;
            float dy=y-(getHeight()-125);

            float len=(float)Math.hypot(dx,dy);
            if(len>65) {
                dx=dx/len*65;
                dy=dy/len*65;
            }

            joyDX=dx/65;
            joyDY=dy/65;
        }
    }
}
