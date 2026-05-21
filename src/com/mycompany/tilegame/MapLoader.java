package com.mycompany.tilegame;

import com.mycompany.tilegame.sprites.PowerUp;
import com.mycompany.tilegame.sprites.Player;
import com.mycompany.tilegame.sprites.Goomba;
import com.mycompany.tilegame.sprites.Bullet;
import com.mycompany.graphics.Sprite;
import com.mycompany.graphics.Animation;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.io.*;
import java.util.ArrayList;
import javax.swing.ImageIcon;


public class MapLoader 
{
    private ArrayList tiles;
    public int currentMap;
    private GraphicsConfiguration gc;

    private Sprite playerSprite;
    private Sprite coinSprite;
    private Sprite goalSprite;
    private Sprite goombaSprite;
    private Sprite bulletSprite;

    public MapLoader(GraphicsConfiguration gc) 
    {
        this.gc = gc;
        loadTileImages();
        loadCreatureSprites();
        loadPowerUpSprites();
    }


    public Image loadImage(String name) 
    {
        String filename = "images/" + name;
        return new ImageIcon(filename).getImage();
    }


    public Image getMirrorImage(Image image) 
    {
        return getScaledImage(image, -1, 1);
    }


    public Image getFlippedImage(Image image) 
    {
        return getScaledImage(image, 1, -1);
    }


    private Image getScaledImage(Image image, float x, float y) 
    {

        AffineTransform transform = new AffineTransform();
        transform.scale(x, y);
        transform.translate(
            (x-1) * image.getWidth(null) / 2,
            (y-1) * image.getHeight(null) / 2);

        Image newImage = gc.createCompatibleImage(
            image.getWidth(null),
            image.getHeight(null),
            Transparency.BITMASK);

        Graphics2D g = (Graphics2D)newImage.getGraphics();
        g.drawImage(image, transform, null);
        g.dispose();

        return newImage;
    }


    public TileMap loadNextMap() 
    {
        TileMap map = null;
        while (map == null) 
        {
            currentMap++;
            try {
                map = loadMap(
                    "maps/map" + currentMap + ".txt");
            }
            catch (IOException ex) 
            {
                if (currentMap == 2) 
                {
                    return null;
                }
                  currentMap = 0;
                map = null;
            }
        }

        return map;
    }


    public TileMap reloadMap() 
    {
        try {
            return loadMap(
                "maps/map" + currentMap + ".txt");
        }
        catch (IOException ex) {
            ex.printStackTrace();
            return null;
        }
    }


    private TileMap loadMap(String filename)
        throws IOException
    {
        ArrayList lines = new ArrayList();
        int width = 0;
        int height = 0;

        BufferedReader reader = new BufferedReader(
            new FileReader(filename));
        while (true) {
            String line = reader.readLine();
            if (line == null) {
                reader.close();
                break;
            }

            if (!line.startsWith("#")) {
                lines.add(line);
                width = Math.max(width, line.length());
            }
        }

        height = lines.size();
        TileMap newMap = new TileMap(width, height);
        for (int y=0; y<height; y++) {
            String line = (String)lines.get(y);
            for (int x=0; x<line.length(); x++) {
                char ch = line.charAt(x);

                int tile = ch - 'A';
                if (tile >= 0 && tile < tiles.size()) {
                    newMap.setTile(x, y, (Image)tiles.get(tile));
                }

                else if (ch == 'o') {
                    addSprite(newMap, coinSprite, x, y);
                }
                else if (ch == '*') {
                    addSprite(newMap, goalSprite, x, y);
                }
                else if (ch == '1') {
                    addSprite(newMap, goombaSprite, x, y);
                }
                else if (ch == '2') {
                    addSprite(newMap, bulletSprite, x, y);
                }
            }
        }

        Sprite player = (Sprite)playerSprite.clone();
        player.setX(TileMapDrawer.tilesToPixels(3));
        player.setY(lines.size());
        newMap.setPlayer(player);

        return newMap;
    }


    private void addSprite(TileMap map,
        Sprite hostSprite, int tileX, int tileY)
    {
        if (hostSprite != null) {
            Sprite sprite = (Sprite)hostSprite.clone();

            sprite.setX(
                TileMapDrawer.tilesToPixels(tileX) +
                (TileMapDrawer.tilesToPixels(1) -
                sprite.getWidth()) / 2);

            sprite.setY(
                TileMapDrawer.tilesToPixels(tileY + 1) -
                sprite.getHeight());

            map.addSprite(sprite);
        }
    }

    public void loadTileImages()
    {
        tiles = new ArrayList();
        char ch = 'A';
        
        while (true) 
        {
            String name = ch + ".png";
            File file = new File("images/" + name);
            if (!file.exists()) 
                break;
            
            tiles.add(loadImage(name));
            ch++;
        }
    }

    public void loadCreatureSprites() 
    {
        Image[][] images = new Image[4][];

        images[0] = new Image[] {
            loadImage("player.png"),         
            loadImage("bullet1.png"),
            loadImage("goomba1.png"),
            loadImage("goomba2.png"),
        };

        images[1] = new Image[images[0].length];
        images[2] = new Image[images[0].length];
        images[3] = new Image[images[0].length];
        
        for (int i=0; i<images[0].length; i++) 
        {
            images[1][i] = getMirrorImage(images[0][i]);
            
            images[2][i] = getFlippedImage(images[0][i]);
            
            images[3][i] = getFlippedImage(images[1][i]);
        }

        Animation[] playerAnim = new Animation[4];
        Animation[] bulletAnim = new Animation[4];
        Animation[] goombaAnim = new Animation[4];
        
        for (int i=0; i<4; i++)
        {
            playerAnim[i] = createPlayerAnim (images[i][0]);
            bulletAnim[i] = createBulletAnim (images[i][1], images[i][1], images[i][1]);
            goombaAnim[i] = createGoombaAnim (images[i][2], images[i][3]);
        }

        playerSprite = new Player (playerAnim[0], playerAnim[1],playerAnim[2], playerAnim[3]);
        bulletSprite = new Bullet (bulletAnim[0], bulletAnim[1],bulletAnim[2], bulletAnim[3]);
        goombaSprite = new Goomba (goombaAnim[0], goombaAnim[1],goombaAnim[2], goombaAnim[3]);
    }


    private Animation createPlayerAnim(Image player)
    {
        Animation anim = new Animation();
        anim.addFrame(player, 250);
     
        return anim;
    }


    private Animation createBulletAnim(Image img1, Image img2, Image img3)
    {
        Animation anim = new Animation();
        anim.addFrame(img1, 50);
        anim.addFrame(img2, 50);
        anim.addFrame(img3, 50);
        anim.addFrame(img2, 50);
        return anim;
    }
    
    
    private Animation createGoombaAnim(Image img1, Image img2)
    {
        Animation anim = new Animation();
        anim.addFrame(img1, 250);
        anim.addFrame(img2, 250);
        return anim;
    }


    private void loadPowerUpSprites() 
    {
        Animation anim = new Animation();
        anim.addFrame(loadImage("goal.png"), 150);
        goalSprite = new PowerUp.Goal(anim);

        anim = new Animation();
        anim.addFrame(loadImage("coin1.png"),250) ;  
        anim.addFrame(loadImage("coin2.png"),250);
        anim.addFrame(loadImage("coin3.png"),250);
        anim.addFrame(loadImage("coin4.png"),250);
        anim.addFrame(loadImage("coin5.png"),250);
        coinSprite = new PowerUp.Star(anim);
    }

}
