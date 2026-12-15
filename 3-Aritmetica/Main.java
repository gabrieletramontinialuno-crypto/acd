public class Main {
    public static void main(String[] args) {
        Sum sum = new Sum();
        sum.add(new Number(10));
        sum.add(new Number(20));

        System.out.println("(10 + 20) = " + sum.evaluate());

        Subtraction sub = new Subtraction(new Number(50), new Number(5));
        System.out.println("(50 - 5) = " + sub.evaluate());

        Multiplication mult = new Multiplication();
        mult.add(sum);
        mult.add(sub);

        System.out.println("[(10 + 20) x (50 - 5)] = " + mult.evaluate());

        Sum sum2 = new Sum();
        sum2.add(sum);
        sum2.add(new Number(30));
        System.out.println("[(10 + 20) + 30 ] = " + sum2.evaluate());

        Multiplication mult2 = new Multiplication();
        mult2.add(sum);
        mult2.add(new Number(5));
        System.out.println("[(10 + 20) x 5 ] = " + mult2.evaluate());

        Subtraction sub2 = new Subtraction(new Number (100), new Number (20));
        Sum sum3 = new Sum();
        sum3.add(new Number(5));
        sum3.add(new Number(3));

        Division div = new Division(sub2, sum3);
        System.out.println("[(100 - 20) / (5 + 3) ] = " + div.evaluate());

        Division div2 = new Division(new Number(100), new Number(4));
        Sum sum4 = new Sum();
        sum4.add(div2);
        sum4.add(new Number(7));

        Subtraction sub3 = new Subtraction(mult2, sum4);
        System.out.println("[(10 + 20) x 5] - [(100 / 4) + 7] = " + sub3.evaluate());
    }
}