import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import javax.swing.JLabel;
import javax.swing.JPanel;

public class Jugador {

    private final int TOTAL_CARTAS = 10;
    private final int SEPARACION = 40;
    private final int MARGEN = 10;
    private Carta[] cartas = new Carta[TOTAL_CARTAS];
    private Random r = new Random();

    public void repartir() {
        for (int i = 0; i < TOTAL_CARTAS; i++) {
            cartas[i] = new Carta(r);
        }
    }

    public void mostrar(JPanel pnl) {
        pnl.removeAll();
        int posicion = MARGEN;
        JLabel[] lblCartas = new JLabel[TOTAL_CARTAS];
        int z = 0;
        for (Carta carta : cartas) {
            lblCartas[z] = carta.mostrar(pnl, posicion, MARGEN);
            posicion += SEPARACION;
            z++;
        }

        z = lblCartas.length - 1;
        for (JLabel lbl : lblCartas) {
            pnl.setComponentZOrder(lbl, z);
            z--;
        }

        pnl.repaint();
    }

    public String getGrupos() {
        String resultado = "No se encontraron grupos";

        int[] contadores = new int[NombreCarta.values().length];
        for (Carta carta : cartas) {
            contadores[carta.getNombre().ordinal()]++;
        }

        List<String> escaleras = buscarEscaleras();

        boolean hayGrupos = false;
        for (int contador : contadores) {
            if (contador >= 2) {
                hayGrupos = true;
                break;
            }
        }

        if (hayGrupos || !escaleras.isEmpty()) {
            resultado = "Se hallaron los siguientes grupos:\n";
            
            for (int p = 0; p < contadores.length; p++) {
                int contador = contadores[p];
                if (contador >= 2) {
                    resultado += Grupo.values()[contador] + " de " + NombreCarta.values()[p] + "\n";
                }
            }
            
            for (String escalera : escaleras) {
                resultado += escalera + "\n";
            }
            
            int puntaje = 0;
            String cartasSobrantes = "";
            
            boolean[] cartasUsadas = new boolean[TOTAL_CARTAS];
            
            // marcar cartas en grupos
            for (int i = 0; i < cartas.length; i++) {
                NombreCarta nombre = cartas[i].getNombre();
                if (contadores[nombre.ordinal()] >= 2) {
                    cartasUsadas[i] = true;
                }
            }
            
            // marcar cartas en escaleras
            marcarCartasEscaleras(cartasUsadas);
            
            // calcular puntaje con cartas sobrantes
            List<String> sobrantes = new ArrayList<>();
            for (int i = 0; i < cartas.length; i++) {
                if (!cartasUsadas[i]) {
                    puntaje += getValorCarta(cartas[i].getNombre());
                    sobrantes.add(cartas[i].getNombre() + " de " + cartas[i].getPinta().toString().toLowerCase());
                }
            }
            
            if (sobrantes.isEmpty()) {
                cartasSobrantes = "Ninguna";
            } else {
                cartasSobrantes = "";
                for (int i = 0; i < sobrantes.size(); i++) {
                    if (i > 0) cartasSobrantes += ", ";
                    cartasSobrantes += sobrantes.get(i);
                }
            }
            
            resultado += "\nPuntaje (Sobrantes): " + puntaje + " puntos";
            resultado += "\nSobran: " + cartasSobrantes;
        }
        return resultado;
    }

    private List<String> buscarEscaleras() {
        List<String> escaleras = new ArrayList<>();
        
        // separar cartas por pinta
        List<Carta>[] cartasPorPinta = new List[Pinta.values().length];
        for (int i = 0; i < cartasPorPinta.length; i++) {
            cartasPorPinta[i] = new ArrayList<>();
        }
        
        for (Carta carta : cartas) {
            cartasPorPinta[carta.getPinta().ordinal()].add(carta);
        }
        
        // buscar escaleras en cada pinta
        for (int p = 0; p < cartasPorPinta.length; p++) {
            List<Carta> cartasDePinta = cartasPorPinta[p];
            if (cartasDePinta.size() >= 3) {
                String escalera = buscarEscaleraEnPinta(cartasDePinta, Pinta.values()[p]);
                if (escalera != null) {
                    escaleras.add(escalera);
                }
            }
        }
        
        return escaleras;
    }
    
