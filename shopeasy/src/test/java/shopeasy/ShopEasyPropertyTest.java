package shopeasy;

import net.jqwik.api.*;
import net.jqwik.api.constraints.*;

import static org.assertj.core.api.Assertions.*;

class ShopEasyPropertyTest {

    /**
     * Property:
     * Final price can never be negative.
     *
     * Bug class:
     * Invalid calculations producing negative totals.
     */
    @Property
    void finalPriceShouldNeverBeNegative(
            @ForAll @DoubleRange(min = 0, max = 10000) double base,
            @ForAll @DoubleRange(min = 0, max = 100) double discount,
            @ForAll @DoubleRange(min = 0, max = 100) double tax
    ) {

        PriceCalculator calc = new PriceCalculator();

        double result =
                calc.calculate(base, discount, tax);

        assertThat(result)
                .isGreaterThanOrEqualTo(0);
    }


    /**
     * Property:
     * 0% discount and 0% tax
     * should return original value.
     *
     * Bug class:
     * Wrong formula implementation.
     */
    @Property
    void zeroDiscountAndZeroTaxShouldReturnBasePrice(
            @ForAll
            @DoubleRange(min = 0,max = 10000)
            double base
    ){

        PriceCalculator calc =
                new PriceCalculator();

        double result=
                calc.calculate(base,0,0);

        assertThat(result)
                .isCloseTo(base,within(0.001));

    }


    /**
     * Property:
     * Increasing discount
     * must not increase price.
     *
     * Bug class:
     * Wrong discount application.
     */
    @Property
    void increasingDiscountShouldNotIncreasePrice(
            @ForAll @DoubleRange(min=0,max=10000)
            double base,

            @ForAll @DoubleRange(min=0,max=100)
            double tax,

            @ForAll @DoubleRange(min=0,max=50)
            double discount
    ){

        PriceCalculator calc =
                new PriceCalculator();

        double lower=
                calc.calculate(base,discount,tax);

        double higher=
                calc.calculate(base,
                        discount+10,
                        tax);

        assertThat(higher)
                .isLessThanOrEqualTo(lower);

    }



    /**
     * Property:
     * Adding A then B should produce
     * same total as B then A.
     *
     * Bug class:
     * Order dependent cart behavior.
     */
    @Property
    void cartShouldBeCommutative(
            @ForAll("validProducts") Product p1,
            @ForAll("validProducts2") Product p2,
            @ForAll @IntRange(min=1,max=10)
            int quantity
    ){

        ShoppingCart cart1=
                new ShoppingCart();

        ShoppingCart cart2=
                new ShoppingCart();

        cart1.addItem(p1,quantity);
        cart1.addItem(p2,quantity);

        cart2.addItem(p2,quantity);
        cart2.addItem(p1,quantity);

        assertThat(cart1.total())
                .isCloseTo(
                        cart2.total(),
                        within(0.001)
                );
    }



    @Provide
    Arbitrary<Product> validProducts(){

        return Combinators.combine(

                Arbitraries.strings()
                        .alpha()
                        .ofMinLength(3)
                        .ofMaxLength(5),

                Arbitraries.doubles()
                        .between(1.0,500.0)

        ).as((name,price)->

                new Product(
                        "A"+name,
                        name,
                        price,
                        100
                )
        );
    }


    @Provide
    Arbitrary<Product> validProducts2(){

        return Combinators.combine(

                Arbitraries.strings()
                        .alpha()
                        .ofMinLength(3)
                        .ofMaxLength(5),

                Arbitraries.doubles()
                        .between(1.0,500.0)

        ).as((name,price)->

                new Product(
                        "B"+name,
                        name,
                        price,
                        100
                )
        );
    }

}
