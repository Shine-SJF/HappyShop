package ci553.happyshop.client.customer;

import ci553.happyshop.catalogue.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CusModelVal {

private final CustomerModel model = new CustomerModel(null);


    private Trolley TrolleyWith (double price, int quantity) {
        Trolley trolley = new OrangisedTrolley();
        trolley.addProduct(new Product("0001", "Test", "0001.jpg", price, quantity, 100));
        return trolley;


    }
    // here i am testing the under 5 £ minimnumn payment is rejected
    @Test void RejectUnderFiver() {
        assertThrows(UnderMinPaymentExpt.class, () -> model.validatePayment(TrolleyWith(4.99, 1)));
    }
    @Test void ExactlyFive(){
        assertDoesNotThrow(() -> model.validatePayment(TrolleyWith(5.00, 1)));
    }
    @Test void OverFive(){
        assertDoesNotThrow(() -> model.validatePayment(TrolleyWith(5.01, 1)));
    }

    //Testing the 50 order maxiumum
    @Test void Accept49(){
        assertDoesNotThrow(() -> model.validateQuant(TrolleyWith(1.00, 49)));

    }
    @Test void Accept50(){
        assertDoesNotThrow(() -> model.validateQuant(TrolleyWith(1.00, 50)));
    }
    @Test void Reject51(){
        assertThrows(ExcessOrderQuantExcption.class, () -> model.validateQuant(TrolleyWith(1.00, 51)));
    }
    // seeing if the max quant 50 holds up even if the max quant is hit with 2 seperate orders like 30 and 30

    @Test
    void QuantsOf2(){
        Trolley trolley = TrolleyWith(1.00,30);
        trolley.addProduct(new Product("0001", "Test", "0001.jpg",  1.00,30,100));


            assertEquals(1, trolley.getProducts().size());
            assertEquals(60, trolley.getProducts().get(0).getOrderedQuantity());

            assertThrows(ExcessOrderQuantExcption.class,() -> model.validateQuant(trolley));

    }


}
