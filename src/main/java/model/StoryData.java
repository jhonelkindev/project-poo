package model;

/**
 * Guarda el guion del juego: las escenas de la intro, las tarjetas
 * de cada zona, el final y el game over.
 *
 * @author Mariana Ocampo
 * @version 1.0
 */
public class StoryData {

    /**
     * Escenas de la intro, antes del nivel 1 (paneles 1 al 5)
     *
     * @param playerName nombre que escribió el jugador
     * @return arreglo con las escenas de la intro
     */
    public static StoryScene[] getIntro(String playerName) {
        return new StoryScene[]{
                new StoryScene("/frames/paneles_historia/01_planta.png", new String[]{
                        "Narrador: Planta nuclear Helix, reactor 7. Líder en energía nuclear, 0 incidentes desde su construcción."
                }),
                new StoryScene("/frames/paneles_historia/02_doctor_uranio.png", new String[]{
                        "Doctor Uranio: Este será el siguiente paso de la revolución humana... y me llamaban loco."
                }),
                new StoryScene("/frames/paneles_historia/03_explosion.png", new String[]{
                        "Narrador: Un experimento prohibido, más allá de la comprensión y la ética humana, desestabilizó el núcleo y provocó una explosión.",
                        "Narrador: Sin embargo, nadie en la ciudad se enteró."
                }),
                new StoryScene("/frames/paneles_historia/04_encubrimiento.png", new String[]{
                        "Ejecutivo: Nadie puede enterarse de este pequeño inconveniente. Llama al agente " + playerName + ".",
                        "Asistente: Pero la radiació-",
                        "Ejecutivo: Haga su trabajo."
                }),
                new StoryScene("/frames/paneles_historia/05_llamada_del_agente.png", new String[]{
                        "Agente " + playerName + ", tenemos una fuga menor en la planta. Nada grave. Entra, repara y sales. Le pagaremos el triple."
                })
        };
    }

    /**
     * Tarjeta que aparece antes del nivel 1
     *
     * @return arreglo con la escena de la zona 1
     */
    public static StoryScene[] getZone1() {
        return new StoryScene[]{
                new StoryScene("/images/zona_1.png", new String[]{
                        "Las tuberías están rotas y el vapor sube cada segundo. Repara la tubería antes de que no puedas ver nada. Cuidado con el vapor: está que arde."
                })
        };
    }

    /**
     * Tarjeta que aparece antes del nivel 2
     *
     * @return arreglo con la escena de la zona 2
     */
    public static StoryScene[] getZone2() {
        return new StoryScene[]{
                new StoryScene("/images/zona_2.png", new String[]{
                        "El generador se descompuso: recoge las tuercas y reconstrúyelo. Cuidado, las ratas no son precisamente comunes."
                })
        };
    }

    /**
     * Escenas antes del nivel 3: el Doctor Uranio (panel 7) y la tarjeta de la zona 3
     *
     * @return arreglo con las escenas de la zona 3
     */
    public static StoryScene[] getZone3() {
        return new StoryScene[]{
                new StoryScene("/frames/paneles_historia/07_revelacion_doctor.png", new String[]{
                        "Doctor Uranio: ¿En serio crees que les importas? Hace 5 años yo era su mejor hombre y mírame ahora: me tratan peor que a la escoria."
                }),
                new StoryScene("/images/zona_3.png", new String[]{
                        "El núcleo está expuesto. Coloca 3 barras para contenerlo antes de que la inestabilidad del uranio provoque una segunda explosión. Esta vez no será tan pequeña."
                })
        };
    }

    /**
     * Escenas del final, cuando el jugador gana (paneles 8 al 12)
     *
     * @param playerName nombre que escribió el jugador
     * @return arreglo con las escenas del final
     */
    public static StoryScene[] getEnding(String playerName) {
        return new StoryScene[]{
                new StoryScene("/frames/paneles_historia/08_derrota_doctor.png", new String[]{
                        "..."
                }),
                new StoryScene("/frames/paneles_historia/09_falsa_recompensa.png", new String[]{
                        "Excelente trabajo, agente " + playerName + ". La corporación se encargará de recompensarlo como corresponde.",
                        "Por ahora, entréguenos todo lo que encontró en el reactor; hay que mandarlo al laboratorio para exámenes. Simple burocracia."
                }),
                new StoryScene("/frames/paneles_historia/10_entrega_pruebas.png", new String[]{
                        playerName + ": Sobre el pago, quería saber si-"
                }),
                new StoryScene("/frames/paneles_historia/11_traicion_corporacion.png", new String[]{
                        "*BANG*"
                }, "disparo.wav"),
                new StoryScene("/frames/paneles_historia/12_televisor.png", new String[]{
                        "Noticiero: Accidente en el reactor 7 de la planta nuclear Helix, sin víctimas mortales."
                })
        };
    }

    /**
     * Escena cuando el jugador pierde (se acaban las vidas o el tiempo)
     *
     * @return arreglo con la escena de game over
     */
    public static StoryScene[] getGameOver() {
        return new StoryScene[]{
                new StoryScene("/frames/paneles_historia/Game_Over_Explosion.png", new String[]{
                        "ALERTA NACIONAL: Accidente nuclear. Busque refugio, esto no es un simulacro."
                }, "game_over.wav")
        };
    }
}