package algoritmoscifradores;

public class HILL implements AlgoritmoCifradoBloques {
    // Implementacion de Hill
    private final int[][] llave;
    private final int[][] llaveInversa;

    public HILL(int [][] llave){
        
        if(llave==null|| llave.length !=3){
            throw new IllegalArgumentException("La llave debe tener 3 filas");
        }
       
        this.llave = new int [3][3];

        for(int i=0;i<3;i++){
            if(llave[i]==null||llave[i].length!=3){
                throw new IllegalArgumentException("La llave debe ser una matriz 3x3");
            }

            for(int j=0;j<3;j++){

                if(llave[i][j]<0 || llave[i][j]>255){
                    throw new IllegalArgumentException("Los valores deben estar entre 0 y 255");
                }

                this.llave[i][j] = llave[i][j];
            }
        }

        if(!esInvertible(this.llave)){
            throw new IllegalArgumentException("La matriz no es invertible mod 256");
        }

        llaveInversa = calcularMatrizInversa();

        if (!verificarMatrizInversa()) {
            throw new IllegalArgumentException("Error al calcular la matriz inversa");
        }

    }

    private static long calcularDeterminante(int[][] llave){
        long primeraParte = llave[0][0]*(
            llave[1][1]*llave[2][2]-
            llave[1][2]*llave[2][1]
        );
        long segundaParte = llave[0][1]*(
            llave[1][0]*llave[2][2]-
            llave[1][2]*llave[2][0]
        );
        long terceraParte = llave[0][2]*(
            llave[1][0]*llave[2][1]-
            llave[1][1]*llave[2][0]
        );
        return primeraParte-segundaParte+terceraParte;
    }

    static boolean esInvertible(int[][] llave){
        return calcularDeterminante(llave)%2!=0;
    }

    private int inversoModular(int numero){
        int a =(numero % 256 + 256) % 256;
        int b=256;
        int x0=1;
        int x1=0;
        int y0= 0;
        int y1=1;
        
        while(b!=0){
            int cociente = a/b;
            int residuo= a%b;

            int temporalX=x0-cociente*x1;
            int temporalY= y0-cociente*y1;

            x0=x1;
            x1=temporalX;

            y0=y1;
            y1=temporalY;

            a=b;
            b=residuo;

        }

        if(a!=1){
            throw new IllegalArgumentException("No existe inverso modular");
        }
        
        return (x0 % 256 + 256) % 256;
    }

    private int[][] calcularMatrizCofactores(){
        int [][] cofactores = new int[3][3];
        cofactores[0][0]=llave[1][1]*llave[2][2]
                        -llave[1][2]*llave[2][1];
        cofactores[0][1]=-(llave[1][0]*llave[2][2]
                        -llave[1][2]*llave[2][0]
        );
        cofactores[0][2]=llave[1][0]*llave[2][1]
                        -llave[1][1]*llave[2][0];
        cofactores[1][0]=-(llave[0][1]*llave[2][2]
                        -llave[0][2]*llave[2][1]
        );
        cofactores[1][1]=llave[0][0]*llave[2][2]
                        -llave[0][2]*llave[2][0];
        cofactores[1][2]=-(llave[0][0]*llave[2][1]
                        -llave[0][1]*llave[2][0]
        );
        cofactores[2][0]=llave[0][1]*llave[1][2]
                        -llave[0][2]*llave[1][1];
        cofactores[2][1]=-(llave[0][0]*llave[1][2]
                        -llave[0][2]*llave[1][0]
        );
        cofactores[2][2]=llave[0][0]*llave[1][1]
        -llave[0][1]*llave[1][0];
        return cofactores;
    }

    private int[][] calcularMatrizAdjunta(){
        int[][]cofactores = calcularMatrizCofactores();
        int[][] adjunta = new int[3][3];
        for(int i=0;i<3;i++){
            for(int j=0;j<3;j++){
                adjunta[j][i]=cofactores[i][j];
            }
        }
        return adjunta;
    }

    private int[][] calcularMatrizInversa(){
        int determinante = (int) calcularDeterminante(llave);
        int inversoDeterminante = inversoModular(determinante);
        int[][] adjunta = calcularMatrizAdjunta();
        int[][] inversa = new int[3][3];

        for(int i=0;i<3;i++){
            for(int j=0;j<3;j++){
                inversa[i][j]=(inversoDeterminante*adjunta[i][j]%256+256)%256;
            }
        }

        return inversa;
    }

    private int[][] multiplicarMatrices(int[][] A, int[][] B){
        int[][] resultado = new int[3][3];
        int suma;

        for(int i=0;i<3;i++){
            for(int j=0;j<3;j++){
                suma=0;

                for(int k=0;k<3;k++){
                    suma+=A[i][k]*B[k][j];
                }

                resultado[i][j] = suma % 256;
            }
        }

        return resultado;
    }

    private boolean verificarMatrizInversa() {
        int[][] resultado = multiplicarMatrices(llave, llaveInversa);

        for(int i = 0; i < 3; i++){
            for(int j = 0; j < 3; j++){
                if(i == j){
                    if(resultado[i][j] != 1){
                        return false;
                    }
                }else{
                    if(resultado[i][j] != 0){
                        return false;
                    }
                }
            }
        }
        return true;
    }

    @Override
    public int obtenerTamanoBloque() {
        return 3;
    }

    @Override
    public byte[] cifrarBloque(byte[] bloque) {
        validarBloque(bloque);
        return multiplicarBloque(llave, bloque);
    }

    @Override
    public byte[] descifrarBloque(byte[] bloque) {
        validarBloque(bloque);
        return multiplicarBloque(llaveInversa, bloque);
    }

    // La operacion es la misma; solo cambia la matriz utilizada.
    private byte[] multiplicarBloque(int[][] matriz, byte[] bloque) {
        byte[] resultado = new byte[3];

        for (int i = 0; i < 3; i++) {
            int suma = 0;
            for (int j = 0; j < 3; j++) {
                suma += matriz[i][j] * (bloque[j] & 0xFF);
            }
            resultado[i] = (byte) (suma % 256);
        }

        return resultado;
    }

    private void validarBloque(byte[] bloque) {
        if (bloque == null || bloque.length != obtenerTamanoBloque()) {
            throw new IllegalArgumentException(
                "El bloque debe contener exactamente 3 bytes"
            );
        }
    }

}