    private String buscarEscaleraEnPinta(List<Carta> cartasDePinta, Pinta pinta) {
        List<Integer> valores = new ArrayList<>();
        for (Carta carta : cartasDePinta) {
            valores.add(carta.getNombre().ordinal());
        }
        
        // ordenar valores
        for (int i = 0; i < valores.size() - 1; i++) {
            for (int j = i + 1; j < valores.size(); j++) {
                if (valores.get(i) > valores.get(j)) {
                    int temp = valores.get(i);
                    valores.set(i, valores.get(j));
                    valores.set(j, temp);
                }
            }
        }
        
        // buscar secuencia
        List<Integer> secuencia = new ArrayList<>();
        secuencia.add(valores.get(0));
        
        for (int i = 1; i < valores.size(); i++) {
            if (valores.get(i) == valores.get(i-1) + 1) {
                secuencia.add(valores.get(i));
            } else if (valores.get(i) != valores.get(i-1)) {
                if (secuencia.size() >= 3) {
                    return crearTextoEscalera(secuencia, pinta);
                }
                secuencia.clear();
                secuencia.add(valores.get(i));
            }
        }
        
        if (secuencia.size() >= 3) {
            return crearTextoEscalera(secuencia, pinta);
        }
        
        return null;
    }
    
    private String crearTextoEscalera(List<Integer> valores, Pinta pinta) {
        String texto = "Escalera de " + pinta.toString().toLowerCase() + ": ";
        
        for (int i = 0; i < valores.size(); i++) {
            if (i > 0) texto += ", ";
            texto += NombreCarta.values()[valores.get(i)];
        }
        
        return texto;
    }
    
    private void marcarCartasEscaleras(boolean[] cartasUsadas) {
        List<Carta>[] cartasPorPinta = new List[Pinta.values().length];
        for (int i = 0; i < cartasPorPinta.length; i++) {
            cartasPorPinta[i] = new ArrayList<>();
        }
        
        for (int i = 0; i < cartas.length; i++) {
            cartasPorPinta[cartas[i].getPinta().ordinal()].add(cartas[i]);
        }
        
        for (List<Carta> cartasDePinta : cartasPorPinta) {
            if (cartasDePinta.size() >= 3) {
                marcarEscaleraEnPinta(cartasDePinta, cartasUsadas);
            }
        }
    }
    
    private void marcarEscaleraEnPinta(List<Carta> cartasDePinta, boolean[] cartasUsadas) {
        List<Integer> valores = new ArrayList<>();
        List<Integer> indices = new ArrayList<>();
        
        for (int i = 0; i < cartas.length; i++) {
            for (Carta cartaDePinta : cartasDePinta) {
                if (cartas[i] == cartaDePinta) {
                    valores.add(cartas[i].getNombre().ordinal());
                    indices.add(i);
                    break;
                }
            }
        }
        
        // ordenar
        for (int i = 0; i < valores.size() - 1; i++) {
            for (int j = i + 1; j < valores.size(); j++) {
                if (valores.get(i) > valores.get(j)) {
                    int tempVal = valores.get(i);
                    valores.set(i, valores.get(j));
                    valores.set(j, tempVal);
                    
                    int tempIdx = indices.get(i);
                    indices.set(i, indices.get(j));
                    indices.set(j, tempIdx);
                }
            }
        }
        
        // marcar secuencias
        List<Integer> secuenciaIndices = new ArrayList<>();
        secuenciaIndices.add(indices.get(0));
        
        for (int i = 1; i < valores.size(); i++) {
            if (valores.get(i) == valores.get(i-1) + 1) {
                secuenciaIndices.add(indices.get(i));
            } else if (valores.get(i) != valores.get(i-1)) {
                if (secuenciaIndices.size() >= 3) {
                    for (int idx : secuenciaIndices) {
                        cartasUsadas[idx] = true;
                    }
                }
                secuenciaIndices.clear();
                secuenciaIndices.add(indices.get(i));
            }
        }
        
        if (secuenciaIndices.size() >= 3) {
            for (int idx : secuenciaIndices) {
                cartasUsadas[idx] = true;
            }
        }
    }

    private int getValorCarta(NombreCarta nombre) {
        if (nombre == NombreCarta.AS || nombre == NombreCarta.JACK || 
            nombre == NombreCarta.QUEEN || nombre == NombreCarta.KING) {
            return 10;
        } else if (nombre == NombreCarta.DOS) {
            return 2;
        } else if (nombre == NombreCarta.TRES) {
            return 3;
        } else if (nombre == NombreCarta.CUATRO) {
            return 4;
        } else if (nombre == NombreCarta.CINCO) {
            return 5;
        } else if (nombre == NombreCarta.SEIS) {
            return 6;
        } else if (nombre == NombreCarta.SIETE) {
            return 7;
        } else if (nombre == NombreCarta.OCHO) {
            return 8;
        } else if (nombre == NombreCarta.NUEVE) {
            return 9;
        } else if (nombre == NombreCarta.DIEZ) {
            return 10;
        }
        return 0;
    }
}
