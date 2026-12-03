package model;

import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Zona 2, sala de máquinas, el jugador debe limpiar las piezas radioactivas en la mesa e instalarlas en el
 * generador mientras esquiva las ratas
 */
public class Zone2EngineRoom extends Zone {
    /**
     * Carpeta de las imágenes animadas del nivel
     */
    private static final String SPRITES = "/Sprites/Nivel-2/";
    /**
     * Carpeta de las imágenes fijas del nivel
     */
    private static final String FRAMES = "/frames/Nivel-2/";

    /**
     * Área del generador donde se instalan las piezas
     */
    private Rectangle centralGenerator = new Rectangle(525, 255, 160, 160);
    /**
     * Área de la mesa donde se limpian las piezas
     */
    private Rectangle cleaningTable = new Rectangle(780, 335, 130, 110);

    /**
     * Tableros eléctricos dibujados en las paredes
     */
    private Rectangle[] electricalPanels = {
            new Rectangle(355, 170, 96, 96),
            new Rectangle(680, 130, 96, 96),
            new Rectangle(1035, 235, 96, 96)
    };

    /**
     * Ventiladores dibujados en las paredes
     */
    private Rectangle[] wallVents = {
            new Rectangle(225, 225, 96, 96),
            new Rectangle(865, 185, 96, 96)
    };

    /**
     * Imágenes del fondo y la decoración
     */
    private Image backgroundImg;
    private Image ventImg;
    private Image transformerImg;
    private Image ductsImg;

    /**
     * Imágenes del generador según su estado
     */
    private Image generatorDamagedImg;
    private Image generatorAssemblyImg;
    private Image generatorOnImg;

    /**
     * Imágenes de la pieza de limpieza
     */
    private Image cleaningTableIdleImg;
    private Image cleaningTableCleaningImg;

    /**
     * Imágenes de los tableros eléctricos
     */
    private Image panelUncalibratedImg;
    private Image panelCalibratedImg;

    /**
     * Decoración del generador, cambia de imagen al instalar piezas
     */
    private Decoration generator;
    /**
     * Decoración de la mesa, cambia de imagen al limpiar
     */
    private Decoration table;

    /**
     * Indica que tableros están calibrados
     */
    private boolean[] calibratedPanels = new boolean[electricalPanels.length];

    /**
     * Tuercas y cables que hay en el piso
     */
    private List<Part> parts = new ArrayList<>();
    /**
     * Piezas instaladas en el generador
     */
    private int installedNuts;
    private int installedCables;

    /**
     * Momento en que se empezó a mantener E, 0 si no se está manteniendo
     */
    private long holdStart;
    /**
     * Milisegundos que hay que mantener E
     */
    private int holdDuration;
    /**
     * Indica si se mantuvo E en este fotograma
     */
    private boolean holding;
    /**
     * Indica si se está limpiando una pieza en este fotograma
     */
    private boolean cleaning;
    /**
     * Pastilla de yodo y traje de plomo
     */
    private List<BoilerRoomSupply> supplies = new ArrayList<>();

    /**
     * Crea la sala con su piso, máquinas, piezas, ratas y ayudas
     */
    public Zone2EngineRoom() {
        super("Zona 2: Sala de Maquinas");

        int[] xPoints = {581, 1210, 719, 67};
        int[] yPoints = {158, 343, 686, 441};
        floorArea = new Polygon(xPoints, yPoints, 4);

        loadImages();
        placeMachines();
        placeTransformersAndDucts();
        sortDecorationsByDepth();
        placeParts();
        placeRats();
        placeSupplies();
    }

