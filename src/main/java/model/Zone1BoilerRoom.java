package model;

import javax.swing.ImageIcon;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Nivel 1, la sala de calderas. El jugador recoge tuercas para reparar
 * las tres calderas y tubos para arreglar las cuatro fugas mientras
 * evita las nubes de vapor.
 *
 * @author Dylan Osorio
 */
public class Zone1BoilerRoom extends Zone {

    /** Estante donde el jugador puede recoger tubos. */
    private Rectangle rack = new Rectangle(300, 400, 130, 130);

    /** Posiciones de las tres calderas que necesitan tuercas. */
    private Rectangle[] boilers = {
            new Rectangle(566, 149, 128, 128),
            new Rectangle(951, 290, 128, 128),
            new Rectangle(566, 466, 128, 128)
    };

    /** Extractores de la sala de calderas. */
    private Rectangle[] exhaustFans = {
            new Rectangle(160, 290, 96, 96),
            new Rectangle(880, 420, 96, 96)
    };

    /** Posiciones de las cuatro fugas que se arreglan con tubos. */
    private Rectangle[] tubes = {
            new Rectangle(270, 185, 96, 96),
            new Rectangle(425, 96, 96, 96),
            new Rectangle(775, 135, 96, 96),
            new Rectangle(1060, 237, 96, 96)
    };

    /** Fondo de la sala. */
    private Image backgroundImg;
    /** Imagen de la caldera para cada paso de la reparación. */
    private Image[] boilerSprites;
    /** Imagen de la fuga para cada paso de la reparación. */
    private Image[] pipeSprites;

    // Primero se guardan las tres calderas y después las cuatro fugas.
    /** Calderas y fugas que cambian de imagen al recibir un repuesto. */
    private Decoration[] machines = new Decoration[boilers.length + tubes.length];
    /** Lugares donde se puede parar el jugador para instalar un repuesto. */
    private Rectangle[] repairAreas = new Rectangle[machines.length];
    /** Cantidad de repuestos que ya recibió cada caldera o fuga. */
    private int[] installedParts = new int[machines.length];
    /** Repuestos que necesita cada caldera o fuga para quedar reparada. */
    private int partsPerMachine = 2;

    /** Tubos que siguen en el estante. */
    private List<Part> shelfParts = new ArrayList<>();
    /** Parte del frente del estante desde donde se recogen los tubos. */
    private Rectangle rackFront = new Rectangle(rack.x + 16, rack.y + 98, 98, 32);

    /** Máquina que se está reparando. Vale -1 cuando no hay ninguna. */
    private int activeMachine = -1;
    /** Repuesto que el jugador está instalando. */
    private Part activePart;
    /** Momento en que el jugador empezó a instalar el repuesto. */
    private long holdStart;
    /** Tiempo en milisegundos que se debe mantener la E por cada repuesto. */
    private int installMillis = 1000;
    /** Indica si el jugador siguió instalando el repuesto en esta vuelta. */
    private boolean holding;

    /**
     * Prepara la sala de calderas. Marca por donde se puede caminar
     * y ubica las máquinas, los obstáculos, los repuestos y los enemigos.
     */
    public Zone1BoilerRoom() {
        super("Zona 1: Sala de Calderas");

        int[] xPoints = {565, 1238, 715, 36};
        int[] yPoints = {128, 369, 675, 433};
        floorArea = new Polygon(xPoints, yPoints, 4);

        loadImages();
        placeMachines();
        placeTanks();
        placeFloorPipes();
        sortDecorationsByDepth();
        placeParts();
        placeSupplies();
        placeSteamClouds();
    }

    /**
     * Ubica las tres nubes de vapor en distintos puntos de la sala.
     */
    private void placeSteamClouds() {
        enemies.add(new SteamCloud(400, 340));
        enemies.add(new SteamCloud(680, 255));
        enemies.add(new SteamCloud(945, 400));
    }

