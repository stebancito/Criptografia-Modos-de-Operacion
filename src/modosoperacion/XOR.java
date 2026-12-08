package modosoperacion;

public class XOR {

    public static byte[] aplicarXOR(byte[] A, byte[] B){
        if(A == null || B == null){
            throw new IllegalArgumentException("Ningun arreglo debe ser nulo");
        }else if(A.length < 1 || B.length < 1){
            throw new IllegalArgumentException("Ningun arreglo debe tener menos de un elemento");
        }else if (A.length != B.length){
            throw new IllegalArgumentException("Ambos arreglos deben ser del mismo tamaño");
        }

        byte[] resultado = new byte[A.length];

        for(int i = 0; i < A.length; i++){
            resultado[i] = (byte) (A[i] ^ B[i]);
        }
        
        return resultado;
    }
    
}