    /**
     * Pone en el piso las 6 tuercas y los 4 cables
     */
    private void placeParts() {
        parts.add(new Part(240, 380, Part.NUT));
        parts.add(new Part(440, 380, Part.NUT));
        parts.add(new Part(720, 340, Part.NUT));
        parts.add(new Part(960, 300, Part.NUT));
        parts.add(new Part(280, 460, Part.NUT));
        parts.add(new Part(920, 460, Part.NUT));

        parts.add(new Part(160, 420, Part.CABLE));
        parts.add(new Part(720, 420, Part.CABLE));
        parts.add(new Part(400, 500, Part.CABLE));
        parts.add(new Part(840, 500, Part.CABLE));
    }


    /**
     * Escoge al azar dos lugares distintos, en uno queda la pastilla de yodo y en el otro el traje de plomo
     */
    private void placeSupplies() {
        List<Point> spots = new ArrayList<>(List.of(
                new Point(360, 430), new Point(1000, 300),
                new Point(600, 450), new Point(860, 410)
        ));

        Collections.shuffle(spots);
        Point iodine = spots.get(0);
        Point suit = spots.get(1);

        supplies.add(new BoilerRoomSupply(iodine.x, iodine.y, BoilerRoomSupply.Type.IODINE));
        supplies.add(new BoilerRoomSupply(suit.x, suit.y, BoilerRoomSupply.Type.LEAD_SUIT));
    }


    /**
     * Recoge con F una ayuda cercana. Si no hay, recoge una pieza siempre que el jugador no lleve otra
     *
     * @param agent jugador
     */
    @Override
    public void pickUp(Agent agent) {
        for (BoilerRoomSupply supply : supplies) {
            if (!supply.isCollected() && supply.canUse(agent) && isNear(agent, supply.getBounds())) {
                supply.setCollected(true);
                supply.applyEffect(agent);
                return;
            }
        }
        if (!agent.hasPart()) {
            for (Part part : parts) {
                if (!part.isCollected() && isNear(agent, part.getBounds())) {
                    part.setCollected(true);
                    part.applyEffect(agent);
                    break;
                }
            }
        }
    }

    /**
     * Suelta con Q la pieza a los pies del jugador
     *
     * @param agent jugador
     */
    @Override
    public void drop(Agent agent) {
        Part part = agent.dropPart();

        if (part != null) {
            part.placeAt(agent.getX() + 8, agent.getY() + 35);
        }
    }

    /**
     * Con E se limpia la pieza en la mesa o se instala en el generador si ya está limpia
     *
     * @param agent jugador
     */
    @Override
    public void action(Agent agent) {
        Part part = agent.getCarriedPart();

        if (part != null && !part.isClean() && isNear(agent, cleaningTable)) {
            cleaning = true;

            if (holdE(1500)) {
                part.cleanPart();
            }
        }

        if (part != null && part.isClean() && isNear(agent, centralGenerator)) {
            if (holdE(1000)) {
                deliverPart(agent);
            }
        }
    }


    /**
     * Cuenta el tiempo que se ha mantenido E
     *
     * @param millis milisegundos que hay que mantener la E presionada
     * @return true cuando ya se cumplió el tiempo
     */
    private boolean holdE(int millis) {
        holding = true;
        holdDuration = millis;

        if (holdStart == 0) {
            holdStart = System.currentTimeMillis();
        }

        return System.currentTimeMillis() - holdStart >= millis;
    }

    /**
     * Instala la pieza en el generador y cambia su imagen
     *
     * @param agent jugador que entrega la pieza
     */
    private void deliverPart(Agent agent) {
        Part part = agent.dropPart();

        if (part.getType().equals(Part.NUT)) {
            installedNuts++;
        } else {
            installedCables++;
        }

        if (installedNuts == 6 && installedCables == 4) {
            showGeneratorOn();
        } else {
            showGeneratorAssembly();
        }
    }

    /**
     * Calcula cuánto se ha llenado la barra de progreso
     *
     * @return valor entre 0 o 1
     */
    private double getHoldProgress() {
        if (holdStart == 0) {
            return 0;
        }

        double progress = (double) (System.currentTimeMillis() - holdStart) / holdDuration;

        if (progress > 1) {
            progress = 1;
        }

        return progress;
    }