    /**
     * Carga el fondo y las imágenes que se muestran antes, durante
     * y después de reparar una caldera o una fuga.
     */
    private void loadImages() {
        backgroundImg = loadImage("/mapas_niveles/nivel1_fondo.png");

        String boilerFolder = "/Sprites/Nivel-1/Maquina caldera/";
        boilerSprites = new Image[]{
                loadImage(boilerFolder + "caldera_danada.gif"),
                loadImage(boilerFolder + "caldera_apagada.gif"),
                loadImage(boilerFolder + "caldera_reparada.gif")
        };

        String pipeFolder = "/Sprites/Nivel-1/Tubos/";
        pipeSprites = new Image[]{
                loadImage(pipeFolder + "tuberia_dañada.gif"),
                loadImage(pipeFolder + "tuberia_arreglando.gif"),
                loadImage(pipeFolder + "tuberia_arreglada.gif")
        };
    }

    /**
     * Ubica el estante, las calderas, las fugas y los extractores.
     * También marca donde debe pararse el jugador para hacer cada reparación.
     */
    private void placeMachines() {
        Image rackImg = loadImage("/frames/Nivel-1/Diseños/Estanteria/estanteria_repuestos.png");
        Image fanImg = loadImage("/Sprites/Nivel-1/Extractor/extractor_activo.gif");

        Polygon rackBase = new Polygon(
                new int[]{24, 77, 103, 50},
                new int[]{93, 111, 96, 77}, 4);

        Polygon boilerBase = new Polygon(
                new int[]{22, 32, 63, 84, 103, 87, 56, 33},
                new int[]{94, 106, 110, 108, 88, 81, 79, 84}, 8);

        Polygon fanBase = new Polygon(
                new int[]{16, 60, 81, 38},
                new int[]{68, 84, 71, 55}, 4);

        // Los tubos del estante se dibujan con el propio estante.
        addDecoration(new Decoration(rackImg, rack, rackBase) {
            /**
             * Dibuja primero el estante y encima los tubos que le quedan.
             *
             * @param graphics pincel para dibujar el estante y los tubos
             */
            @Override
            public void draw(Graphics graphics) {
                super.draw(graphics);

                for (Part part : shelfParts) {
                    part.draw(graphics);
                }
            }
        });

        for (int i = 0; i < boilers.length; i++) {
            Rectangle boiler = boilers[i];
            machines[i] = new Decoration(boilerSprites[0], boiler, boilerBase);
            repairAreas[i] = new Rectangle(boiler.x + 14, boiler.y + 98, 100, 42);
            addDecoration(machines[i]);
        }

        for (int i = 0; i < tubes.length; i++) {
            int index = boilers.length + i;
            Rectangle tube = tubes[i];
            Rectangle drawing = tube;

            if (i < 2) {
                drawing = new Rectangle(tube.x + tube.width, tube.y,
                        -tube.width, tube.height);
            }

            machines[index] = new Decoration(pipeSprites[0], drawing);
            repairAreas[index] = new Rectangle(tube.x + 12, tube.y + tube.height, 72, 44);
            addDecoration(machines[index]);
        }

        for (Rectangle fan : exhaustFans) {
            addDecoration(new Decoration(fanImg, fan, fanBase));
        }
    }

    /**
     * Reparte seis tuercas y cinco tubos por el piso.
     * Los otros tres tubos quedan en el estante.
     */
    private void placeParts() {
        int[][] nuts = {
                {701, 475}, {560, 367}, {660, 273},
                {993, 428}, {498, 400}, {699, 575}
        };

        for (int[] point : nuts) {
            addPart(point[0], point[1], Part.NUT);
        }

        int[][] pipes = {
                {677, 516}, {434, 396}, {697, 301}, {867, 433}, {608, 302}
        };

        for (int[] point : pipes) {
            addPart(point[0], point[1], Part.PIPE);
        }

        int[][] slots = {{30, 30}, {55, 40}, {42, 66}};

        for (int[] slot : slots) {
            Part pipe = addPart(rack.x + slot[0], rack.y + slot[1], Part.PIPE);
            shelfParts.add(pipe);
        }
    }

