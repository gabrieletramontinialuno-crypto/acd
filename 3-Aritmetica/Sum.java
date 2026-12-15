import java.util.ArrayList;

public class Sum  extends Expression{
    private ArrayList<Expression> expressions = new ArrayList<>();
    public void add(Expression e){expressions.add(e);}

    @Override
    public double evaluate(){
        double total = 0;
        for (Expression e : expressions){total += e.evaluate();}
        return total;
    }
}