    /**
     * Dibuja la barra de progreso encima de una máquina
     *
     * @param graphics contexto gráfico de Swing
     * @param area     área de la máquina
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
     * Dibuja las piezas que siguen en el piso
     *
     * @param graphics contexto gráfico de Swing
     */
    private void drawParts(Graphics graphics) {
        for (Part part : parts) {
            if (!part.isCollected()) {
                part.draw(graphics);
            }
        }
    }

    /**
     * Dibuja las ayudas que no se han recogido
     *
     * @param graphics contexto gráfico de Swing
     */
    private void drawSupplies(Graphics graphics) {
        for (BoilerRoomSupply supply : supplies) {
            if (!supply.isCollected()) {
                supply.draw(graphics);
            }
        }
    }

    /**
     * Dibuja el nombre de las máquinas y una pista cuando el jugador está cerca
     *
     * @param graphics contexto gráfico de Swing
     * @param agent    jugador
     */
    private void drawMachineLabels(Graphics graphics, Agent agent) {
        Part part = agent.getCarriedPart();

        String tableHint = null;

        if (isNear(agent, cleaningTable)) {
            if (part == null) {
                tableHint = "Trae una pieza sucia";
            } else if (part.isClean()) {
                tableHint = "Esta pieza ya esta limpia";
            } else {
                tableHint = "Manten E para limpiar";
            }
        }

        drawLabel(graphics, "MESA DE LIMPIEZA", tableHint, cleaningTable);

        String generatorHint = null;

        if (isNear(agent, centralGenerator)) {
            if (part == null) {
                generatorHint = "Trae una pieza limpia";
            } else if (part.isClean()) {
                generatorHint = "Manten E para instalar";
            } else {
                generatorHint = "Primero limpia la pieza";
            }
        }

        drawLabel(graphics, "GENERADOR", generatorHint, centralGenerator);

        if (holdStart != 0) {
            if (isNear(agent, cleaningTable)) {
                drawProgressBar(graphics, cleaningTable);
            } else {
                drawProgressBar(graphics, centralGenerator);
            }
        }
    }

    /**
     * Dibuja un título y una pista centrada encima de un área
     *
     * @param graphics contexto gráfico de Swing
     * @param title    nombre de la máquina
     * @param hint     pista en amarillo
     * @param area     área de la máquina
     */
    private void drawLabel(Graphics graphics, String title, String hint, Rectangle area) {
        graphics.setFont(new Font("Arial", Font.BOLD, 13));

        FontMetrics metrics = graphics.getFontMetrics();
        int centerX = area.x + area.width / 2;

        graphics.setColor(Color.WHITE);
        graphics.drawString(title, centerX - metrics.stringWidth(title) / 2, area.y - 30);

        if (hint != null) {
            graphics.setColor(Color.YELLOW);
            graphics.drawString(hint, centerX - metrics.stringWidth(hint) / 2, area.y - 14);
        }
    }

    /**
     * Carga todas las imágenes del nivel
     */
    private void loadImages() {
        backgroundImg = loadImage("/mapas_niveles/nivel2_fondo.png");

        ventImg = loadImage(FRAMES + "decoracion/decoracion_ventilacion.png");
        transformerImg = loadImage(FRAMES + "decoracion/decoracion_transformador.png");
        ductsImg = loadImage(FRAMES + "decoracion/decoracion_conductos.png");

        generatorDamagedImg = loadImage(SPRITES + "generador/generador_danado.gif");
        generatorAssemblyImg = loadImage(SPRITES + "generador/generador_ensamblaje.gif");
        generatorOnImg = loadImage(SPRITES + "generador/generador_encendido.gif");

        cleaningTableIdleImg = loadImage(SPRITES + "mesa_limpieza/mesa_limpieza_inactiva.gif");
        cleaningTableCleaningImg = loadImage(SPRITES + "mesa_limpieza/mesa_limpieza_limpiando.gif");

        panelUncalibratedImg = loadImage(SPRITES + "tablero_electrico/tablero_descalibrado.gif");
        panelCalibratedImg = loadImage(SPRITES + "tablero_electrico/tablero_calibrado.gif");
    }