    /**
     * Crea un repuesto y lo deja limpio para que se pueda instalar al recogerlo.
     *
     * @param x posición horizontal del repuesto
     * @param y posición vertical del repuesto
     * @param type tipo de repuesto, tuerca o tubo
     * @return repuesto que se agregó a la sala
     */
    private Part addPart(int x, int y, String type) {
        Part part = new Part(x, y, type);
        part.cleanPart();
        gameObjects.add(part);
        return part;
    }

    /**
     * Escoge al azar dos lugares distintos. En uno queda la pastilla de yodo
     * y en el otro el traje de plomo.
     */
    private void placeSupplies() {
        List<Point> spots = new ArrayList<>(List.of(
                new Point(523, 510), new Point(808, 505),
                new Point(529, 352), new Point(399, 437)
        ));

        Collections.shuffle(spots);
        Point iodine = spots.get(0);
        Point suit = spots.get(1);

        gameObjects.add(new BoilerRoomSupply(
                iodine.x, iodine.y, BoilerRoomSupply.Type.IODINE));
        gameObjects.add(new BoilerRoomSupply(
                suit.x, suit.y, BoilerRoomSupply.Type.LEAD_SUIT));
    }

    /**
     * Ubica los tanques que forman los pasillos de la sala.
     * La base de cada tanque marca hasta donde se puede acercar el jugador.
     */
    private void placeTanks() {
        Image horizontal = new ImageIcon(getClass().getResource(
                "/frames/Nivel-1/Diseños/Decoracion/tanque_horizontal.png")).getImage();
        Image vertical = new ImageIcon(getClass().getResource(
                "/frames/Nivel-1/Diseños/Decoracion/tanque_vertical.png")).getImage();
        Image auxiliary = new ImageIcon(getClass().getResource(
                "/frames/Nivel-1/Diseños/Decoracion/tanque_auxiliar.png")).getImage();

        Polygon horizontalBase = new Polygon(
                new int[]{12, 82, 99, 29},
                new int[]{59, 84, 72, 47}, 4);

        Polygon verticalBase = new Polygon(
                new int[]{14, 27, 47, 58, 55, 42, 25, 14},
                new int[]{80, 75, 75, 81, 89, 93, 92, 87}, 8);

        Polygon auxiliaryBase = new Polygon(
                new int[]{9, 17, 31, 38, 37, 25, 11},
                new int[]{59, 55, 55, 59, 65, 69, 66}, 7);

        // Grupo izquierdo, cerca de la estantería.
        addDecoration(new Decoration(horizontal, new Rectangle(374, 194, 128, 96), horizontalBase));
        addDecoration(new Decoration(horizontal, new Rectangle(458, 224, 128, 96), horizontalBase));
        addDecoration(new Decoration(vertical, new Rectangle(484, 269, 72, 96), verticalBase));
        addDecoration(new Decoration(auxiliary, new Rectangle(447, 318, 48, 72), auxiliaryBase));

        // Grupo del fondo.
        addDecoration(new Decoration(vertical, new Rectangle(860, 192, 72, 96), verticalBase));
        addDecoration(new Decoration(vertical, new Rectangle(813, 219, 72, 96), verticalBase));
        addDecoration(new Decoration(vertical, new Rectangle(766, 246, 72, 96), verticalBase));
        addDecoration(new Decoration(horizontal, new Rectangle(797, 265, 128, 96), horizontalBase));

        // Grupo inferior, cerca de la caldera del frente.
        addDecoration(new Decoration(horizontal, new Rectangle(595, 340, 128, 96), horizontalBase));
        addDecoration(new Decoration(horizontal, new Rectangle(679, 370, 128, 96), horizontalBase));
        addDecoration(new Decoration(vertical, new Rectangle(777, 387, 72, 96), verticalBase));
        addDecoration(new Decoration(auxiliary, new Rectangle(747, 438, 48, 72), auxiliaryBase));
    }

