/* Alunas: Gabriele Tramontini e Júlia Ribeiro */

public class ShakeSort{
	public static void sort(int[] A){
		int inicio = 0;
		int fim = A.length - 1;
		int k = 0;
		boolean trocou = true;

		while(trocou){
			trocou = false;
			for (int i = inicio; i < fim; i++){
				if(A[i] > A[i + 1]){
					int temp = A[i];
					A[i] = A[i + 1];
					A[i + 1] = temp;
					k = i;
					trocou = true;
				}
			}
			fim = k;
			if(!trocou) break;
			trocou = false;
			for(int i = fim; i > inicio; i--){
				if(A[i - 1] > A[i]){
					int temp = A[i - 1];
					A[i - 1] = A[i];
					A[i] = temp;
					k = i;
					trocou = true;
				}
			}
			inicio = k;
		}
	}
}