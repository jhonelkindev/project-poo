package model;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Clase abstracta para las zonas de la planta, guarda el piso, los objetos, los enemigos y las decoraciones de cada nivel
 */
public abstract class Zone {
    /**
     * Nombre que se muestra en el HUD
     */
    protected String zoneName;
    /**
     * Área del piso por donde puede caminar el jugador
     */
    protected Polygon floorArea;
    /**
     * Objetos que se pueden recoger de la zona
     */
    protected List<GameObject> gameObjects;
    /**
     * Enemigos de la zona
     */
    protected final List<Enemy> enemies = new ArrayList<>();
    /**
     * Máquinas y objetos que adornan la zona
     */
    private List<Decoration> decorations = new ArrayList<>();
    /**
     * Obstáculos que el jugador no puede atravesar
     */
    private CollisionMap collisionMap = new CollisionMap();

    /**
     * Crea la zona con el piso en la vista isométrica
     *
     * @param zoneName nombre de la zona
     */
    public Zone(String zoneName) {
        this.zoneName = zoneName;
        this.gameObjects = new ArrayList<>();

        int[] xPoints = {640, 1180, 640, 100};
        int[] yPoints = {100, 400, 700, 400};
        this.floorArea = new Polygon(xPoints, yPoints, 4);
    }

    /**
     * Actualiza la zona en cada fotograma
     *
     * @param agent jugador
     */
    public abstract void update(Agent agent);

    /**
     * Dibuja la zona
     *
     * @param graphics contexto gráfico de swing
     * @param agent    jugador
     */
    public abstract void draw(Graphics graphics, Agent agent);

    /**
     * Indica si ya se cumplieron los objetivos de la zona
     *
     * @return true si el nivel está completado
     */
    public abstract boolean isCompleted();

    /**
     * @return área del piso
     */
    public Polygon getFloorArea() {
        return floorArea;
    }

    /**
     * @return Objetos de la zona
     */
    public List<GameObject> gameObjects() {
        return gameObjects;
    }

    /**
     * @return enemigos de la zona
     */
    public List<Enemy> getEnemies() {
        return enemies;
    }

    /**
     * @return nombre de la zona
     */
    public String getZoneName() {
        return zoneName;
    }

    /**
     * Carga una imagen de la carpeta resourses
     *
     * @param path ruta de la imagen
     * @return imagen cargada
     */
    protected Image loadImage(String path) {
        return new ImageIcon(getClass().getResource(path)).getImage();
    }

    /**
     * Agrega una decoración y, si tiene base, la vuelve obstáculo
     *
     * @param decoration decoración que se agrega
     */
    protected void addDecoration(Decoration decoration) {
        decorations.add(decoration);

        if (decoration.getBase() != null) {
            addObstacle(decoration.getBase());
        }
    }

    /**
     * Ordena las decoraciones de atrás hacia adelante para que se dibujen en el orden correcto
     */
    protected void sortDecorationsByDepth() {
        decorations.sort(Comparator.comparingInt(Decoration::getDepth));
    }

    /**
     * Dibuja todas las decoraciones
     *
     * @param graphics contexto gráfico de swing
     */
    protected void drawDecorations(Graphics graphics) {
        for (Decoration decoration : decorations) {
            decoration.draw(graphics);
        }
    }

    /**
     * Dibuja las decoraciones junto con el jugador, en zonas sin enemigos
     *
     * @param graphics  contexto gráfico de swing
     * @param agent     jugador
     * @param drawAgent acción que dibuja al jugador
     */
    protected void drawDecorationsWithAgent(Graphics graphics, Agent agent,
                                            Runnable drawAgent) {
        drawDecorationsWithAgent(graphics, agent, drawAgent, new ArrayList<>());
    }