    /**
     * Coloca las tuberías que sirven de obstáculo en el piso
     * y marca la base de cada una para las colisiones.
     */
    private void placeFloorPipes() {
        Image straight = new ImageIcon(getClass().getResource(
                "/frames/Nivel-1/Diseños/Decoracion/tuberia_recta.png")).getImage();
        Image valve = new ImageIcon(getClass().getResource(
                "/frames/Nivel-1/Diseños/Decoracion/tuberia_valvula.png")).getImage();
        Image elbow = new ImageIcon(getClass().getResource(
                "/frames/Nivel-1/Diseños/Decoracion/tuberia_codo.png")).getImage();
        Image tee = new ImageIcon(getClass().getResource(
                "/frames/Nivel-1/Diseños/Decoracion/tuberia_union_t.png")).getImage();

        Polygon straightBase = new Polygon(
                new int[]{21, 65, 74, 29},
                new int[]{45, 63, 56, 38}, 4);

        Polygon valveBase = new Polygon(
                new int[]{21, 65, 74, 29},
                new int[]{48, 66, 59, 41}, 4);

        Polygon elbowBase = new Polygon(
                new int[]{16, 40, 48, 79, 74, 46, 26, 19},
                new int[]{52, 38, 38, 48, 57, 47, 61, 60}, 8);

        Polygon teeBase = new Polygon(
                new int[]{21, 29, 73, 68, 47, 32, 25, 34, 21},
                new int[]{39, 37, 54, 63, 55, 65, 60, 50, 45}, 9);

        addDecoration(new Decoration(straight, new Rectangle(255, 324, 96, 96), straightBase));
        addDecoration(new Decoration(valve, new Rectangle(307, 343, 96, 96), valveBase));
        addDecoration(new Decoration(straight, new Rectangle(252, 320, 96, 96), straightBase));
        addDecoration(new Decoration(elbow, new Rectangle(480, 430, 96, 96), elbowBase));
        addDecoration(new Decoration(valve, new Rectangle(1110, 325, 96, 96), valveBase));
        addDecoration(new Decoration(tee, new Rectangle(725, 532, 96, 96), teeBase));
    }

    /**
     * Revisa que los pies queden por completo dentro del piso de la sala.
     *
     * @param feet espacio que ocupan los pies
     * @return true si los pies quedan dentro del piso
     */
    @Override
    protected boolean isOnFloor(Rectangle feet) {
        return floorArea.contains(feet);
    }

    /**
     * Con F el jugador recoge el objeto más cercano que pueda usar.
     * Para tomar un tubo del estante debe acercarse por el frente.
     *
     * @param agent jugador que intenta recoger el objeto
     */
    @Override
    public synchronized void pickUp(Agent agent) {
        Rectangle reach = new Rectangle(
                agent.getX() - 20, agent.getY() - 20,
                agent.getWidth() + 40, agent.getHeight() + 40);

        Rectangle feet = agent.getBounds();
        GameObject nearest = null;
        double bestDistance = Double.POSITIVE_INFINITY;

        for (GameObject item : gameObjects) {
            if (item.isCollected() || (item instanceof Part && agent.hasPart())) {
                continue;
            }

            if (item instanceof BoilerRoomSupply supply && !supply.canUse(agent)) {
                continue;
            }

            Rectangle area = shelfParts.contains(item) ? rackFront : item.getBounds();

            if (reach.intersects(area)) {
                double distance = Point.distanceSq(
                        feet.getCenterX(), feet.getCenterY(),
                        area.getCenterX(), area.getCenterY());

                if (distance < bestDistance) {
                    nearest = item;
                    bestDistance = distance;
                }
            }
        }

        if (nearest != null) {
            nearest.setCollected(true);
            nearest.applyEffect(agent);
            shelfParts.remove(nearest);
        }
    }

    /**
     * Con Q el jugador deja el repuesto a sus pies.
     * Si lo estaba instalando, se cancela esa reparación.
     *
     * @param agent jugador que suelta el repuesto
     */
    @Override
    public synchronized void drop(Agent agent) {
        Part part = agent.dropPart();

        if (part != null) {
            part.placeAt(agent.getX() + 8, agent.getY() + 35);
            cancelHold();
        }
    }

