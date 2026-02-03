package dojo.supermarket.model;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SupermarketTest {
    private static SupermarketCatalog catalogWithPrices(Map<Product, Double> prices) {
        var catalog = new FakeCatalog();
        for (var entry : prices.entrySet()) {
            var product = entry.getKey();
            var price = entry.getValue();
            catalog.addProduct(product, price);
        }
        return catalog;
    }

    private static ShoppingCart cartWithItems(Map<Product, Double> quantities) {
        var cart = new ShoppingCart();
        for (var entry : quantities.entrySet()) {
            var product = entry.getKey();
            var quantity = entry.getValue();
            cart.addItemQuantity(product, quantity);
        }
        return cart;
    }

    record SpecialOffer(SpecialOfferType offerType, double argument) {
        public static SpecialOffer threeForTwo() {
            return new SpecialOffer(SpecialOfferType.THREE_FOR_TWO, Double.NaN);
        }

        public static SpecialOffer twoForAmount(double offerPrice) {
            return new SpecialOffer(SpecialOfferType.TWO_FOR_AMOUNT, offerPrice);
        }

        public static SpecialOffer fiveForAmount(double offerPrice) {
            return new SpecialOffer(SpecialOfferType.FIVE_FOR_AMOUNT, offerPrice);
        }
    }

    private static Teller tellerWithPricesAndOffers(
            Map<Product, Double> prices,
            Map<Product, SpecialOffer> offers
    ) {
        var catalog = catalogWithPrices(prices);
        var teller = new Teller(catalog);
        for (var entry : offers.entrySet()) {
            var product = entry.getKey();
            var offer = entry.getValue();
            var offerType = offer.offerType();
            var argument = offer.argument();
            teller.addSpecialOffer(offerType, product, argument);
        }
        return teller;
    }

    private static Receipt checkout(
            Map<Product, Double> prices,
            Map<Product, SpecialOffer> offers,
            Map<Product, Double> quantities
    ) {
        var cart = cartWithItems(quantities);
        var teller = tellerWithPricesAndOffers(prices, offers);
        return teller.checksOutArticlesFrom(cart);
    }

    private final Product toothbrush = new Product("toothbrush", ProductUnit.EACH);
    private final Product rice = new Product("rice", ProductUnit.EACH);
    private final Product cherryTomatoes = new Product("cherry Tomato box", ProductUnit.EACH);
    private final Product apples = new Product("apples", ProductUnit.KILO);

    @Test
    public void twoNormalItems() {
        var prices = Map.of(toothbrush, 0.99, rice, 2.99);
        var quantities = Map.of(toothbrush, 1.0, rice, 1.0);

        var receipt = checkout(prices, Map.of(), quantities);

        assertEquals(3.98, receipt.getTotalPrice(), 0.01);
    }

    @Test
    public void buyTwoGetOneFree() {
        var quantities = Map.of(toothbrush, 3.0);
        var prices = Map.of(toothbrush, 0.99);
        var offers = Map.of(toothbrush, SpecialOffer.threeForTwo());

        var receipt = checkout(prices, offers, quantities);

        assertEquals(1.98, receipt.getTotalPrice(), 0.01);
    }

    @Test
    public void xForYDiscount() {
        var prices = Map.of(cherryTomatoes, 0.69);
        var quantities = Map.of(cherryTomatoes, 2.0);
        var offerPrice = 0.99;
        var offers = Map.of(cherryTomatoes, SpecialOffer.twoForAmount(offerPrice));

        var receipt = checkout(prices, offers, quantities);

        assertEquals(0.99, receipt.getTotalPrice(), 0.01);
    }

    @Test
    public void FiveForYDiscount() {
        var prices = Map.of(apples, 1.99);
        var quantities = Map.of(apples, 5.0);
        var offerPrice = 6.99;
        var offers = Map.of(apples, SpecialOffer.fiveForAmount(offerPrice));

        var receipt = checkout(prices, offers, quantities);

        assertEquals(6.99, receipt.getTotalPrice(), 0.01);
    }
}
