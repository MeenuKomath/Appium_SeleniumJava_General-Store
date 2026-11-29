package tests;

import base.BaseTest;
import io.appium.java_client.remote.SupportsContextSwitching;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.ProductCataloguePage;
import utils.JsonDataReader;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class FormSmokeTest extends BaseTest {

    private final String dataFilePath = System.getProperty("user.dir") + "/src/test/resources/testdata/generalStoreData.json";

    @DataProvider(name = "negativeFormData")
    public Object[][] getNegativeFormData() throws IOException {
        return JsonDataReader.getTestData(dataFilePath, "negativeFormTests");
    }

    @DataProvider(name = "positivePurchaseData")
    public Object[][] getPositivePurchaseData() throws IOException {
        return JsonDataReader.getTestData(dataFilePath, "positivePurchaseTests");
    }

    @DataProvider(name = "hybridCheckoutData")
    public Object[][] getHybridCheckoutData() throws IOException {
        return JsonDataReader.getTestData(dataFilePath, "hybridCheckoutTests");
    }

    @Test(priority = 1, dataProvider = "negativeFormData")
    public void verifyBlankNameToastError(Map<String, Object> input) {
        String country = (String) input.get("country");
        String gender = (String) input.get("gender");
        String expectedError = (String) input.get("expectedError");

        log.info("Selecting country: {}, leaving name blank, selecting gender: {}", country, gender);
        getFormPage().selectCountry(country);
        getFormPage().setNameField((String) input.get("name"));
        getFormPage().setGender(gender);

        String actualToast = getFormPage().submitFormExpectingToastError();
        log.info("Captured Toast message: '{}'", actualToast);
        Assert.assertEquals(actualToast, expectedError, "Toast validation message did not match!");
    }

    @Test(priority = 2, dataProvider = "positivePurchaseData")
    public void verifyEndToEndPurchaseFlow(Map<String, Object> input) throws InterruptedException {
        String country = (String) input.get("country");
        String name = (String) input.get("name");
        String gender = (String) input.get("gender");

        log.info("Submitting form for user '{}' from '{}'", name, country);
        getFormPage().selectCountry(country);
        getFormPage().setNameField(name);
        getFormPage().setGender(gender);

        ProductCataloguePage cataloguePage = getFormPage().submitForm();

        @SuppressWarnings("unchecked")
        List<String> products = (List<String>) input.get("products");
        for (String product : products) {
            log.info("Adding product to cart: {}", product);
            cataloguePage.addProductToCartByName(product);
        }

        CartPage cartPage = cataloguePage.goToCart();
        double calculatedSum = cartPage.getProductsSum();
        double displayedTotal = cartPage.getDisplayedTotalAmount();
        log.info("Calculated Sum: ${} | Displayed Total: ${}", calculatedSum, displayedTotal);

        Assert.assertEquals(calculatedSum, displayedTotal, "Cart total does not match sum of product prices!");
    }

    @Test(priority = 3, dataProvider = "hybridCheckoutData")
    public void verifyTermsGestureAndHybridCheckout(Map<String, Object> input) throws InterruptedException {
        log.info("Starting Hybrid WebView checkout flow for user: {}", input.get("name"));
        getFormPage().selectCountry((String) input.get("country"));
        getFormPage().setNameField((String) input.get("name"));
        getFormPage().setGender((String) input.get("gender"));

        ProductCataloguePage cataloguePage = getFormPage().submitForm();
        cataloguePage.addProductToCartByName((String) input.get("product"));

        CartPage cartPage = cataloguePage.goToCart();

        log.info("Performing long-press gesture on Terms & Conditions");
        String termsTitle = cartPage.verifyTermsAndConditionsPopup();
        Assert.assertEquals(termsTitle, input.get("expectedTermsTitle"), "Terms popup title mismatch!");

        log.info("Accepting terms and switching to Chrome WebView context");
        cartPage.acceptTermsAndProceed();
        cartPage.searchInWebViewAndReturn((String) input.get("searchQuery"));

        String currentContext = ((SupportsContextSwitching) getDriver()).getContext();
        Assert.assertEquals(currentContext, "NATIVE_APP", "Did not return to NATIVE_APP context!");
        log.info("Successfully switched back to NATIVE_APP context");
    }
}
