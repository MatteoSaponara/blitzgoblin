package MapEditor;

import Engine.GraphicsHandler;
import Level.*;
import Utils.Colors;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionAdapter;

public class TileBuilder extends JPanel {
    private Map map;
    private static MapTile[] entityMapTiles;
    private Tileset entityTileset;
    private MapTile hoveredMapTile;
    private SelectedTileIndexHolder controlPanelHolder;
    private GraphicsHandler graphicsHandler = new GraphicsHandler();
    {
        graphicsHandler.setPixelGridEnabled(false);
    }
    private JLabel hoveredTileIndexLabel;
    private boolean showNPCs;
    private boolean showEnhancedMapTiles;
    private boolean showEnemies;
    private boolean toggleEditEntitiesMode;
    private boolean showGroupIDLabels = true;
    private int selectedGroupID;

    public static MapTile[] getEntityMapTiles(){
        return entityMapTiles;
    }

    private static int currentlyViewedLayer = 0;

    public static int getCurrentlyViewedLayer(){ return currentlyViewedLayer; }
    public static void setCurrentlyViewedLayer(int inputLayer){ currentlyViewedLayer = inputLayer;}
    public TileBuilder(SelectedTileIndexHolder controlPanelHolder, JLabel hoveredTileIndexLabel) {
        setBackground(Colors.MAGENTA);
        setLocation(0, 0);
        setPreferredSize(new Dimension(585, 562));
        this.controlPanelHolder = controlPanelHolder;
        this.hoveredTileIndexLabel = hoveredTileIndexLabel;
        addMouseListener(new MouseListener() {
            @Override
            public void mouseExited(MouseEvent e) {
                hoveredMapTile = null;
                //System.err.println("current "+currentlyViewedLayer);
                hoveredTileIndexLabel.setText("");
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                tileSelected(e.getPoint());
            }

            @Override
            public void mouseClicked(MouseEvent e) { }

            @Override
            public void mouseReleased(MouseEvent e) { }

            @Override
            public void mouseEntered(MouseEvent e) { }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                tileHovered(e.getPoint());
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                tileHovered(e.getPoint());
                tileSelected(e.getPoint());
            }
        });
    }

    public void setMap(Map map) {
        this.map = map;
        setPreferredSize(new Dimension(map.getWidthPixels(), map.getHeightPixels()));
        repaint();
    }
    public Map getMap(){
        return map;
    }

    public void setEntityMapTiles(MapTile[] mapTiles) {
        this.entityMapTiles = mapTiles;
    }
    public void setEntityTileset(Tileset inputTilesetIN) {
        this.entityTileset = inputTilesetIN;

    }

    public void draw() {
        for (int layer = 0; layer < map.getCurrentMapLayerNumber(); layer++) {
            for (MapTile tile : map.getMapTiles(layer)) {
            /*if (layer+1 == (map.getCurrentGameplayLayer())){
                BufferedImage test = GameObject.copyImage(map.getTileset().getTile(tile.getTileIndex()).cloneAnimations().get("DEFAULT")[0].getImage());
                int[] fsfe = ((DataBufferInt)test.getRaster().getDataBuffer()).getData();
                for (int i = 0; i < test.getHeight(); i++) {
                    for (int j = 0; j < test.getWidth(); j++) {
                        if(((fsfe[(i * (test.getWidth())) + j]) >>> 6) > 0x00)
                            fsfe[(i * (test.getWidth())) + j] = (GameObject.adjustBrightnessOfHexColor(((fsfe[(i * (test.getWidth())) + j])-0xFF000000), 0.65) + 0xFF000000
                        );
                    }    
                }
                tile.setImage
            }*/
                if(tile != null)
                    tile.draw(graphicsHandler);
            }
        }
        

        if (showEnhancedMapTiles) {
            for (EnhancedMapTile enhancedMapTile : map.getEnhancedMapTiles()) {
                enhancedMapTile.draw(graphicsHandler);
            }
        }

        if (showNPCs) {
            for (NPC npc : map.getNPCs()) {
                npc.draw(graphicsHandler);
            }
        }

        if (showEnemies) {
            for (Enemy enemy : map.getEnemies()) {
                enemy.draw(graphicsHandler);
            }
        }

        if(toggleEditEntitiesMode) {
            for (MapTile tile : entityMapTiles) {
                if (tile != null) {
                    tile.draw(graphicsHandler);
                }
            }
            if (showGroupIDLabels) {
                drawEntityGroupIDs();
            }
        }

        if (hoveredMapTile != null) {
            graphicsHandler.drawRectangle(
                    Math.round(hoveredMapTile.getX()) + 2,
                    Math.round(hoveredMapTile.getY()) + 2,
                    hoveredMapTile.getWidth() - 5,
                    hoveredMapTile.getHeight() - 5,
                    Color.YELLOW,
                    5
            );
        }
    }

    private void drawEntityGroupIDs() {
        int[] groupIDs = map.getEntityMapTileGroupIDs();
        for (int i = 0; i < entityMapTiles.length; i++) {
            MapTile tile = entityMapTiles[i];
            int groupID = groupIDs[i];
            if (tile == null || tile.getTileIndex() <= 0 || groupID < 0) {
                continue;
            }

            int x = Math.round(tile.getX());
            int y = Math.round(tile.getY());
            int width = tile.getWidth();
            int height = tile.getHeight();
            Color color = getGroupIDColor(groupID);
            Color translucentColor = new Color(color.getRed(), color.getGreen(), color.getBlue(), 180);
            graphicsHandler.drawFilledRectangleWithBorder(
                    x, y, width, height, translucentColor, Color.WHITE, 1);

            String label = Integer.toString(groupID);
            int fontSize = Math.max(10, Math.min(24, Math.round(Math.min(width, height) * 0.6f)));
            Font font = new Font(Font.SANS_SERIF, Font.BOLD, fontSize);
            Graphics2D labelGraphics = (Graphics2D) graphicsHandler.getGraphics().create();
            try {
                FontMetrics metrics = labelGraphics.getFontMetrics(font);
                while (metrics.stringWidth(label) > width - 4 && fontSize > 8) {
                    font = new Font(Font.SANS_SERIF, Font.BOLD, --fontSize);
                    metrics = labelGraphics.getFontMetrics(font);
                }
                int textX = x + (width - metrics.stringWidth(label)) / 2;
                int textY = y + (height - metrics.getHeight()) / 2 + metrics.getAscent();

                labelGraphics.setFont(font);
                labelGraphics.setColor(Color.BLACK);
                labelGraphics.drawString(label, textX - 1, textY);
                labelGraphics.drawString(label, textX + 1, textY);
                labelGraphics.drawString(label, textX, textY - 1);
                labelGraphics.drawString(label, textX, textY + 1);
                labelGraphics.setColor(Color.WHITE);
                labelGraphics.drawString(label, textX, textY);
            } finally {
                labelGraphics.dispose();
            }
        }
    }

    private Color getGroupIDColor(int groupID) {
        float hue = (0.62f + groupID * 0.381966f) % 1.0f;
        return Color.getHSBColor(hue, 0.85f, 0.55f);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        graphicsHandler.setGraphics((Graphics2D) g);
        draw();
    }

    
    public void tileSelected(Point selectedPoint) {
        
        int selectedTileIndex = getSelectedTileIndex(selectedPoint);
        if(selectedTileIndex < 0 || selectedPoint.x > map.getWidthPixels() || selectedPoint.y > map.getHeightPixels() ||
        selectedPoint.x < 0 || selectedPoint.y < 0)
            {return;}

        //System.err.println("selected"+ selectedTileIndex);
        if(!toggleEditEntitiesMode) {
            //System.err.println("trying to spawn tile"+toggleEditEntitiesMode);
            MapTile oldMapTile = map.getMapTiles()[selectedTileIndex];
            MapTile newMapTile =  map.getTileset().getTile(controlPanelHolder.getSelectedTileIndex()).build(oldMapTile.getX(), oldMapTile.getY());
            newMapTile.setNumLayer(currentlyViewedLayer);
            newMapTile.setMap(map);

            map.getAllMapTiles()[selectedTileIndex][currentlyViewedLayer] = newMapTile;

            map.getMapTiles()[selectedTileIndex] = newMapTile;
            //System.out.println("mapTile: "+map.getMapTiles()[selectedTileIndex].getTileType()+ map.getMapTiles()[selectedTileIndex].getTileIndex()+
            //"\nmapEntityTile: "+entityMapTiles[selectedTileIndex].getTileType() + entityMapTiles[selectedTileIndex].getTileIndex());

        }
        else if(entityTileset.getTile(controlPanelHolder.getSelectedTileIndex()).build(0,0).getTileIndex() != -1) {
            //System.err.println("trying to spawn entity tile" +toggleEditEntitiesMode);
            MapTile oldMapTile = entityMapTiles[selectedTileIndex];
            MapTile newMapTile =  entityTileset.getTile(controlPanelHolder.getSelectedTileIndex()).build(oldMapTile.getX(), oldMapTile.getY());
            //newMapTile.setMap(map);
            entityMapTiles[selectedTileIndex] = newMapTile;
            //System.out.println("mapTile: "+map.getMapTiles()[selectedTileIndex].getTileType() + map.getMapTiles()[selectedTileIndex].getTileIndex()+
            //"\nmapEntityTile: "+entityMapTiles[selectedTileIndex].getTileType() + entityMapTiles[selectedTileIndex].getTileIndex());
        }
        else {
            MapTile oldMapTile = entityMapTiles[selectedTileIndex];
            MapTile newMapTile =  entityTileset.getTile(controlPanelHolder.getSelectedTileIndex()).build(oldMapTile.getX(), oldMapTile.getY());
            entityMapTiles[selectedTileIndex] = newMapTile;
        }

        if (toggleEditEntitiesMode) {
            int entityTileID = entityMapTiles[selectedTileIndex].getTileIndex();
            map.setEntityMapTileGroupID(selectedTileIndex, entityTileID > 0 ? selectedGroupID : -1);
        }
        
        repaint();
    }

    public void tileHovered(Point hoveredPoint) {
        this.hoveredMapTile = getHoveredTile(hoveredPoint);
        if (this.hoveredMapTile != null) {
            int hoveredIndexX = Math.round(this.hoveredMapTile.getX()) / map.getTileset().getScaledSpriteWidth();
            int hoveredIndexY = Math.round(this.hoveredMapTile.getY()) / map.getTileset().getScaledSpriteHeight();
            hoveredTileIndexLabel.setText("X: " + hoveredIndexX + ", Y: " + hoveredIndexY);
            repaint();
        }
    }

    protected MapTile getHoveredTile(Point mousePoint) {
        for (MapTile mapTile : map.getMapTiles()) {
            if (isPointInTile(mousePoint, mapTile)) {
                return mapTile;
            }
        }
        return null;
    }

    protected int getSelectedTileIndex(Point mousePoint) {
        MapTile[] mapTiles = map.getMapTiles();
        for (int i = 0; i < mapTiles.length; i++) {
            if (isPointInTile(mousePoint, mapTiles[i])) {
                return i;
            }
        }
        return -1;
    }

    protected boolean isPointInTile(Point point, MapTile tile) {
        return (point.x >= tile.getX() && point.x <= tile.getX() + tile.getWidth() &&
                point.y >= tile.getY() && point.y <= tile.getY() + tile.getHeight());
    }

    public boolean getShowNPCs() {
        return showNPCs;
    }

    public void setShowNPCs(boolean showNPCs) {
        this.showNPCs = showNPCs;
        repaint();
    }

    public boolean getShowEnhancedMapTiles() {
        return showEnhancedMapTiles;
    }

    public void setShowEnhancedMapTiles(boolean showEnhancedMapTiles) {
        this.showEnhancedMapTiles = showEnhancedMapTiles;
        repaint();
    }

    public boolean getShowEnemies() {
        return showEnemies;
    }

    public void setShowEnemies(boolean showEnemies) {
        this.showEnemies = showEnemies;
        repaint();
    }
    public boolean getToggleEditEntitiesMode() {
        return toggleEditEntitiesMode;
    }

    public void setToggleEditEntitiesMode(boolean newMode) {
        this.toggleEditEntitiesMode = newMode;
        repaint();
    }

    public int getSelectedGroupID() {
        return selectedGroupID;
    }

    public void setSelectedGroupID(int groupID) {
        if (groupID < 0) {
            throw new IllegalArgumentException("Group ID must be non-negative");
        }
        selectedGroupID = groupID;
    }

    public void setShowGroupIDLabels(boolean showGroupIDLabels) {
        this.showGroupIDLabels = showGroupIDLabels;
        repaint();
    }
}