    /**
     * Dibuja las decoraciones, el jugador y los enemigos en orden de profundidad, para que quien esté más
     * abajo en la pantalla se vea por delante
     *
     * @param graphics  contexto gráfico de swing
     * @param agent     jugador
     * @param drawAgent acción que dibuja al jugador
     * @param enemies   enemigos que se dibujan
     */
    protected void drawDecorationsWithAgent(Graphics graphics, Agent agent,
                                            Runnable drawAgent, List<Enemy> enemies) {
        Rectangle sprite = new Rectangle(
                agent.getX(), agent.getY(), agent.getWidth(), agent.getHeight());

        Rectangle feet = agent.getBounds();
        boolean agentDrawn = false;

        boolean[] enemyDrawn = new boolean[enemies.size()];
        for (int i = 0; i < enemies.size(); i++) {
            enemyDrawn[i] = !enemies.get(i).isAlive();
        }

        for (Decoration decoration : decorations) {
            for (int i = 0; i < enemies.size(); i++) {
                Enemy enemy = enemies.get(i);

                if (!enemyDrawn[i]
                        && decoration.isInFrontOf(enemy.getSpriteBounds(), enemy.getBounds())) {
                    enemy.draw(graphics);
                    enemyDrawn[i] = true;
                }
            }

            if (!agentDrawn && decoration.isInFrontOf(sprite, feet)) {
                drawAgent.run();
                agentDrawn = true;
            }

            decoration.draw(graphics);
        }

        for (int i = 0; i < enemies.size(); i++) {
            Enemy enemy = enemies.get(i);

            if (!enemyDrawn[i] && enemy.getBounds().getMaxY() < feet.getMaxY()) {
                enemy.draw(graphics);
                enemyDrawn[i] = true;
            }
        }

        if (!agentDrawn) {
            drawAgent.run();
        }

        for (int i = 0; i < enemies.size(); i++) {
            if (!enemyDrawn[i]) {
                enemies.get(i).draw(graphics);
            }
        }
    }

    /**
     * Agrega un obstáculo al mapa de colisiones
     *
     * @param obstacle forma del obstáculo
     */
    protected void addObstacle(Shape obstacle) {
        collisionMap.addObstacle(obstacle);
    }

    /**
     * Revisa si el jugador puede pararse en ese lugar
     *
     * @param feet área de los pies
     * @return true si está en el piso y no choca con un obstáculo
     */
    public boolean canMoveTo(Rectangle feet) {
        return isOnFloor(feet) && !collisionMap.intersectsObstacle(feet);
    }

    /**
     * Revisa si los pies están dentro del piso
     *
     * @param feet área de los pies
     * @return true si están dentro del piso
     */
    protected boolean isOnFloor(Rectangle feet) {
        return floorArea.contains(feet.getCenterX(), feet.getMaxY());
    }

    /**
     * Dibuja la zona y luego al jugador. Las zonas con decoraciones lo sobrescriben para dibujarlo en profundidad
     *
     * @param graphics  contexto gráfico de swing
     * @param agent     jugador
     * @param drawAgent acción que dibuja el jugador
     */
    public void drawScene(Graphics graphics, Agent agent, Runnable drawAgent) {
        draw(graphics, agent);
        drawAgent.run();
    }

    /**
     * Recoge un objeto con F, cada zona decide qué se recoge
     *
     * @param agent jugador
     */
    public void pickUp(Agent agent) {
    }

    /**
     * Suelta un objeto con Q, cada zona decide qué pasa
     *
     * @param agent jugador
     */
    public void drop(Agent agent) {
    }

    /**
     * Hace una acción con E, cada zona decide qué pasa
     *
     * @param agent jugador
     */
    public void action(Agent agent) {
    }

    /**
     * Revisa si el jugador está cerca de un área
     *
     * @param agent jugador
     * @param area  área que se revisa
     * @return true si está a 20 píxeles o menos
     */
    protected boolean isNear(Agent agent, Rectangle area) {
        Rectangle playerArea = new Rectangle(
                agent.getX() - 20,
                agent.getY() - 20,
                agent.getWidth() + 40,
                agent.getHeight() + 40
        );

        return playerArea.intersects(area);
    }

    /**
     * Golpea al primer enemigo vivo que este cerca del jugador
     *
     * @param agent jugador que ataca
     */
    public void attack(Agent agent) {
        for (Enemy enemy : enemies) {
            if (enemy.isAlive() && isNear(agent, enemy.getBounds())) {
                enemy.hit();
                break;
            }
        }
    }

    /**
     * Obtiene el texto con el avance de los objetivos de la zona
     *
     * @return texto de los objetivos
     */
    public String getObjectiveText() {
        return "";
    }
}