    /**
     * Instala el repuesto cuando el jugador mantiene la E frente a una
     * máquina que lo necesita. Las calderas reciben tuercas y las fugas, tubos.
     *
     * @param agent jugador que lleva el repuesto
     */
    @Override
    public synchronized void action(Agent agent) {
        int index = getNearbyMachine(agent);
        Part part = agent.getCarriedPart();

        if (index < 0 || part == null || installedParts[index] >= partsPerMachine) {
            return;
        }

        if (requiredType(index).equals(part.getType()) && holdE(index, part)) {
            deliverPart(agent, index);
        }
    }

    /**
     * Busca en qué zona de reparación está parado el jugador.
     *
     * @param agent jugador que se acerca a la caldera o a la fuga
     * @return posición de la máquina en el arreglo, o -1 si está fuera de todas
     */
    private int getNearbyMachine(Agent agent) {
        Rectangle feet = agent.getBounds();

        for (int i = 0; i < repairAreas.length; i++) {
            if (repairAreas[i].contains(feet.getCenterX(), feet.getCenterY())) {
                return i;
            }
        }

        return -1;
    }

    /**
     * Indica que repuesto necesita la máquina.
     *
     * @param index posición de la máquina en el arreglo
     * @return tipo de repuesto, tuerca para una caldera o tubo para una fuga
     */
    private String requiredType(int index) {
        return index < boilers.length ? Part.NUT : Part.PIPE;
    }

    /**
     * Cuenta el tiempo que el jugador mantiene la E con el mismo repuesto.
     * Si cambia de máquina o de repuesto, el tiempo empieza de nuevo.
     *
     * @param index posición de la máquina que se está reparando
     * @param part repuesto que se quiere instalar
     * @return true cuando ya paso el tiempo para instalarlo
     */
    private boolean holdE(int index, Part part) {
        holding = true;

        if (activeMachine != index || activePart != part) {
            activeMachine = index;
            activePart = part;
            holdStart = System.nanoTime();
        }

        return getHoldProgress() >= 1.0;
    }

    /**
     * Calcula cuánto lleva el jugador instalando el repuesto.
     *
     * @return progreso entre 0 y 1, donde 1 indica que ya se puede entregar
     */
    private double getHoldProgress() {
        if (activeMachine < 0) {
            return 0;
        }

        double elapsedMillis = (System.nanoTime() - holdStart) / 1_000_000.0;
        return Math.min(1.0, elapsedMillis / installMillis);
    }

    /**
     * Suma el repuesto a la máquina, cambia su imagen y deja al jugador
     * con las manos libres para recoger el siguiente.
     *
     * @param agent jugador que entrega el repuesto
     * @param index posición de la máquina que lo recibe
     */
    private void deliverPart(Agent agent, int index) {
        installedParts[index]++;

        Image[] sprites = index < boilers.length ? boilerSprites : pipeSprites;
        machines[index].setImage(sprites[installedParts[index]]);

        agent.dropPart();
        cancelHold();
    }

    /**
     * Borra la máquina y el repuesto de la instalación actual
     * para que la siguiente empiece desde cero.
     */
    private void cancelHold() {
        activeMachine = -1;
        activePart = null;
        holding = false;
    }

    /**
     * Revisa en cada vuelta si el jugador sigue instalando el repuesto.
     * Si deja de hacerlo, se pierde el progreso de esa pieza.
     *
     * @param agent jugador de la sala
     */
    @Override
    public synchronized void update(Agent agent) {
        if (!holding) {
            cancelHold();
        }

        holding = false;
    }

    /**
     * Dibuja la sala y sus elementos sin dibujar al jugador.
     *
     * @param graphics pincel para dibujar la sala
     * @param agent jugador que se usa para saber qué avisos mostrar
     */
    @Override
    public synchronized void draw(Graphics graphics, Agent agent) {
        drawScene(graphics, agent, () -> {});
    }