    /**
     * Pone el generador y la mesa de limpieza, su base marca hasta donde se puede acercar el jugador
     */
    private void placeMachines() {
        Polygon generatorBase = new Polygon(
                new int[]{25, 80, 135, 80},
                new int[]{115, 142, 115, 88}, 4);

        Polygon tableBase = new Polygon(
                new int[]{18, 65, 112, 65},
                new int[]{75, 98, 75, 52}, 4);

        generator = new Decoration(generatorDamagedImg, centralGenerator, generatorBase);
        table = new Decoration(cleaningTableIdleImg, cleaningTable, tableBase);

        addDecoration(generator);
        addDecoration(table);
    }

    /**
     * Pone los transformadores y conductos que forman los pasillos
     */
    private void placeTransformersAndDucts() {
        Polygon transformerBase = new Polygon(
                new int[]{18, 55, 92, 55},
                new int[]{85, 105, 85, 65}, 4);

        Polygon ductsBase = new Polygon(
                new int[]{16, 60, 104, 60},
                new int[]{64, 84, 64, 44}, 4);

        // Grupo superior, detrás del generador.
        addDecoration(new Decoration(transformerImg, new Rectangle(640, 175, 110, 120), transformerBase));
        addDecoration(new Decoration(transformerImg, new Rectangle(720, 202, 110, 120), transformerBase));
        addDecoration(new Decoration(ductsImg, new Rectangle(805, 240, 120, 96), ductsBase));

        // Pasillo izquierdo.
        addDecoration(new Decoration(ductsImg, new Rectangle(390, 265, 120, 96), ductsBase));
        addDecoration(new Decoration(transformerImg, new Rectangle(315, 300, 110, 120), transformerBase));

        // Grupo inferior, frente al generador.
        addDecoration(new Decoration(transformerImg, new Rectangle(510, 455, 110, 120), transformerBase));
        addDecoration(new Decoration(transformerImg, new Rectangle(590, 485, 110, 120), transformerBase));
        addDecoration(new Decoration(ductsImg, new Rectangle(675, 515, 120, 96), ductsBase));

        addDecoration(new Decoration(transformerImg, new Rectangle(1005, 330, 110, 120), transformerBase));
    }

    /**
     * Pone las 5 ratas en la sala
     */
    private void placeRats() {
        enemies.add(new RadioactivedRat(640, 260));
        enemies.add(new RadioactivedRat(1040, 340));
        enemies.add(new RadioactivedRat(800, 500));
        enemies.add(new RadioactivedRat(480, 430));
        enemies.add(new RadioactivedRat(510, 300));
    }

    /**
     * @return ratas de la zona
     */
    public List<Enemy> getRats() {
        return getEnemies();
    }

    /**
     * Dibuja las ratas muertas debajo de todo lo demás
     *
     * @param graphics contexto gráfico de swing
     */
    private void drawDeadRats(Graphics graphics) {
        for (Enemy rat : enemies) {
            if (!rat.isAlive()) {
                rat.draw(graphics);
            }
        }
    }


    /**
     * Muestra el generador mientras se arma
     */
    public void showGeneratorAssembly() {
        generator.setImage(generatorAssemblyImg);
    }

    /**
     * Muestra el generador encendido
     */
    public void showGeneratorOn() {
        generator.setImage(generatorOnImg);
    }

    /**
     * Cambia la imagen de la mesa según si está limpiando
     *
     * @param cleaning true si se está limpiando una pieza
     */
    public void setTableCleaning(boolean cleaning) {
        if (cleaning) {
            table.setImage(cleaningTableCleaningImg);
        } else {
            table.setImage(cleaningTableIdleImg);
        }
    }

