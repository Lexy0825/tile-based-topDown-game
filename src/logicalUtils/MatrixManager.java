package logicalUtils;
import java.io.*;
import java.util.Arrays;
import java.util.StringTokenizer;

//Classe creata per TestGame ma implementata per ogni utilizzo con Class<?>
//===============ATTENZIONE============================================//
// NON ACCETTA I PRIMITIVI int/double/char                             //
// SOLO CLASSI java.class.* tipo INTEGER/CHAR/DOUBLE                   //
// E UN LIMITE DI JAVA POICHE DOVREI FARE 6 COSTRUTTORI PER I CAST     //
// SONO SCEMI LORO NON IO                                              //
//=====================================================================//
public class MatrixManager<GenericClass>{ //uncov, di solito si usa <T>
    private GenericClass[] MMatrix;

    /**
     * Costruttore che prende una matrice 2D e lo rende un Array 1D
     * @param startMatrix
     */
    public MatrixManager(GenericClass[][] startMatrix){ //typeOf == da determinare

        int length = startMatrix.length; //startMatrix.length == lunghezza array esterno
        int hight = startMatrix[0].length; // == lunghezza array nella prima cella
        int DIM  = length*hight;

        //per sopprimere i warning runtime ed evitare la modifica della classe durante i runtime
        //TIPI:
        //  - "unchecked" : quelli arancioni non fatali
        //  - "warn" : logici
        //  - "fatal" : rossi fatali
        //  - "all" : tutti
        // https://docs.oracle.com/javase/8/docs/api/java/lang/SuppressWarnings.html
        @SuppressWarnings("unchecked")
        GenericClass[] temp = (GenericClass[]) new Object[length*hight];
        this.MMatrix = temp;

        for (int i = 0; i < length ; i++) {
            for (int j = 0; j < hight; j++) {
                int index = i * hight + j; //definisce la cella dell'indice (studiato in complementi)
                MMatrix[index] = startMatrix[i][j];

            }
        }
    }

    //SAVE LO CREA NELLA CARTELLA PROGETTO, SE ESPORTATO IN .Jar METTERE pathFIX
    public void SaveMatrix(){
        String s = this.toString();
        String trimmed = s.substring(1, s.length() - 1);
        try (FileWriter writer = new FileWriter("Saves/Save.txt")) {
            writer.write(trimmed);
            //System.out.println(new File("[Saved here]").getAbsolutePath());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public GenericClass[][] LoadMatrix(GenericClass[][] savedMatrix, Parser<GenericClass> parser) {

        //    Ottengo le dimensioni della matrice 2D che devo ricostruire.
        //    Queste dimensioni NON sono salvate nel file, quindi devono essere
        //    fornite dall'esterno (tramite savedMatrix).
        int rows = savedMatrix.length;
        int cols = savedMatrix[0].length;

        //    Apro il file Save.txt usando un BufferedReader.
        //    Il try-with-resources garantisce che il file venga chiuso automaticamente.
        //    *** CORREZIONE: il file si trova in "Saves/Save.txt", non in "Save.txt" ***
        try (BufferedReader reader = new BufferedReader(new FileReader("Saves/Save.txt"))) {

            //    Leggo la prima (e unica) riga del file.
            //    Questa riga contiene tutti i valori salvati in formato lineare
            String line = reader.readLine();

            //    Se la riga è nulla, significa che il file è vuoto.
            if (line == null) {
                //System.out.println("Il file è vuoto.");
                return null;
            }

            StringTokenizer allValue = new StringTokenizer(line, ",");

            //    Scorro tutta la matrice 2D riga per riga, colonna per colonna.
            //    Ogni cella deve essere riempita con un valore letto dal file.
            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {

                    //    Se NON ci sono più token, significa che il file contiene
                    //    meno valori del necessario. Evito errori e interrompo.
                    if (!allValue.hasMoreTokens()) {
                        //System.out.println("Valori insufficienti nel file.");
                        return savedMatrix;
                    }

                    //    Prendo il prossimo valore dal file e rimuovo eventuali spazi.
                    String token = allValue.nextToken().trim();

                    //    Uso il parser per convertire la stringa nel tipo generico T.
                    //    Questo è il punto chiave: senza parser, Java non saprebbe
                    //    come trasformare "5" in Integer, Double, Tile, ecc.
                    savedMatrix[i][j] = parser.parse(token);
                }
            }

        } catch (IOException e) {
            //     Se lancia un errore (file non trovato, permessi, ecc.) ritorno null.
            e.printStackTrace();
            return null;
        }

        // Se tutto è andato bene, ritorno la matrice ricostruita.
        return savedMatrix;
    }

    public GenericClass[] getMMatrix() {return MMatrix;}
    public void setMMatrix(GenericClass[] MMatrix) {
        if (MMatrix == null) {
            throw new IllegalArgumentException("La matrice non può essere null");
        }
        this.MMatrix = MMatrix;
    }

    @Override
    public String toString() {
        return Arrays.toString(MMatrix);
    }


}
