import java.util.ArrayList;

public class Subtraction extends Expression{
    private ArrayList<Expression> expressions = new ArrayList<>();
    public Subtraction(Expression minuendo, Expression subtraendo){
        expressions.add(minuendo);
        expressions.add(subtraendo);
    }

    @Override
    public double evaluate(){
        return expressions.get(0).evaluate() - expressions.get(1).evaluate();
    }
}