    /**
     * Dibuja el piso y luego acomoda al jugador, los enemigos y los objetos
     * para que se vean delante o detrás según su posición.
     * Al final muestra los avisos de las máquinas.
     *
     * @param graphics pincel para dibujar el nivel
     * @param agent jugador de la sala
     * @param drawAgent acción que dibuja al jugador cuando le toca
     */
    @Override
    public synchronized void drawScene(Graphics graphics, Agent agent, Runnable drawAgent) {
        drawFloor(graphics);
        drawDecorationsWithAgent(graphics, agent, drawAgent, enemies);
        drawObjectives(graphics, agent);
        drawMachineLabels(graphics, agent);
    }

    /**
     * Dibuja el fondo y los objetos que quedan en el piso.
     * Los tubos del estante se dibujan junto con el estante.
     *
     * @param graphics pincel para dibujar el piso y los objetos
     */
    private void drawFloor(Graphics graphics) {
        graphics.drawImage(backgroundImg, 0, 0, 1280, 720, null);

        for (GameObject item : gameObjects) {
            if (!item.isCollected() && !shelfParts.contains(item)) {
                item.draw(graphics);
            }
        }
    }

    /**
     * Espacio pendiente para mostrar los objetivos del nivel.
     *
     * @param graphics pincel de la sala
     * @param agent jugador de la sala
     */
    private void drawObjectives(Graphics graphics, Agent agent) {

    }

    /**
     * Muestra cuántos repuestos lleva cada caldera o fuga.
     * Al acercarse, el jugador puede ver que pieza traer, cuando usar la E
     * o si la máquina ya quedó reparada.
     *
     * @param graphics pincel para dibujar los avisos
     * @param agent jugador que se acerca a la máquina
     */
    private void drawMachineLabels(Graphics graphics, Agent agent) {
        int nearby = getNearbyMachine(agent);
        Part part = agent.getCarriedPart();

        graphics.setFont(new Font("Arial", Font.BOLD, 13));
        FontMetrics metrics = graphics.getFontMetrics();

        for (int i = 0; i < machines.length; i++) {
            boolean boiler = i < boilers.length;
            Rectangle area = boiler ? boilers[i] : tubes[i - boilers.length];

            String name = boiler
                    ? "CALDERA " + (i + 1)
                    : "FUGA " + (i - boilers.length + 1);

            String title = name + "  " + installedParts[i] + "/" + partsPerMachine;
            int centerX = area.x + area.width / 2;

            graphics.setColor(Color.WHITE);
            graphics.drawString(title, centerX - metrics.stringWidth(title) / 2, area.y - 30);

            if (i == nearby) {
                String hint;

                if (installedParts[i] == partsPerMachine) {
                    hint = "Reparada";
                } else if (part != null && requiredType(i).equals(part.getType())) {
                    hint = "Mantén E para instalar";
                } else {
                    hint = boiler ? "Trae una tuerca" : "Trae un tubo";
                }

                graphics.setColor(Color.YELLOW);
                graphics.drawString(hint, centerX - metrics.stringWidth(hint) / 2, area.y - 14);
            }

            if (i == activeMachine) {
                drawProgressBar(graphics, area);
            }
        }
    }

    /**
     * Dibuja sobre la máquina una barra verde que se llena
     * mientras el jugador mantiene la E.
     *
     * @param graphics pincel para dibujar la barra
     * @param area lugar que ocupa la máquina en el mapa
     */
    private void drawProgressBar(Graphics graphics, Rectangle area) {
        int barX = area.x + area.width / 2 - 50;
        int barY = area.y - 8;

        graphics.setColor(Color.DARK_GRAY);
        graphics.fillRect(barX, barY, 100, 8);

        graphics.setColor(Color.GREEN);
        graphics.fillRect(barX, barY, (int) (100 * getHoldProgress()), 8);
    }

    /**
     * Revisa si las tres calderas y las cuatro fugas ya quedaron reparadas.
     *
     * @return true cuando cada caldera recibió dos tuercas y cada fuga dos tubos
     */
    @Override
    public synchronized boolean isCompleted() {
        for (int count : installedParts) {
            if (count < partsPerMachine) {
                return false;
            }
        }

        return true;
    }
}