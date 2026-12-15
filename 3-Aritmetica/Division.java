import java.util.ArrayList;

public class Division extends Expression{
    private ArrayList<Expression> expressions = new ArrayList<>();
    public Division (Expression dividendo, Expression divisor){
        expressions.add(dividendo);
        expressions.add(divisor);
    }

    @Override
    public double evaluate(){
        double valorDividendo = expressions.get(0).evaluate();
        double valorDivisor = expressions.get(1).evaluate();

        if(valorDivisor == 0){
            throw new ArithmeticException("Erro: Divisao por zero não permitida");
        }

        return valorDividendo / valorDivisor;
    }
}