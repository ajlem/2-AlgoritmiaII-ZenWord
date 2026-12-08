/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package com.zen.zenword;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.ConstraintSet;

import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Html;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;

public class MainActivity extends AppCompatActivity {

    //region VARIABLES
    int anchuraPantalla;
    int alturaPantalla;
    int wordLength = 3; //Mínimo 3 máximo 7, de manera aleatoria
    int Bonus = 0;
    int totalPalabrasPosibles = 0;
    int colorBase = 0xFFBB2D00;
    int[] botones = new int[]{R.id.letra1, R.id.letra2, R.id.letra3, R.id.letra4, R.id.letra5, R.id.letra6, R.id.letra7};
    int[] botonesVisibles = new int[0]; //para el shuffle etc
    int[] guidelineIDs = new int[]{R.id.guideline12, R.id.guideline13, R.id.guideline14, R.id.guideline15, R.id.guideline16/*,R.id.guideline17*/};

    HashMap<String, String> validos = new HashMap<>(); //Mapping <Palabra SIN ACENTOS, Misma palabra pero CON ACENTOS> Hash porque es eficiente (PUT, GET O(1))
    HashMap<Integer, HashSet<String>> longitudes = new HashMap<>(); //Mapping <Número de letras, SET de palabras (SIN ACENTO) que tienen ese número de letras (.length())>
    //HashSet por comodidad (podría ser UnsortedArrayList por ejemplo), aunque el HashMap es por la eficiencia (get, contains O(1))
    HashMap<Integer, HashSet<String>> soluciones = new HashMap<>(); //Mapping <Número de letras, SET de palabras (SIN ACENTO) solución con ese número de letras (.length())>
    //Ídem que longitudes
    HashMap<String, Integer> ocultas = new HashMap<>(); //Mapping <Palabra oculta tras los textviews, índice en el array de guidelineIDs>
    // Son pocos valores así que la eficiencia no debería afectar casi nada, igualmente HashMap debido a que su mayoría de operaciones son O(1)
    TreeMap<String, Integer> solucionesEncontradas = new TreeMap<>(); //Mapping: <Palabra encontrada CON ACENTOS, Numero que indica si ha aparecido antes>
    // Tree para que salga ordenada en TextView y diálogo de bonus, ya que tree ordena automáticamente por orden alfabético en este caso, y sus operaicones son O(log n)
    HashMap<String, Integer> numeroAparicionesLetra = new HashMap<>(); //Mapping <Letra de la palabra seleccionada,número de veces que aparece>
    //Para hacer el círculo de letras, HashMap por O(1) en .get() y demás
    HashMap<Integer, TextView[]> mapPositionTextview = new HashMap<>(); //De algún modo hay que vincular unos TextView[] a una posición
    //HashMap porque no necesitamos realmente ordenarlo, y lo usamos para .get(), .put()... complejidad O(1)

    //endregion

    //region INICIALIZACIÓN
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Random random = new Random();
        DisplayMetrics displayMetrics = new DisplayMetrics(); //Calcular la dimension de cada componente.
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        anchuraPantalla = displayMetrics.widthPixels;
        alturaPantalla = displayMetrics.heightPixels;

        int low = 3;
        int high = 8;
        wordLength = random.nextInt(high - low) + low;