    /**
     * Marca un tablero eléctrico como calibrado
     *
     * @param index posición del tablero
     */
    public void calibratePanel(int index) {
        calibratedPanels[index] = true;
    }

    /**
     * En esta zona los pies completos deben estar dentro del piso
     *
     * @param feet área de los pies
     * @return true si están dentro del piso
     */
    @Override
    protected boolean isOnFloor(Rectangle feet) {
        return floorArea.contains(feet);
    }

    /**
     * Reinicia la barra si se soltó E y actualiza la mesa
     *
     * @param agent jugador
     */
    @Override
    public void update(Agent agent) {
        if (!holding) {
            holdStart = 0;
        }

        setTableCleaning(cleaning);
        holding = false;
        cleaning = false;
    }

    /**
     * Dibuja la sala sin ordenar al jugador con las máquinas
     *
     * @param graphics contexto gráfico de swing
     * @param agent    jugador
     */
    @Override
    public synchronized void draw(Graphics graphics, Agent agent) {
        drawBackgroundAndWalls(graphics);
        drawParts(graphics);
        drawSupplies(graphics);
        drawDeadRats(graphics);
        drawDecorations(graphics);

        for (Enemy rat : enemies) {
            if (rat.isAlive()) {
                rat.draw(graphics);
            }
        }
        drawMachineLabels(graphics, agent);
    }

    /**
     * Dibuja la sala con el jugador y las ratas en orden de profundidad
     *
     * @param graphics  contexto gráfico de swing
     * @param agent     jugador
     * @param drawAgent acción que dibuja el jugador
     */
    @Override
    public synchronized void drawScene(Graphics graphics, Agent agent, Runnable drawAgent) {
        drawBackgroundAndWalls(graphics);
        drawParts(graphics);
        drawSupplies(graphics);
        drawDeadRats(graphics);
        drawDecorationsWithAgent(graphics, agent, drawAgent, enemies);
        drawMachineLabels(graphics, agent);
    }

    /**
     * Dibuja el fondo, los ventiladores y los tableros de las paredes
     *
     * @param graphics contexto gráfico de swing
     */
    private void drawBackgroundAndWalls(Graphics graphics) {
        graphics.drawImage(backgroundImg, 0, 0, 1280, 720, null);

        for (int i = 0; i < wallVents.length; i++) {
            drawOnWall(graphics, ventImg, wallVents[i], i == 0);
        }

        for (int i = 0; i < electricalPanels.length; i++) {
            Image panelImg = panelUncalibratedImg;

            if (calibratedPanels[i]) {
                panelImg = panelCalibratedImg;
            }

            drawOnWall(graphics, panelImg, electricalPanels[i], i == 0);
        }
    }

    /**
     * Dibuja una imagen en la pared. En la pared izquierda se voltea para que mire hacia el lado correcto
     *
     * @param graphics contexto gráfico de swing
     * @param image    imagen que se dibuja
     * @param area     lugar en la pared
     * @param mirrored true si se dibuja volteado
     */
    private void drawOnWall(Graphics graphics, Image image, Rectangle area, boolean mirrored) {
        if (mirrored) {
            graphics.drawImage(image, area.x + area.width, area.y,
                    -area.width, area.height, null);
        } else {
            graphics.drawImage(image, area.x, area.y, area.width, area.height, null);
        }
    }


    /**
     * El nivel se completa al instalar 6 tuercas y 4 cables
     *
     * @return true si el nivel está completado
     */
    @Override
    public boolean isCompleted() {
        return installedNuts == 6 && installedCables == 4;
    }

    /**
     * @return avance de las piezas instaladas
     */
    @Override
    public String getObjectiveText() {
        return "Tuercas: " + installedNuts + "/6   Cables: " + installedCables + "/4";
    }
}