        accCatDic(); // Acceder al ejecutar app
        cambiarTextoEncontradas();
        enableViews(R.id.myConstraintLayout);
        View mcl = findViewById(R.id.myConstraintLayout);
        reiniciar(mcl);
    }
    //endregion

    //region FUNCIONES PARA LOS BOTONES
    public void clear(View v) {
        TextView uwu = findViewById(R.id.paraulaEntrada);
        uwu.setText("");
        for (int btnID : botones) {
            Button btn = findViewById(btnID);
            btn.setEnabled(true);
            btn.setBackgroundColor(colorBase); //Cambiar al color global de los componentes que cambian de color
        }
    }

    public void setLletra(View view) {
        TextView textView = (TextView) findViewById(R.id.paraulaEntrada);

        Button btn = (Button) view;

        String letra = btn.getText().toString();

        textView.setText(textView.getText().toString() + letra);

        btn.setEnabled(false);
        btn.setBackgroundColor(Color.GRAY); //GRIS = DESACTIVADO
    }

    public void onShuffleClicked(View view) {
        Button[] buttons = new Button[botonesVisibles.length];
        for (int i = 0; i < botonesVisibles.length; i++) {
            buttons[i] = findViewById(botonesVisibles[i]);
        }

        // Arrays para almacenar las propiedades de los botones
        String[] buttonTexts = new String[botonesVisibles.length];
        boolean[] buttonEnabledStates = new boolean[botonesVisibles.length];

        // Almacenar las propiedades actuales de los botones
        for (int i = 0; i < buttons.length; i++) {
            buttonTexts[i] = buttons[i].getText().toString();
            buttonEnabledStates[i] = buttons[i].isEnabled();
        }

        // Barajar los arrays de propiedades conjuntamente
        shuffleArrays(buttonTexts, buttonEnabledStates);

        // Aplicar las propiedades barajadas a los botones
        for (int i = 0; i < buttons.length; i++) {
            buttons[i].setText(buttonTexts[i]);
            buttons[i].setEnabled(buttonEnabledStates[i]);
            buttons[i].setBackgroundColor(buttonEnabledStates[i] ? colorBase : Color.GRAY);
        }
    }

    public void shuffleArrays(String[] texts, boolean[] enabledStates) {
        Random rnd = new Random();
        for (int i = texts.length - 1; i > 0; i--) {
            int index = rnd.nextInt(i + 1);

            // Intercambiar textos
            String text = texts[index];
            texts[index] = texts[i];
            texts[i] = text;

            // Intercambiar estados de habilitación
            boolean enabledState = enabledStates[index];
            enabledStates[index] = enabledStates[i];
            enabledStates[i] = enabledState;
        }
    }

    public void showBonusDialog(View v) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        int count = 0;
        Iterator<Map.Entry<String,Integer>> iteratorEncontradas = solucionesEncontradas.entrySet().iterator();
        while (iteratorEncontradas.hasNext()) {
            count++;
            iteratorEncontradas.next();
        }
        builder.setTitle("Encertades (" + count + " de " + totalPalabrasPosibles + "):");

        List<String> palabrasOrdenadas = new ArrayList<>();

        Iterator<Map.Entry<String, Integer>> iterator = solucionesEncontradas.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Integer> entry = iterator.next();
            palabrasOrdenadas.add(entry.getKey());
        }

        String mensaje = String.join(", ", palabrasOrdenadas);

        builder.setMessage(mensaje);
        builder.setPositiveButton("OK", null);

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    public void ayuda(View w) {
        if (Bonus >= 5) {
            // Inicializamos el iterador sobre las entradas del mapa
            Iterator<Map.Entry<Integer, TextView[]>> iterator = mapPositionTextview.entrySet().iterator();

            // Lista para almacenar las entradas que cumplen la condición
            List<Map.Entry<Integer, TextView[]>> primerTvVacio = new ArrayList<>();

            // Iteramos sobre las entradas del mapa
            while (iterator.hasNext()) {
                Map.Entry<Integer, TextView[]> entry = iterator.next();
                TextView[] textViews = entry.getValue();

                // Verificamos si el primer TextView tiene texto vacío
                if (textViews.length > 0 && textViews[0].getText().toString().isEmpty()) {
                    primerTvVacio.add(entry);
                }
            }

            // Ahora seleccionamos aleatoriamente una entrada que cumpla la condición
            if (!primerTvVacio.isEmpty()) {
                Bonus = Bonus - 5; //solo restamos si hay algo que restar
                Random random = new Random();
                Map.Entry<Integer, TextView[]> randomEntry = primerTvVacio.get(random.nextInt(primerTvVacio.size()));

                Integer posicion = randomEntry.getKey();   // Hemos usado el getKey() de este entrada directamente porque ya habíamos conseguido este entrada con el iterator y lo habíamos guardado en el List.
                TextView[] textViews = randomEntry.getValue();
                String pista = "";

                Iterator<Map.Entry<String, Integer>> iteratorOcultas = ocultas.entrySet().iterator();
                while (iteratorOcultas.hasNext()) {
                    Map.Entry<String, Integer> entry = iteratorOcultas.next();
                    String palabraOculta = entry.getKey();
                    Integer conteo = entry.getValue();

                    if (conteo == posicion) {
                        pista = palabraOculta;
                        break;
                    }
                }

                // Establecemos el texto del primer TextView del array a la pista encontrada
                if (textViews.length > 0) {
                    textViews[0].setText(String.valueOf(pista.charAt(0)));
                }

            } else {
                //CASO DONDE TODOS TIENEN PRIMERA LETRA.
                mostrarMensaje("Todas las palabras ocultas restantes tienen ayuda!", false);
            }
        } else {
            mostrarMensaje("Bonus insuficiente!", false);
        }
    }
    //endregion

    //region FUNCIONES AUXILIARES
    /**
     * @param guia El id de guideLine debajo el cual se crea un conjunto de
     * textview.
     * @param letras El tamaño de la palabra, la cantidad de textview requerido.
     * @return Un array de TextViews con propiedades dinamicas. Este metodo crea
     * una fila de TextViews ajustando sus tamaños y posición donde se ubican
     * que sirven para poner las letras de una palabra oculta posteriormente.
     * Cabe mencionar el uso del mapeo del id de guideLine con el conjunto de TV
     * 'mapPositionTextview' , de esta manera conseguimos guardar la
     * correspondencia de cada guideLine con su set de TV.
     */
    public TextView[] crearFilaTextViews(int guia, int letras) {  //El id de guideLine (el guideline superior) y la cantidad de letras
        ConstraintLayout layout = findViewById(R.id.myConstraintLayout);
        // Asegúrate de que cantidad esté en el rango permitido
        if (letras < 1 || letras > 7) {
            throw new IllegalArgumentException("Cantidad debe ser entre 1 y 7");
        }

        // Obtener las dimensiones de la pantalla
        DisplayMetrics metrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(metrics);
        int screenWidth = metrics.widthPixels;
        int screenHeight = metrics.heightPixels;

        // Calcular el tamaño de cada TextView (7% del ancho y alto de la pantalla)
        int textViewSize = (int) (0.08 * screenWidth);

        // Calcular el tamaño del margen entre TextViews (1% del ancho de la pantalla)
        int separationMargin = (int) (0.01 * screenWidth);

        // Calcular el margen total para centrar los TextView horizontalmente
        int totalWidth = (textViewSize * letras) + (separationMargin * (letras - 1));//int totalWidth = textViewSize * letras;
        int sideMargin = (screenWidth - totalWidth) / 2;

        TextView[] textViews = new TextView[letras];

        for (int i = 0; i < letras; i++) {
            // Crear y configurar cada TextView
            TextView textView = new TextView(this);
            int viewId = View.generateViewId();
            textView.setId(viewId);
            textView.setText("");
            textView.setTextColor(0xFFFFFFFF); // Color blanco para el texto
            textView.setBackgroundColor(colorBase); // Color global de base para el fondo
            textView.setWidth(textViewSize);
            textView.setHeight(textViewSize);
            textView.setGravity(Gravity.CENTER);

            // Añadir el TextView al layout
            layout.addView(textView);
            textViews[i] = textView;

            // Configurar restricciones del ConstraintLayout
            ConstraintSet constraintSet = new ConstraintSet();
            constraintSet.clone(layout);

            constraintSet.connect(viewId, ConstraintSet.TOP, guia, ConstraintSet.TOP);

            // Establecer START y END dependiendo del índice
            if (i == 0) {
                constraintSet.connect(viewId, ConstraintSet.START, ConstraintSet.PARENT_ID, ConstraintSet.START, sideMargin);
            } else {
                constraintSet.connect(viewId, ConstraintSet.START, textViews[i - 1].getId(), ConstraintSet.END, separationMargin);
            }

            if (i == letras - 1) {
                constraintSet.connect(viewId, ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END, sideMargin);
            }

            // Aplicar el conjunto de restricciones
            constraintSet.applyTo(layout);
        }

        return textViews;
    }

    /**
     * Especificación: han de ser ambas palabras SIN ACENTO
     *
     * @param p1 La palabra referencia para la comparación
     * @param p2 La palabra que será comparada
     * @return Un método que usa mapeo para ver si la segunda palabra puede ser
     * formada por las letras de la primera palabra
     */
    public boolean esPalabraSolucion(String p1, String p2) {
        char[] chars = p1.toCharArray();
        HashMap<Character, Integer> deLoco = new HashMap<Character, Integer>();
        //Construir mapping
        for (char c : chars) {
            Integer aux = deLoco.get(c);
            if (aux == null) {
                deLoco.put(c, 1);
            } else {
                deLoco.put(c, aux + 1);
            }
        }

        char[] c2 = p2.toCharArray();
        for (char c : c2) {
            if (deLoco.get(c) == null) {
                return false;
            } else {
                deLoco.put(c, deLoco.get(c) - 1);
            }
            if (deLoco.get(c) == 0) {
                deLoco.remove(c);
            }
        }
        return true;
    }

    /**
     * El metodo muestra una palabra en la fila de textview especificada
     * mediante el mapeo de 'mapPositionTextview' y hay que mencionar no debe
     * proporcionar una string cuya longitud es mayor que la cantidad de tv que
     * hay en la fila.
     *
     * @param s La palabra que será mostrada
     * @param posicion El id de la guideLine (superior) de la fila de TextViews
     * correspondiente
     */
    private void mostrarPalabra(String s, int posicion) {
        TextView[] textViews = mapPositionTextview.get(posicion);
        if (textViews != null) {
            for (int i = 0; i < s.length(); i++) {
                textViews[i].setText(String.valueOf(s.charAt(i)));
            }
        }
    }


    /**
     * Un metodo para el boton 'Ayuda' que muestra la primera letra de la
     * palabra especificada en la fila especificada cuando la condicion de ayuda
     * es cumplida.
     *
     * @param s La palabra oculta
     * @param posicion El id de guideLine superior a la fila
     */
    private void mostrarPrimeraLetra(String s, int posicion) {
        TextView[] textViews = mapPositionTextview.get(posicion);
        if (textViews != null) {
            textViews[0].setText(String.valueOf(s.charAt(0)));
        }
    }

    private void asignarLetrasABotones() {
        List<Character> letras = new ArrayList<>();

        // Recorrer el HashMap para crear la lista de letras
        for (Map.Entry<String, Integer> entry : numeroAparicionesLetra.entrySet()) {
            char letra = entry.getKey().charAt(0); // Obtener la letra del key del HashMap
            int apariciones = entry.getValue();    // Obtener el número de apariciones

            // Añadir la letra a la lista tantas veces como aparezca
            for (int i = 0; i < apariciones; i++) {
                letras.add(letra);
            }
        }

        Collections.shuffle(letras); // Ordenar aleatoriamente las letras

        botonesVisibles = new int[letras.size()];

        // Asignar las letras a los botones
        for (int i = 0; i < botones.length && i < letras.size(); i++) {
            Button boton = findViewById(botones[i]);
            boton.setText(String.valueOf(letras.get(i)));
            botonesVisibles[i] = botones[i];
            boton.setVisibility(View.VISIBLE);
        }

        // Ocultar los botones restantes si la lista de letras tiene menos botones
        for (int i = letras.size(); i < botones.length; i++) {
            Button boton = findViewById(botones[i]);
            boton.setText(""); // Limpiar el texto del botón
            boton.setVisibility(View.INVISIBLE);
        }
    }

    /**
     * Un metodo que sirve para mostrar mensaje en la pantalla en forma de una
     * ventanilla.
     *
     * @param mensaje El mensaje que quieres poner
     * @param largo true para que el tiempo de mostración de mensaje sea largo,
     * false para que sea corto.
     */
    private void mostrarMensaje(String mensaje, boolean largo) {
        Context context = getApplicationContext();
        int duration = largo ? Toast.LENGTH_LONG : Toast.LENGTH_SHORT;
        Toast toast = Toast.makeText(context, mensaje, duration);
        toast.show();
    }

    /**
     * Es un metodo para el boton 'reiniciar'. Se encarga de: - Borrar las filas
     * de TextViews (quitarlas del 'mapPositionTextview'). - Set colores
     * aleatorios para componentes botones y letras. - Crear de nuevo las filas
     * de TextViews para nuevas palabras ocultas - Reiniciar otras variables,
     * como Bonus.
     */
    public void reiniciar(View v) {
        //Reiniciar (eliminar) las casillas
        ConstraintLayout myConstraintLayout = findViewById(R.id.myConstraintLayout);
        Iterator<Map.Entry<Integer, TextView[]>> iterator = mapPositionTextview.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Integer, TextView[]> entry = iterator.next();
            TextView[] filatw = entry.getValue();
            if (filatw != null) {
                for (TextView tw : filatw) {
                    myConstraintLayout.removeView(tw);
                }
            }
            iterator.remove();
        }

        // Generate a random color
        colorBase = getRandomColor();

        for (int id : botones) {
            Button button = findViewById(id);
            button.setBackgroundColor(colorBase);
        }

        //Cambiar background del círculo (ARREGLAR)
        ImageView imageView = findViewById(R.id.bigCircle);
        imageView.setBackgroundColor(colorBase); //Esto cambia el background, y hace que quede muy  raro
        //imageView.setColorFilter(colorBase, PorterDuff.Mode.LIGHTEN); //esto tampoco parece ir muy fino, a saber
        //Aqui para llamar de nuevo crearFilaTextViews para nuevas palabras.
        Random random = new Random();

        int low = 3;
        int high = 8;
        wordLength = random.nextInt(high - low) + low;
        seleccionPalabras(wordLength);
        //Bonus se resetea al principio de seleccionPalabras puesto que este método se repite cada vez que damos al botón reset.
        enableViews(R.id.myConstraintLayout);
    }

    /**
     * Un metodo auxiliar que devuelve un int que representa un color para el
     * metodo reiniciar
     */
    public int getRandomColor() {
        Random random = new Random();
        return Color.rgb(random.nextInt(256), random.nextInt(256), random.nextInt(256));
    }

    /**
     * @param parent El id de myConstraintLayout
     */
    private void enableViews(int parent) {
        ViewGroup vg = findViewById(parent);
        for (int i = 0; i < vg.getChildCount(); i++) {
            View child = vg.getChildAt(i);
            child.setEnabled(true);  // Habilita tots els components
        }
    }

    private void disableViews(int parent) {
        ViewGroup vg = findViewById(parent);
        for (int i = 0; i < vg.getChildCount(); i++) {
            if (vg.getChildAt(i).getId() != R.id.resetB && (vg.getChildAt(i).getId() != R.id.bonusB)) {
                View child = vg.getChildAt(i);
                child.setEnabled(false);
            }
        }
    }

    private void cambiarTextoEncontradas() {
        TextView textViewPalabrasEncontradas = findViewById(R.id.palabrasAcertadas);

        if (solucionesEncontradas.isEmpty()) {
            textViewPalabrasEncontradas.setText("Has encontrado 0 de " + totalPalabrasPosibles + " posibles: ");
        } else {
            int count = 0;
            Iterator<Map.Entry<String, Integer>> iteratorEncontradas = solucionesEncontradas.entrySet().iterator();
            while (iteratorEncontradas.hasNext()) {
                count++;
                iteratorEncontradas.next();
            }
            String mensaje = "Has encontrado " + count + " de " + totalPalabrasPosibles + " posibles: ";

            // Iterador para recorrer las entradas del TreeMap
            Iterator<Map.Entry<String, Integer>> iterator = solucionesEncontradas.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<String, Integer> entry = iterator.next();
                String palabra = entry.getKey();
                int conteo = entry.getValue();

                // Formateo de palabras repetidas
                if (conteo > 0) {
                    mensaje += "<font color='red'>" + palabra + "</font>";
                } else {
                    mensaje += palabra;
                }

                // Añadir coma y espacio si hay más palabras
                if (iterator.hasNext()) {
                    mensaje += ", ";
                }
            }

            // Configurar el TextView con el mensaje formateado
            textViewPalabrasEncontradas.setText(Html.fromHtml(mensaje));
        }
    }

    private void cambiarNumBonus() {
        Button botonBonus = findViewById(R.id.bonusB);
        botonBonus.setText(String.valueOf(Bonus));
    }
    //endregion

    //region LÓGICA PRINCIPAL DEL JUEGO
    /**
     * Acceso al diccionario de català (paraules2) y meter las palabras sin
     * acento al 'validos' como los claves y las palabras con acento como
     * valores correspondientes. Recordatorio: en las filas de TextViews se usa
     * la versión sin acento mientras que en el campo de soluciones encontradas
     * se usa la versión con acento.
     */
    private void accCatDic() {
        //FORMATO DICCIONARIO: ACCENT;SENSE ACCENT
        InputStream is = getResources().openRawResource(R.raw.paraules2);
        BufferedReader r = new BufferedReader(new InputStreamReader(is));
        try {
            String line;
            while ((line = r.readLine()) != null) {
                String[] parts = line.split(";");
                if (parts.length == 2) {
                    validos.put(parts[1], parts[0]); //SIN ACENTO, CON ACENTO
                    HashSet<String> aux = longitudes.get(parts[0].length());
                    if (aux == null) {
                        aux = new HashSet<>();
                        longitudes.put(parts[1].length(), aux);
                    }
                    aux.add(parts[1]); //Añade palabra SIN ACENTOS a longitudes
                }
            }
        } catch (IOException e) {
            e.printStackTrace(); // Imprimir el error en consola
        } finally {
            try {
                r.close(); // Cerrar el BufferedReader
            } catch (IOException e) {
                e.printStackTrace(); // Imprimir el error en consola
            }
        }
    }

    /**
     * SE REPITE CADA VEZ QUE REINICIA EL JUEGO * - Una vez establecida la
     * longitud, el programa selecciona aleatoriamente una palabra de esta
     * longitud del catálogo de palabras válido para comenzar el juego.
     *
     * - Utilizando las letras de la palabra elegida, el programa identifica
     * todas las posibles palabras que se pueden formar con esas letras y que
     * están presentes en el catálogo de palabras. Estas se convierten en las
     * palabras ocultas o soluciones posibles para el juego.
     *
     * - Dentro de las palabras ocultas seleccionadas, haya al menos una palabra
     * de cada longitud posible desde la longitud de la palabra inicial hasta la
     * longitud mínima permitida (3 caracteres). priorizando la inclusión de
     * tantas palabras de tres letras como sea posible.
     *
     * - Las palabras seleccionadas se organizan en la pantalla en orden
     * creciente de longitud
     *
     * @param wordLength el wordLength que varia entre 3 y 7. Determina la
     * longitud de las palabras a adivinar.
     */
    /**
     * Selecciona una palabra aleatoriamente y buscar en mapeo "longitudes" las
     * palabras que se pueden formar a partir de la seleccionada. En el método
     * de accCatDic, se ha rellenado los mapeos longitudes y validos.
     *
     * @param wordLength
     */
    private void seleccionPalabras(int wordLength) {
        if (wordLength < 3 || wordLength > 7) {
            return;
        }

        Random rd = new Random();
        int count = 0;
        Iterator<String> iteratorLong = longitudes.get(wordLength).iterator(); //Iterator HashSet
        while (iteratorLong.hasNext()) {
            count++;
            iteratorLong.next();
        }
        int aux = rd.nextInt(count);

        String seleccionada = "";
        HashSet<String> palabrasPosiblesDeWordLength = longitudes.get(wordLength);
        Iterator<String> iteratorPalabraAleatoria = palabrasPosiblesDeWordLength.iterator();
        int indiceIt = 0;
        while (iteratorPalabraAleatoria.hasNext()) {
            String randomElement = iteratorPalabraAleatoria.next();
            if (indiceIt == aux) {
                seleccionada = randomElement;
            }
            indiceIt++;
        }

        if (seleccionada.isEmpty()) {
            return;
        } //no debería pasar, pero por si acaso

        Log.d("seleccionar", "La seleccionada es:" + seleccionada);

        // Limpiar estructuras de datos anteriores
        soluciones.clear();
        ocultas.clear();
        solucionesEncontradas.clear();
        numeroAparicionesLetra.clear();
        totalPalabrasPosibles = 0;
        Bonus = 0;
        cambiarNumBonus();

        // Obtener la palabra sin acentos para crear botones [VERSIÓN <Palabra SIN ACENTOS, Misma palabra pero CON ACENTOS>]
        // Iteramos sobre las entradas del HashMap
        String seleccionadaSinAcentos = null;
        Iterator<Map.Entry<String, String>> iteratorValid = validos.entrySet().iterator();
        while (iteratorValid.hasNext()) {
            Map.Entry<String, String> entry = iteratorValid.next();
            if (entry.getKey().equals(seleccionada)) {
                seleccionadaSinAcentos = entry.getKey();
                break;
            }
        }

        // Contar apariciones de cada letra en la palabra seleccionada sin acentos
        for (char c : seleccionadaSinAcentos.toCharArray()) {
            Integer temp = numeroAparicionesLetra.get(String.valueOf(c));
            if (temp == null) {
                temp = 0;
            }
            numeroAparicionesLetra.put(String.valueOf(c), temp + 1);
        }

        asignarLetrasABotones();

        // Ahora iterar sobre los conjuntos de String donde los Strings no superan la longitud de la palabra seleccionada
        for (Map.Entry<Integer, HashSet<String>> entry : longitudes.entrySet()) {
            Integer longitud = entry.getKey();
            HashSet<String> palabras = entry.getValue();

            // Si la longitud actual es mayor que la longitud de seleccionado, terminamos
            if (longitud > seleccionada.length()) {
                break;
            }

            // Comprobamos si es <3 o >7, por si acaso
            if (longitud >= 3 && longitud <= 7) {
                for (String palabra : palabras) { // Iterar sobre las palabras de esta longitud
                    if (esPalabraSolucion(seleccionada, palabra)) {
                        HashSet<String> temp = soluciones.get(palabra.length());
                        if (temp == null) {
                            temp = new HashSet<>();
                        }
                        temp.add(palabra);
                        soluciones.put(palabra.length(), temp);
                        totalPalabrasPosibles++;
                    }
                }
            }

        }

        // Parte de comprobación: imprimir las soluciones encontradas
        Log.d("seleccionar", "Soluciones encontradas:");
        for (Map.Entry<Integer, HashSet<String>> entry : soluciones.entrySet()) {
            Integer longitud = entry.getKey();
            HashSet<String> palabrasSolucion = entry.getValue();
            Log.d("seleccionar", "Longitud " + longitud + ": " + palabrasSolucion);
        }

        // Seleccionar palabras para ocultar, comenzando por la palabra seleccionada
        List<String> palabrasOcultas = new ArrayList<>();
        palabrasOcultas.add(seleccionada);

        // Recorrer longitudes de 3 a wordLength-1 para seleccionar palabras
        for (int i = 3; i <= wordLength - 1; i++) {
            HashSet<String> palabrasDeLongitud = soluciones.get(i);
            if (palabrasDeLongitud != null && !palabrasDeLongitud.isEmpty()) {
                List<String> listaPalabrasDeLongitud = new ArrayList<>(palabrasDeLongitud);
                String palabraAleatoria = listaPalabrasDeLongitud.get(rd.nextInt(listaPalabrasDeLongitud.size()));
                palabrasOcultas.add(palabraAleatoria);
                if (palabrasOcultas.size() >= 5) {
                    break;
                }
            }
        }

        // Si hay menos de 5 palabras, agregar más palabras de longitud 3, ordenadas alfabéticamente
        HashSet<String> palabrasDeLongitud3 = soluciones.get(3);
        if (palabrasOcultas.size() < 5 && palabrasDeLongitud3 != null && palabrasDeLongitud3.size() > 1) {
            //HashSet<String> palabrasDeLongitud3 = soluciones.get(3);
            List<String> listaPalabrasDeLongitud3 = new ArrayList<>(palabrasDeLongitud3);
            listaPalabrasDeLongitud3.removeAll(palabrasOcultas);
            List<String> palabrasAdicionales = new ArrayList<>();
            while (palabrasOcultas.size() + palabrasAdicionales.size() < 5 && !listaPalabrasDeLongitud3.isEmpty()) {
                String palabraAleatoria = listaPalabrasDeLongitud3.remove(rd.nextInt(listaPalabrasDeLongitud3.size()));
                palabrasAdicionales.add(palabraAleatoria);
            }
            Collections.sort(palabrasAdicionales);
            palabrasOcultas.addAll(palabrasAdicionales);
        }

        // Asegurar que las palabras de menos longitud están primeras
        palabrasOcultas.sort(Comparator.comparingInt(String::length).thenComparing(String::compareTo));

        // Parte de visualización: adherir a las guidelines y mapear palabras sin acentos a TextViews
        for (int i = 0; i < palabrasOcultas.size(); i++) {
            String palabra = palabrasOcultas.get(i);
            int guidelineID = guidelineIDs[i];
            TextView[] textViews = crearFilaTextViews(guidelineID, palabra.length());

            // Mapear la posición de la fila a los TextViews
            mapPositionTextview.put(i, textViews);

            //Reminder: palabra=key,i=value
            ocultas.put(palabra, i);

            // Ocultar la palabra mostrando los TextViews vacíos
            for (TextView textView : textViews) {
                textView.setText("");
            }
        }

        Log.d("seleccionar", "Palabras ocultas:");
        for (String palabra : palabrasOcultas) {
            Log.d("seleccionar", palabra);
        }

        Log.d("seleccionar", "totalPalabrasPosibles: " + totalPalabrasPosibles);

        cambiarTextoEncontradas();

    }

    /**
     * - Cuando el usuario presiona el botón "Enviar", la palabra que ha sido
     * introducida se elimina y las letras se activan de nuevo para permitir la
     * entrada de una nueva palabra.
     * <p>
     * - Verificación de la palabra introducida: - Si es una palabra oculta: La
     * palabra se muestra completa en la línea donde estaba escondida en la
     * interfaz del juego, se añade a la lista de palabras encontradas, y se
     * informa al usuario de que ha descubierto una palabra oculta. Luego, esta
     * palabra se elimina del catálogo de palabras por descubrir. - Si es una
     * solución posible pero no una palabra oculta: La palabra se añade a las
     * palabras encontradas, pero no revela ninguna palabra oculta. Se informa
     * al usuario de que es una palabra válida y que obtiene un bono. Estos
     * bonos se acumulan y, cada cinco bonos, el usuario obtiene una ayuda
     * adicional que consiste en revelar la primera letra de una palabra oculta
     * aún no descubierta.
     */
    public void enviar(View view) {
        TextView wordTextView = findViewById(R.id.paraulaEntrada);
        String palabraIntroducida = wordTextView.getText().toString().trim();

        if (palabraIntroducida.isEmpty()) { //Verifica si ha introducido algo
            return;
        }

        String palabraEscrita = null;
        // Verificar si la palabra escrita es válida
        boolean palabraValida = validos.get(palabraIntroducida) != null;
        if (palabraValida) { //Miramos si forma parte de ocultas
            palabraEscrita = validos.get(palabraIntroducida); //Así tenemos introducida con acento
            boolean esOculta = ocultas.get(palabraIntroducida) != null; //IMPLEMENTACIÓN ocultas <String,int>
            if (!esOculta) { //Si no es oculta, se debe mirar si forma parte de 'SOLUCIONES' (recuerda que tiene acento dentro de soluciones)
                HashSet<String> aux = soluciones.get(palabraEscrita.length());
                boolean esSolucion = aux.contains(palabraIntroducida);
                if (!esSolucion) {
                    mostrarMensaje("Palabra no válida!", false);
                    Log.d("enviar", "Palabra no es una solución posible: " + palabraEscrita);
                } else { //La palabraEscrita sí es una solución posible
                    if (solucionesEncontradas.get(palabraEscrita) != null) {
                        solucionesEncontradas.put(palabraEscrita, solucionesEncontradas.get(palabraEscrita) + 1);
                    } else {
                        solucionesEncontradas.put(palabraEscrita, 0);
                    }

                    if (solucionesEncontradas.get(palabraEscrita) == 0) { //ES UNA NUEVA VALIDA INTRODUCIDA
                        Bonus++;
                        cambiarNumBonus(); //Cambiar el número en el botón
                        mostrarMensaje("Palabra válida! Tienes un bonus", true);
                        clear(view);
                        Log.d("enviar", "Palabra posible solución: " + palabraEscrita + ". Bonus: " + Bonus);
                    } else {
                        mostrarMensaje("Palabra válida repetida!", true);
                        clear(view);
                    }
                }
            } else { //Si es oculta

                if (solucionesEncontradas.get(palabraEscrita) != null) {
                    solucionesEncontradas.put(palabraEscrita, solucionesEncontradas.get(palabraEscrita) + 1);
                } else {
                    solucionesEncontradas.put(palabraEscrita, 0);
                }

                if (solucionesEncontradas.get(palabraEscrita) == 0) { //ES UNA NUEVA OCULTA DESCUBIERTA
                    clear(view);
                    String palabraCAcentos = validos.get(palabraIntroducida);
                    mostrarPalabra(palabraCAcentos, ocultas.get(palabraIntroducida));
                    ocultas.remove(palabraIntroducida);
                    mostrarMensaje("Has encontrado una palabra oculta!", true);
                } else {
                    clear(view);
                    mostrarMensaje("Palabra OCULTA repetida!", true);
                }
            }
        } else {
            mostrarMensaje("Palabra no válida!", false);
            Log.d("enviar", "Palabra inválida: " + palabraEscrita);
        }
        cambiarTextoEncontradas(); // Forzar la actualización del TextView con las palabras encontradas
        // Verificar si se han encontrado todas las palabras ocultas
        boolean todasEncontradas = ocultas.isEmpty();

        if (todasEncontradas) {
            mostrarMensaje("¡Todas las palabras ocultas han sido descubiertas!", true);
            Log.d("enviar", "¡Todas las palabras ocultas han sido descubiertas!");
            disableViews(R.id.myConstraintLayout);
        }
    }
    //endregion
}
